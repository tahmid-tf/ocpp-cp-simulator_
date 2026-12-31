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
import de.rwth.idsg.steve.repository.dto.SessionQuery.Sort;
import de.rwth.idsg.steve.repository.dto.SessionQuery.State;
import de.rwth.idsg.steve.repository.dto.Tariff;
import de.rwth.idsg.steve.repository.dto.TransactionMeterValue;
import de.rwth.idsg.steve.web.dto.DashboardData;
import org.joda.time.DateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class DashboardServiceTest {

    // 01:00 on 1 March in Dhaka (UTC+6), but still 28 February in UTC
    private static final DateTime NOW = DateTime.parse("2026-02-28T19:00:00Z");

    @Mock private DashboardRepository dashboardRepository;
    @Mock private ChargePointService chargePointService;
    @Mock private TariffService tariffService;

    private DashboardService service;

    @BeforeEach
    public void setup() {
        var properties = new SteveProperties();
        properties.getDashboard().setTimeZone("Asia/Dhaka");
        service = new DashboardService(dashboardRepository, chargePointService, tariffService, properties);

        when(tariffService.getCurrency()).thenReturn("BDT");
        when(chargePointService.getChargeBoxIds()).thenReturn(List.of("Z1"));
        online("Z1");
        when(chargePointService.getChargePointConnectorStatus(any())).thenReturn(List.of(
            status(2, "Available"), status(1, "Charging"), status(0, "Available")));
    }

    @Test
    public void noData() {
        var data = service.getData(NOW);

        assertEquals(1, data.summary().chargersOnline());
        assertEquals(1, data.summary().chargersTotal());
        assertEquals(0, data.summary().activeSessions());
        assertNumber("0", data.summary().energyToday());
        assertNull(data.summary().revenueMonth());
        assertFalse(data.priceSet());
        assertEquals(30, data.daily().size());
        assertEquals(12, data.monthly().size());
        assertEquals(List.of(1, 2), data.connectors().stream().map(DashboardData.Connector::connectorId).toList());
        assertNull(data.connectors().getFirst().live());
    }

    @Test
    public void daysAndMonthsStartAtLocalMidnight() {
        stopped(
            finished(1, "2026-02-28T17:59:59Z", "0", "1000"),  // 23:59:59 on 28 February in Dhaka
            finished(2, "2026-02-28T18:00:00Z", "0", "2500")); // 00:00 on 1 March in Dhaka

        var data = service.getData(NOW);

        assertEquals("2026-03-01", data.daily().getLast().label());
        assertNumber("2.5", data.summary().energyToday());
        assertNumber("2.5", data.summary().energyMonth());
        assertEquals(1, data.summary().sessionsMonth());
        assertNumber("1", data.daily().get(28).energy());
        assertNumber("1", data.monthly().get(10).energy());
        // first day of the oldest month, at local midnight
        verify(dashboardRepository).getSessionsStoppedSince(DateTime.parse("2025-04-01T00:00:00+06:00")
            .withZone(service.getTimeZone()));
    }

    @Test
    public void sessionsComePageByPage() {
        when(dashboardRepository.countSessions(any())).thenReturn(51);
        when(dashboardRepository.getSessions(any(), anyInt(), anyInt())).thenReturn(List.of(finished(1, "2026-02-28T18:00:00Z", "0", "1000")));
        var day = java.time.LocalDate.of(2026, 3, 1);

        var page = service.getSessions(" CARD ", "", null, null, State.Finished, day, day, Sort.Energy, true, 99, 25);

        assertEquals(3, page.pageCount());
        assertEquals(3, page.page()); // the last one, because there is no page 99
        assertNumber("1", page.sessions().getFirst().energy());

        var query = ArgumentCaptor.forClass(SessionQuery.class);
        verify(dashboardRepository).getSessions(query.capture(), eq(50), eq(25));
        assertEquals("CARD", query.getValue().search());
        assertNull(query.getValue().chargeBoxId());
        // the whole day in Dhaka
        assertTrue(query.getValue().from().isEqual(DateTime.parse("2026-02-28T18:00:00Z")));
        assertTrue(query.getValue().to().isEqual(DateTime.parse("2026-03-01T18:00:00Z")));
    }

    @Test
    public void sessionsWithoutResultsOrWithStrangeInput() {
        var page = service.getSessions(null, null, null, null, State.All, java.time.LocalDate.of(2, 2, 28),
            java.time.LocalDate.of(9999, 12, 31), Sort.Id, true, -5, 100000);
        assertEquals(1, page.page());
        assertEquals(1, page.pageCount());
        assertEquals(100, page.pageSize());
        assertTrue(page.sessions().isEmpty());
    }

    @Test
    public void refusedCardsAreNoSessions() {
        DateTime time = DateTime.parse("2026-02-28T18:30:00Z");
        stopped(
            new ChargingSession(1, "Z1", 1, "CARD", time, "0", time, "0", "DeAuthorized"),
            new ChargingSession(2, "Z1", 1, "CARD", time, "0", time, "2000", "DeAuthorized"));

        var data = service.getData(NOW);

        assertEquals(1, data.summary().sessionsMonth());
        assertNumber("2", data.summary().energyMonth());
        assertEquals(2, data.recentSessions().size());
    }

    @Test
    public void invalidMeterValuesAreLeftOut() {
        stopped(
            finished(1, "2026-02-28T18:30:00Z", "abc", "1000"),
            finished(2, "2026-02-28T18:30:00Z", "5000", "1000"),
            finished(3, "2026-02-28T18:30:00Z", "0", null),
            finished(4, "2026-02-28T18:30:00Z", "1000", "4000"));
        tariffs(tariff("10", "0", "2026-01-01T00:00:00Z"));

        var data = service.getData(NOW);

        assertNumber("3", data.summary().energyToday());
        assertEquals(4, data.summary().sessionsMonth());
        assertNumber("30.00", data.summary().revenueMonth());
        assertEquals(3, data.summary().unpricedMonth());
        assertNull(data.recentSessions().getFirst().energy());
        assertNull(data.recentSessions().getFirst().cost());
    }

    @Test
    public void sessionKeepsThePriceOfItsStart() {
        // both start one hour before their stop
        stopped(
            finished(1, "2026-02-28T18:10:00Z", "0", "1000"),
            finished(2, "2026-02-28T18:50:00Z", "0", "1000"));
        tariffs(tariff("10", "1.5", "2026-01-01T00:00:00Z"), tariff("20", "0", "2026-02-28T17:30:00Z"));

        var data = service.getData(NOW);

        assertNumber("11.50", data.recentSessions().get(0).cost());
        assertNumber("20.00", data.recentSessions().get(1).cost());
        assertNumber("31.50", data.summary().revenueMonth());
        assertEquals(0, data.summary().unpricedMonth());
    }

    @Test
    public void sessionBeforeTheFirstPriceHasNoCost() {
        stopped(finished(1, "2026-02-28T18:10:00Z", "0", "1000"));
        tariffs(tariff("10", "0", "2026-02-28T18:00:00Z"));

        var data = service.getData(NOW);

        assertTrue(data.priceSet());
        assertNull(data.recentSessions().getFirst().cost());
        assertNull(data.summary().revenueMonth());
        assertEquals(1, data.summary().unpricedMonth());
    }

    @Test
    public void liveValuesWithThreePhases() {
        active(new ChargingSession(7, "Z1", 1, "CARD", NOW.minusMinutes(30), "10000", null, null, null));
        tariffs(tariff("10", "0", "2026-01-01T00:00:00Z"));
        values(
            value(20, "12.5", "Energy.Active.Import.Register", "kWh", null),
            value(20, "230", "Voltage", "V", "L1"),
            value(20, "231", "Voltage", "V", "L2"),
            value(20, "232", "Voltage", "V", "L3"),
            value(20, "10", "Current.Import", "A", "L1"),
            value(20, "2300", "Power.Active.Import", "W", "L1"),
            value(20, "2.31", "Power.Active.Import", "kW", "L2"),
            value(20, "2320", "Power.Active.Import", "W", "L3"),
            value(20, "0", "SoC", "Percent", null),
            value(50, "11000", "Energy.Active.Import.Register", "Wh", null),
            value(50, "229", "Voltage", "V", "L1"));

        var live = service.getData(NOW).connectors().getFirst().live();

        assertNumber("2.5", live.energy());
        assertNumber("25", live.cost());
        assertNumber("6.93", live.powerKw());
        assertEquals(List.of("L1", "L2", "L3"), live.voltage().stream().map(DashboardData.PhaseValue::phase).toList());
        assertNumber("230", live.voltage().getFirst().value());
        assertNull(live.stateOfCharge());
        assertEquals(1800, live.durationSeconds());
        assertEquals(20L, live.readingAgeSeconds());
        assertFalse(live.stale());
    }

    @Test
    public void missingMeasurandAndUnitMeansEnergyInWh() {
        active(new ChargingSession(7, "Z1", 1, "CARD", NOW.minusMinutes(30), "1000", null, null, null));
        values(value(91, "1500", null, null, null));

        var live = service.getData(NOW).connectors().getFirst().live();

        assertNumber("0.5", live.energy());
        assertNull(live.powerKw());
        assertNull(live.cost());
        assertTrue(live.stale());
    }

    @Test
    public void onlyTheLastActiveSessionOfAConnectorIsLive() {
        active(
            new ChargingSession(3, "Z1", 1, "OLD", NOW.minusDays(9), "0", null, null, null),
            new ChargingSession(7, "Z1", 1, "NEW", NOW.minusMinutes(1), "0", null, null, null));

        var data = service.getData(NOW);

        assertEquals("NEW", data.connectors().getFirst().live().idTag());
        assertNull(data.connectors().getFirst().live().readingAgeSeconds());
        assertEquals(1, data.summary().activeSessions());
    }

    @Test
    public void offlineCharger() {
        online();

        var data = service.getData(NOW);

        assertEquals(0, data.summary().chargersOnline());
        assertFalse(data.connectors().getFirst().online());
        assertEquals("Charging", data.connectors().getFirst().status());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void online(String... ids) {
        when(chargePointService.getChargeBoxIdsOfConnectedJsonStations()).thenReturn(Set.of(ids));
    }

    private void active(ChargingSession... sessions) {
        when(dashboardRepository.getActiveSessions()).thenReturn(List.of(sessions));
    }

    private void stopped(ChargingSession... sessions) {
        when(dashboardRepository.getSessionsStoppedSince(any())).thenReturn(List.of(sessions));
        when(dashboardRepository.getRecentSessions(anyInt())).thenReturn(List.of(sessions));
    }

    private void tariffs(Tariff... tariffs) {
        when(tariffService.getTariffs()).thenReturn(List.of(tariffs));
    }

    private void values(TransactionMeterValue... values) {
        when(dashboardRepository.getLatestMeterValues(7)).thenReturn(List.of(values));
    }

    private static ConnectorStatus status(int connectorId, String status) {
        return ConnectorStatus.builder().chargeBoxId("Z1").connectorId(connectorId).status(status).statusTimestamp(NOW).build();
    }

    private static ChargingSession finished(int id, String stop, String startValue, String stopValue) {
        DateTime stopTime = DateTime.parse(stop);
        return new ChargingSession(id, "Z1", 1, "CARD", stopTime.minusHours(1), startValue, stopTime, stopValue, "Local");
    }

    private static Tariff tariff(String price, String fee, String from) {
        return new Tariff(1, "BDT", new BigDecimal(price), new BigDecimal(fee), DateTime.parse(from));
    }

    private static TransactionMeterValue value(int secondsAgo, String value, String measurand, String unit, String phase) {
        return TransactionMeterValue.builder()
            .valueTimestamp(NOW.minusSeconds(secondsAgo)).value(value).measurand(measurand).unit(unit).phase(phase)
            .build();
    }

    private static void assertNumber(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }
}
