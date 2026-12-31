/*
 * SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
 * Copyright (C) 2013-2026 SteVe Community Team
 * All Rights Reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.rwth.idsg.steve.service;

import de.rwth.idsg.steve.config.SteveProperties;
import de.rwth.idsg.steve.repository.DashboardRepository;
import de.rwth.idsg.steve.repository.dto.ChargingSession;
import de.rwth.idsg.steve.repository.dto.ConnectorStatus;
import de.rwth.idsg.steve.repository.dto.SessionQuery;
import de.rwth.idsg.steve.repository.dto.Tariff;
import de.rwth.idsg.steve.repository.dto.TransactionMeterValue;
import de.rwth.idsg.steve.utils.ConnectorStatusFilter;
import de.rwth.idsg.steve.web.dto.ConnectorStatusForm;
import de.rwth.idsg.steve.web.dto.DashboardData;
import de.rwth.idsg.steve.web.dto.DashboardData.EnergyBucket;
import de.rwth.idsg.steve.web.dto.DashboardData.PhaseValue;
import de.rwth.idsg.steve.web.dto.SessionPage;
import ocpp.cs._2015._10.Reason;
import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.Duration;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final int DAYS = 30;
    private static final int MONTHS = 12;
    private static final int RECENT_SESSIONS = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int STALE_AFTER_SECONDS = 90;

    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    private static final String ENERGY = "Energy.Active.Import.Register";
    private static final String POWER = "Power.Active.Import";

    private final DashboardRepository dashboardRepository;
    private final ChargePointService chargePointService;
    private final TariffService tariffService;

    private final DateTimeZone timeZone;
    private final DateTimeFormatter dateTimeFormat;

    public DashboardService(DashboardRepository dashboardRepository, ChargePointService chargePointService,
                            TariffService tariffService, SteveProperties steveProperties) {
        this.dashboardRepository = dashboardRepository;
        this.chargePointService = chargePointService;
        this.tariffService = tariffService;
        this.timeZone = DateTimeZone.forID(steveProperties.getDashboard().getTimeZone());
        this.dateTimeFormat = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm").withZone(timeZone);
    }

    public DateTimeZone getTimeZone() {
        return timeZone;
    }

    @Nullable
    public String format(@Nullable DateTime time) {
        return time == null ? null : dateTimeFormat.print(time);
    }

    public DashboardData getData() {
        return getData(DateTime.now());
    }

    DashboardData getData(DateTime now) {
        LocalDate today = now.withZone(timeZone).toLocalDate();
        LocalDate thisMonth = today.withDayOfMonth(1);
        LocalDate firstMonth = thisMonth.minusMonths(MONTHS - 1);

        List<Tariff> tariffs = tariffService.getTariffs();
        List<ChargingSession> active = dashboardRepository.getActiveSessions();
        List<ChargingSession> stopped = dashboardRepository.getSessionsStoppedSince(firstMonth.toDateTimeAtStartOfDay(timeZone)).stream()
            .filter(s -> !isRefused(s))
            .toList();
        List<DashboardData.Connector> connectors = getConnectors(active, tariffs, now);

        List<EnergyBucket> daily = getBuckets(stopped, today.minusDays(DAYS - 1), DAYS, LocalDate::plusDays, d -> d);
        List<EnergyBucket> monthly = getBuckets(stopped, firstMonth, MONTHS, LocalDate::plusMonths, d -> d.withDayOfMonth(1));

        List<ChargingSession> stoppedThisMonth = stopped.stream()
            .filter(s -> !stopDate(s).isBefore(thisMonth))
            .toList();
        List<BigDecimal> costs = stoppedThisMonth.stream()
            .map(s -> cost(s, energyOf(s), tariffs))
            .filter(c -> c != null)
            .toList();

        var summary = new DashboardData.Summary(
            chargePointService.getChargeBoxIdsOfConnectedJsonStations().size(),
            chargePointService.getChargeBoxIds().size(),
            (int) connectors.stream().filter(c -> c.live() != null).count(),
            daily.getLast().energy(),
            monthly.getLast().energy(),
            stoppedThisMonth.size(),
            costs.isEmpty() ? null : costs.stream().reduce(BigDecimal.ZERO, BigDecimal::add),
            stoppedThisMonth.size() - costs.size()
        );

        return new DashboardData(
            tariffService.getCurrency(), timeZone.getID(), format(now), TariffService.findAt(tariffs, now) != null,
            summary, connectors, daily, monthly,
            dashboardRepository.getRecentSessions(RECENT_SESSIONS).stream().map(s -> toSession(s, tariffs)).toList()
        );
    }

    // -------------------------------------------------------------------------
    // Connectors
    // -------------------------------------------------------------------------

    public List<DashboardData.Connector> getConnectors() {
        return getConnectors(dashboardRepository.getActiveSessions(), tariffService.getTariffs(), DateTime.now());
    }

    private List<DashboardData.Connector> getConnectors(List<ChargingSession> active, List<Tariff> tariffs, DateTime now) {
        // A session, for which the station never sent a stop, stays active. Only the last one can be the current one.
        Map<String, ChargingSession> lastSession = active.stream().collect(Collectors.toMap(
            s -> key(s.chargeBoxId(), s.connectorId()),
            Function.identity(),
            (a, b) -> a.transactionPk() > b.transactionPk() ? a : b
        ));

        var form = new ConnectorStatusForm();
        form.setConnectorZeroStrategy(ConnectorStatusFilter.Strategy.InheritFromStation);
        Collection<String> online = chargePointService.getChargeBoxIdsOfConnectedJsonStations();

        return chargePointService.getChargePointConnectorStatus(form).stream()
            .filter(c -> c.getConnectorId() > 0)
            .sorted(Comparator.comparing(ConnectorStatus::getChargeBoxId).thenComparing(ConnectorStatus::getConnectorId))
            .map(c -> {
                ChargingSession session = lastSession.get(key(c.getChargeBoxId(), c.getConnectorId()));
                return new DashboardData.Connector(
                    c.getChargeBoxId(), c.getConnectorId(), online.contains(c.getChargeBoxId()),
                    c.getStatus(), c.getErrorCode(), format(c.getStatusTimestamp()),
                    session == null ? null : toLive(session, tariffs, now)
                );
            })
            .toList();
    }

    private DashboardData.Live toLive(ChargingSession session, List<Tariff> tariffs, DateTime now) {
        List<TransactionMeterValue> values = dashboardRepository.getLatestMeterValues(session.transactionPk());

        BigDecimal register = single(values, ENERGY);
        BigDecimal energy = difference(session.startValue(), register == null ? null : register.toPlainString());
        BigDecimal stateOfCharge = single(values, "SoC");

        // the most recent is the first
        Long age = values.isEmpty()
            ? null
            : Math.max(0, new Duration(values.getFirst().getValueTimestamp(), now).getStandardSeconds());

        return new DashboardData.Live(
            session.transactionPk(), session.idTag(), format(session.startTimestamp()),
            Math.max(0, new Duration(session.startTimestamp(), now).getStandardSeconds()),
            energy, toKilo(power(values)), phases(values, "Voltage"), phases(values, "Current.Import"),
            single(values, "Current.Offered"),
            // AC stations cannot know it, and some send 0 instead of leaving it out
            stateOfCharge == null || stateOfCharge.signum() <= 0 ? null : stateOfCharge,
            cost(session, energy, tariffs),
            age, age != null && age > STALE_AFTER_SECONDS
        );
    }

    /**
     * @return the last value of each phase. The phase is empty, when the value is for all phases.
     */
    private static Map<String, BigDecimal> lastPerPhase(List<TransactionMeterValue> mostRecentFirst, String measurand) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (TransactionMeterValue v : mostRecentFirst) {
            // OCPP: the default of a missing measurand is the energy register
            String actual = isEmpty(v.getMeasurand()) ? ENERGY : v.getMeasurand();
            BigDecimal value = parse(v.getValue());
            if (value != null && measurand.equals(actual)) {
                boolean isKilo = "kW".equals(v.getUnit()) || "kWh".equals(v.getUnit());
                result.putIfAbsent(isEmpty(v.getPhase()) ? "" : v.getPhase(), isKilo ? value.multiply(THOUSAND) : value);
            }
        }
        return result;
    }

    @Nullable
    private static BigDecimal single(List<TransactionMeterValue> values, String measurand) {
        Map<String, BigDecimal> map = lastPerPhase(values, measurand);
        // without a value for all phases, there is an unambiguous answer only if all phases have the same value
        return map.containsKey("") || map.values().stream().distinct().count() != 1
            ? map.get("")
            : map.values().iterator().next();
    }

    @Nullable
    private static BigDecimal power(List<TransactionMeterValue> values) {
        Map<String, BigDecimal> map = lastPerPhase(values, POWER);
        if (map.isEmpty() || map.containsKey("")) {
            return map.get("");
        }
        return map.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static List<PhaseValue> phases(List<TransactionMeterValue> values, String measurand) {
        return lastPerPhase(values, measurand).entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(e -> new PhaseValue(e.getKey(), e.getValue()))
            .toList();
    }

    // -------------------------------------------------------------------------
    // Sessions
    // -------------------------------------------------------------------------

    /**
     * @param from first day of the start, in the time zone of the dashboard
     * @param to   last day of the start
     * @param page starts at 1
     */
    public SessionPage getSessions(@Nullable String search, @Nullable String chargeBoxId, @Nullable Integer connectorId,
                                   @Nullable String idTag, SessionQuery.State state,
                                   java.time.@Nullable LocalDate from, java.time.@Nullable LocalDate to,
                                   SessionQuery.Sort sort, boolean descending, int page, int pageSize) {
        var query = new SessionQuery(trimToNull(search), trimToNull(chargeBoxId), connectorId, trimToNull(idTag), state,
            from == null ? null : startOf(from), to == null ? null : startOf(to.plusDays(1)), sort, descending);

        int size = Math.clamp(pageSize, 1, MAX_PAGE_SIZE);
        int total = dashboardRepository.countSessions(query);
        int pageCount = Math.max(1, Math.ceilDiv(total, size));
        int actualPage = Math.clamp(page, 1, pageCount);

        List<Tariff> tariffs = tariffService.getTariffs();
        List<DashboardData.Session> sessions = total == 0
            ? List.of()
            : dashboardRepository.getSessions(query, (actualPage - 1) * size, size).stream().map(s -> toSession(s, tariffs)).toList();
        return new SessionPage(tariffService.getCurrency(), actualPage, pageCount, size, total, sessions);
    }

    /**
     * Browsers send years like 0002 while someone is typing, which the database might not accept.
     */
    private DateTime startOf(java.time.LocalDate date) {
        int year = Math.clamp(date.getYear(), 2000, 2100);
        return new LocalDate(year, date.getMonthValue(), 1).plusDays(date.getDayOfMonth() - 1).toDateTimeAtStartOfDay(timeZone);
    }

    @Nullable
    private static String trimToNull(@Nullable String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private DashboardData.Session toSession(ChargingSession s, List<Tariff> tariffs) {
        BigDecimal energy = energyOf(s);
        Long duration = s.stopTimestamp() == null
            ? null
            : Math.max(0, new Duration(s.startTimestamp(), s.stopTimestamp()).getStandardSeconds());

        return new DashboardData.Session(s.transactionPk(), s.chargeBoxId(), s.connectorId(), s.idTag(),
            format(s.startTimestamp()), format(s.stopTimestamp()), duration, energy, cost(s, energy, tariffs), s.stopReason());
    }

    private List<EnergyBucket> getBuckets(List<ChargingSession> stopped, LocalDate first, int count,
                                          PlusFunction plus, Function<LocalDate, LocalDate> toBucket) {
        Map<LocalDate, List<ChargingSession>> grouped = stopped.stream()
            .collect(Collectors.groupingBy(s -> toBucket.apply(stopDate(s))));

        List<EnergyBucket> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            LocalDate date = plus.apply(first, i);
            List<ChargingSession> sessions = grouped.getOrDefault(date, List.of());
            BigDecimal energy = sessions.stream()
                .map(DashboardService::energyOf)
                .filter(e -> e != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(new EnergyBucket(date.toString(), energy, sessions.size()));
        }
        return result;
    }

    private LocalDate stopDate(ChargingSession session) {
        return session.stopTimestamp().withZone(timeZone).toLocalDate();
    }

    @Nullable
    /**
     * The card was not accepted, so nothing was charged. With energy, it was a real session that was ended for this reason.
     */
    static boolean isRefused(ChargingSession s) {
        BigDecimal energy = energyOf(s);
        return Reason.DE_AUTHORIZED.value().equals(s.stopReason()) && energy != null && energy.signum() == 0;
    }

    private static BigDecimal energyOf(ChargingSession s) {
        return difference(s.startValue(), s.stopValue());
    }

    @Nullable
    private static BigDecimal cost(ChargingSession session, @Nullable BigDecimal energy, List<Tariff> tariffs) {
        return TariffService.cost(energy, TariffService.findAt(tariffs, session.startTimestamp()));
    }

    // -------------------------------------------------------------------------
    // Numbers
    // -------------------------------------------------------------------------

    /**
     * @return kWh, or null if a value is missing, not a number, or if the meter went backwards
     */
    @Nullable
    private static BigDecimal difference(@Nullable String startWh, @Nullable String endWh) {
        BigDecimal start = parse(startWh);
        BigDecimal end = parse(endWh);
        if (start == null || end == null || end.compareTo(start) < 0) {
            return null;
        }
        return toKilo(end.subtract(start));
    }

    @Nullable
    private static BigDecimal toKilo(@Nullable BigDecimal value) {
        return value == null ? null : value.divide(THOUSAND, 3, RoundingMode.HALF_UP);
    }

    @Nullable
    private static BigDecimal parse(@Nullable String value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean isEmpty(@Nullable String s) {
        return s == null || s.isEmpty();
    }

    private static String key(String chargeBoxId, int connectorId) {
        return connectorId + "/" + chargeBoxId;
    }

    @FunctionalInterface
    private interface PlusFunction {
        LocalDate apply(LocalDate date, int amount);
    }
}
