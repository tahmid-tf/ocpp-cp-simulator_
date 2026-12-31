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

import de.rwth.idsg.steve.SteveException;
import de.rwth.idsg.steve.config.WebSocketConfiguration;
import de.rwth.idsg.steve.ocpp.CommunicationTask;
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.ocpp.RequestResult;
import de.rwth.idsg.steve.ocpp.ws.SessionContextStoreHolder;
import de.rwth.idsg.steve.ocpp.ws.data.OcppJsonError;
import de.rwth.idsg.steve.ocpp.ws.data.SessionContext;
import de.rwth.idsg.steve.repository.ChargePointRepository;
import de.rwth.idsg.steve.repository.ChargingProfileRepository;
import de.rwth.idsg.steve.repository.DashboardRepository;
import de.rwth.idsg.steve.repository.ReservationRepository;
import de.rwth.idsg.steve.repository.TaskStore;
import de.rwth.idsg.steve.repository.TransactionRepository;
import de.rwth.idsg.steve.repository.dto.ChargingProfile;
import de.rwth.idsg.steve.repository.dto.ChargingProfileAssignment;
import de.rwth.idsg.steve.repository.dto.ConnectorStatus;
import de.rwth.idsg.steve.repository.dto.OcppTag;
import de.rwth.idsg.steve.repository.dto.Reservation;
import de.rwth.idsg.steve.utils.ConnectorStatusFilter;
import de.rwth.idsg.steve.utils.JsonUtils;
import de.rwth.idsg.steve.web.dto.ChargingProfileAssignmentQueryForm;
import de.rwth.idsg.steve.web.dto.ChargingProfileForm;
import de.rwth.idsg.steve.web.dto.ConnectorStatusForm;
import de.rwth.idsg.steve.web.dto.EvCommandReply;
import de.rwth.idsg.steve.web.dto.EvStation;
import de.rwth.idsg.steve.web.dto.OcppJsonStatus;
import de.rwth.idsg.steve.web.dto.OcppTagForm;
import de.rwth.idsg.steve.web.dto.OcppTagQueryForm.OcppTagQueryFormForApi;
import de.rwth.idsg.steve.web.dto.ReservationQueryForm;
import de.rwth.idsg.steve.web.dto.ocpp.CancelReservationParams;
import de.rwth.idsg.steve.web.dto.ocpp.ChangeAvailabilityParams;
import de.rwth.idsg.steve.web.dto.ocpp.ChangeConfigurationParams;
import de.rwth.idsg.steve.web.dto.ocpp.ClearChargingProfileFilterType;
import de.rwth.idsg.steve.web.dto.ocpp.ClearChargingProfileParams;
import de.rwth.idsg.steve.web.dto.ocpp.GetConfigurationParams;
import de.rwth.idsg.steve.web.dto.ocpp.MultipleChargePointSelect;
import de.rwth.idsg.steve.web.dto.ocpp.RemoteStartTransactionParams;
import de.rwth.idsg.steve.web.dto.ocpp.RemoteStopTransactionParams;
import de.rwth.idsg.steve.web.dto.ocpp.ReserveNowParams;
import de.rwth.idsg.steve.web.dto.ocpp.ResetParams;
import de.rwth.idsg.steve.web.dto.ocpp.SendLocalListParams;
import de.rwth.idsg.steve.web.dto.ocpp.SetChargingProfileParams;
import de.rwth.idsg.steve.web.dto.ocpp.SingleChargePointSelect;
import de.rwth.idsg.steve.web.dto.ocpp.UnlockConnectorParams;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ocpp.cp._2015._10.AvailabilityType;
import ocpp.cp._2015._10.ChargingProfileKindType;
import ocpp.cp._2015._10.ChargingProfilePurposeType;
import ocpp.cp._2015._10.ChargingProfileStatus;
import ocpp.cp._2015._10.ChargingRateUnitType;
import ocpp.cp._2015._10.ResetType;
import ocpp.cp._2015._10.UpdateType;
import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Behind the page "EV Configuration". Every command checks its input here again, whatever the page allows.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvConfigService {

    public static final int MIN_AMPERE = 6;
    /** The rated current of each connector. A limit can only lower it. */
    public static final int MAX_AMPERE = 16;

    public static final int MIN_RESERVATION_MINUTES = 5;
    public static final int MAX_RESERVATION_MINUTES = 24 * 60;

    private static final int LIMIT_STACK_LEVEL = 0;
    private static final ChargingProfilePurposeType LIMIT_PURPOSE = ChargingProfilePurposeType.TX_DEFAULT_PROFILE;
    private static final String LIMIT_NOTE = "Created by the page EV Configuration";

    private static final int DEFAULT_LOCAL_LIST_MAX = 64;
    private static final int LOCAL_LIST_VERSION_TIMEOUT_SECONDS = 15;

    private final ChargePointService chargePointService;
    private final ChargePointServiceClient client;
    private final ChargePointRepository chargePointRepository;
    private final ChargingProfileRepository chargingProfileRepository;
    private final ReservationRepository reservationRepository;
    private final TransactionRepository transactionRepository;
    private final DashboardRepository dashboardRepository;
    private final OcppTagService ocppTagService;
    private final DashboardService dashboardService;
    private final SessionContextStoreHolder sessionContextStoreHolder;
    private final TaskStore taskStore;
    private final Validator validator;

    // -------------------------------------------------------------------------
    // Station
    // -------------------------------------------------------------------------

    public EvStation getStation(String chargeBoxId) {
        checkRegistered(chargeBoxId);
        Integer pk = chargePointRepository.getChargeBoxIdPkPair(List.of(chargeBoxId)).get(chargeBoxId);
        Map<String, String> configuration = getConfiguration(pk);

        var statusForm = new ConnectorStatusForm();
        statusForm.setChargeBoxId(chargeBoxId);
        statusForm.setConnectorZeroStrategy(ConnectorStatusFilter.Strategy.InheritFromStation);
        Map<Integer, String> status = chargePointService.getChargePointConnectorStatus(statusForm).stream()
            .collect(Collectors.toMap(ConnectorStatus::getConnectorId, ConnectorStatus::getStatus, (a, b) -> a));

        List<EvStation.Connector> connectors = chargePointService.getNonZeroConnectorIds(chargeBoxId).stream()
            .sorted()
            .map(id -> new EvStation.Connector(id, status.get(id), getCurrentLimit(chargeBoxId, id)))
            .toList();

        List<EvStation.Setting> settings = Arrays.stream(EvSetting.values())
            .map(s -> new EvStation.Setting(s, configuration.get(s.name())))
            .toList();

        return new EvStation(chargeBoxId, pk, isOnline(chargeBoxId), connectors, settings, getNetwork(chargeBoxId));
    }

    /**
     * Only the keys in {@link EvSetting}, because others might be secret.
     */
    private Map<String, String> getConfiguration(Integer chargeBoxPk) {
        var json = chargePointService.getDetails(chargeBoxPk).getChargeBox().getOcppConfiguration();
        return Arrays.stream(EvSetting.values())
            .map(Enum::name)
            .filter(key -> JsonUtils.getPropertyValueAsString(json, key) != null)
            .collect(Collectors.toMap(key -> key, key -> JsonUtils.getPropertyValueAsString(json, key)));
    }

    @Nullable
    private EvStation.Network getNetwork(String chargeBoxId) {
        OcppJsonStatus status = chargePointService.getOcppJsonStatus().stream()
            .filter(s -> chargeBoxId.equals(s.getChargeBoxId()))
            .reduce((a, b) -> b)
            .orElse(null);
        if (status == null) {
            return null;
        }

        var contexts = sessionContextStoreHolder.getOrCreate(status.getVersion()).getReadOnlyMap().get(chargeBoxId);
        var session = contexts == null
            ? null
            : contexts.stream().map(SessionContext::getSession).filter(s -> s.getId().equals(status.getSessionId())).findFirst().orElse(null);
        if (session == null) {
            return null;
        }

        String serverUrl = null;
        InetSocketAddress local = session.getLocalAddress();
        if (local != null && local.getAddress() != null && session.getUri() != null) {
            // as in the URL that the station uses, but without its ID
            String path = session.getUri().getPath();
            int end = path == null ? -1 : path.indexOf(WebSocketConfiguration.PATH_INFIX);
            if (end >= 0) {
                String infix = WebSocketConfiguration.PATH_INFIX.substring(0, WebSocketConfiguration.PATH_INFIX.length() - 1);
                serverUrl = "ws://" + local.getAddress().getHostAddress() + ":" + local.getPort() + path.substring(0, end) + infix;
            }
        }

        InetSocketAddress remote = session.getRemoteAddress();
        return new EvStation.Network(
            remote == null || remote.getAddress() == null ? null : remote.getAddress().getHostAddress(),
            serverUrl, status.getVersion().getValue(),
            dashboardService.format(status.getConnectedSinceDT()), dashboardService.format(status.getLastHeartbeatDT())
        );
    }

    private boolean isOnline(String chargeBoxId) {
        return chargePointService.getChargeBoxIdsOfConnectedJsonStations().contains(chargeBoxId);
    }

    // -------------------------------------------------------------------------
    // Cards
    // -------------------------------------------------------------------------

    public List<OcppTag.OcppTagOverview> getCards() {
        return ocppTagService.getOverview(new OcppTagQueryFormForApi());
    }

    public void addCard(@Nullable String idTag, @Nullable String note, @Nullable DateTime expiry) {
        var form = new OcppTagForm();
        form.setIdTag(idTag);
        form.setNote(note);
        form.setExpiryDate(expiry);

        String problems = validator.validate(form).stream()
            .map(ConstraintViolation::getMessage)
            .sorted()
            .collect(Collectors.joining(". "));
        if (!problems.isEmpty()) {
            throw new SteveException.BadRequest(problems);
        }
        if (!ocppTagService.getIdTags(List.of(idTag)).isEmpty()) {
            throw new SteveException.BadRequest("This card is already registered");
        }
        ocppTagService.addOcppTag(form);
    }

    /**
     * SteVe has no flag for this. A card that is allowed to have 0 sessions is a blocked card.
     */
    public void setCardBlocked(int ocppTagPk, boolean blocked) {
        var details = ocppTagService.getDetails(ocppTagPk);
        var form = new OcppTagForm();
        form.setOcppTagPk(ocppTagPk);
        form.setIdTag(details.getIdTag());
        form.setParentIdTag(details.getParentIdTag());
        form.setExpiryDate(details.getExpiryDate());
        form.setNote(details.getNote());
        int unblocked = ChargePasswordService.ID_TAG.equals(details.getIdTag()) ? ChargePasswordService.NO_SESSION_LIMIT : 1;
        form.setMaxActiveTransactionCount(blocked ? 0 : unblocked);
        ocppTagService.updateOcppTag(form);
    }

    /**
     * The database deletes all sessions of a card together with the card. This would silently remove them from the
     * energy totals and the revenue, therefore only unused cards can be deleted here.
     */
    public void deleteCard(int ocppTagPk) {
        String idTag = ocppTagService.getDetails(ocppTagPk).getIdTag();
        if (dashboardRepository.hasSessions(idTag)) {
            throw new SteveException.BadRequest("This card has charging sessions, which would be deleted with it. Block the card instead.");
        }
        ocppTagService.deleteOcppTag(ocppTagPk);
    }

    public int sendCards(String chargeBoxId) {
        checkOnline(chargeBoxId);

        int cardCount = ocppTagService.getIdTags().size();
        int max = getLocalListMax(chargeBoxId);
        if (cardCount > max) {
            throw new SteveException.BadRequest("The charger accepts at most " + max + " cards at once, but there are " + cardCount);
        }

        int version = getLocalListVersion(chargeBoxId);
        if (version < 0) {
            throw new SteveException.BadRequest("The charger does not support an offline card list");
        }

        var params = select(new SendLocalListParams(), chargeBoxId);
        params.setUpdateType(UpdateType.FULL);
        params.setListVersion(version + 1);
        params.setSendEmptyListWhenFull(cardCount == 0);
        return client.sendLocalList(params);
    }

    private int getLocalListMax(String chargeBoxId) {
        Integer pk = chargePointRepository.getChargeBoxIdPkPair(List.of(chargeBoxId)).get(chargeBoxId);
        String value = JsonUtils.getPropertyValueAsString(
            chargePointService.getDetails(pk).getChargeBox().getOcppConfiguration(), "SendLocalListMaxLength");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return DEFAULT_LOCAL_LIST_MAX;
        }
    }

    private int getLocalListVersion(String chargeBoxId) {
        var result = new CompletableFuture<Integer>();
        client.getLocalListVersion(select(new MultipleChargePointSelect(), chargeBoxId), new OcppCallback<>() {
            @Override
            public void success(CommunicationTask<?, Integer> task, String id, Integer response) {
                result.complete(response);
            }

            @Override
            public void success(CommunicationTask<?, Integer> task, String id, OcppJsonError error) {
                result.completeExceptionally(new SteveException(error.toString()));
            }

            @Override
            public void failed(CommunicationTask<?, Integer> task, String id, Exception e) {
                result.completeExceptionally(e);
            }
        });

        try {
            return result.get(LOCAL_LIST_VERSION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SteveException("Interrupted", e);
        } catch (Exception e) {
            log.warn("Could not get the local list version of '{}'", chargeBoxId, e);
            throw new SteveException.BadRequest("The charger did not tell the version of its card list. Nothing was changed.");
        }
    }

    // -------------------------------------------------------------------------
    // Settings and current limit
    // -------------------------------------------------------------------------

    public int readSettings(String chargeBoxId) {
        checkOnline(chargeBoxId);
        return client.getConfiguration(select(new GetConfigurationParams(), chargeBoxId));
    }

    public int changeSetting(String chargeBoxId, String key, String input) {
        EvSetting setting = EvSetting.fromKey(key);
        String value = setting.check(input);
        checkOnline(chargeBoxId);

        var params = select(new ChangeConfigurationParams(), chargeBoxId);
        if (setting.isStandardKey()) {
            params.setKeyType(ChangeConfigurationParams.ConfigurationKeyType.PREDEFINED);
            params.setConfKey(setting.name());
        } else {
            params.setKeyType(ChangeConfigurationParams.ConfigurationKeyType.CUSTOM);
            params.setCustomConfKey(setting.name());
        }
        params.setValue(value);
        return client.changeConfiguration(params);
    }

    public int setCurrentLimit(String chargeBoxId, Integer connectorId, Integer ampere) {
        if (ampere == null || ampere < MIN_AMPERE || ampere > MAX_AMPERE) {
            throw new SteveException.BadRequest("The limit must be between " + MIN_AMPERE + " and " + MAX_AMPERE + " A");
        }
        checkConnector(chargeBoxId, connectorId);
        checkOnline(chargeBoxId);

        var period = new ChargingProfileForm.SchedulePeriod();
        period.setStartPeriodInSeconds(0);
        period.setPowerLimit(BigDecimal.valueOf(ampere));

        // A new profile for every change. The old one stays valid until the station accepts the new one.
        var form = new ChargingProfileForm();
        form.setDescription("Current limit " + ampere + " A, " + chargeBoxId + " connector " + connectorId);
        form.setNote(LIMIT_NOTE);
        form.setStackLevel(LIMIT_STACK_LEVEL);
        form.setChargingProfilePurpose(LIMIT_PURPOSE);
        form.setChargingProfileKind(ChargingProfileKindType.RELATIVE);
        form.setChargingRateUnit(ChargingRateUnitType.A);
        form.setSchedulePeriods(List.of(period));
        int profilePk = chargingProfileRepository.add(form);

        var params = select(new SetChargingProfileParams(), chargeBoxId);
        params.setConnectorId(connectorId);
        params.setChargingProfilePk(profilePk);

        return client.setChargingProfile(params, new OcppCallback<>() {
            @Override
            public void success(CommunicationTask<?, ChargingProfileStatus> task, String id, ChargingProfileStatus response) {
                if (response == ChargingProfileStatus.ACCEPTED) {
                    // the station replaces a profile with the same purpose and stack level. do the same in database.
                    chargingProfileRepository.clearProfile(id, connectorId, LIMIT_PURPOSE, LIMIT_STACK_LEVEL);
                    chargingProfileRepository.setProfile(profilePk, id, connectorId);
                } else {
                    chargingProfileRepository.delete(profilePk);
                }
            }

            @Override
            public void success(CommunicationTask<?, ChargingProfileStatus> task, String id, OcppJsonError error) {
                chargingProfileRepository.delete(profilePk);
            }

            @Override
            public void failed(CommunicationTask<?, ChargingProfileStatus> task, String id, Exception e) {
                chargingProfileRepository.delete(profilePk);
            }
        });
    }

    public int removeCurrentLimit(String chargeBoxId, Integer connectorId) {
        checkConnector(chargeBoxId, connectorId);
        checkOnline(chargeBoxId);

        var params = select(new ClearChargingProfileParams(), chargeBoxId);
        params.setFilterType(ClearChargingProfileFilterType.OtherParameters);
        params.setConnectorId(connectorId);
        params.setChargingProfilePurpose(LIMIT_PURPOSE);
        params.setStackLevel(LIMIT_STACK_LEVEL);
        return client.clearChargingProfile(params);
    }

    @Nullable
    private BigDecimal getCurrentLimit(String chargeBoxId, int connectorId) {
        var query = new ChargingProfileAssignmentQueryForm();
        query.setChargeBoxId(chargeBoxId);
        return chargingProfileRepository.getAssignments(query).stream()
            .filter(a -> a.getConnectorId() == connectorId)
            .map(ChargingProfileAssignment::getChargingProfilePk)
            .map(chargingProfileRepository::getDetails)
            .filter(d -> LIMIT_NOTE.equals(d.getProfile().getNote()))
            .map(ChargingProfile.Details::getPeriods)
            .filter(p -> !p.isEmpty())
            .map(p -> p.getFirst().getPowerLimit())
            .findFirst()
            .orElse(null);
    }

    // -------------------------------------------------------------------------
    // Reservations
    // -------------------------------------------------------------------------

    public List<Reservation> getReservations(String chargeBoxId) {
        List<Integer> active = reservationRepository.getActiveReservationIds(chargeBoxId);
        if (active.isEmpty()) {
            return List.of();
        }
        var form = new ReservationQueryForm();
        form.setReservationId(active);
        return reservationRepository.getReservations(form);
    }

    public int reserve(String chargeBoxId, Integer connectorId, String idTag, Integer minutes) {
        if (minutes == null || minutes < MIN_RESERVATION_MINUTES || minutes > MAX_RESERVATION_MINUTES) {
            throw new SteveException.BadRequest(
                "The duration must be between " + MIN_RESERVATION_MINUTES + " and " + MAX_RESERVATION_MINUTES + " minutes");
        }
        checkConnector(chargeBoxId, connectorId);
        checkUsableCard(idTag);
        checkOnline(chargeBoxId);

        var params = select(new ReserveNowParams(), chargeBoxId);
        params.setConnectorId(connectorId);
        params.setIdTag(idTag);
        params.setExpiry(DateTime.now().plusMinutes(minutes));
        return client.reserveNow(params);
    }

    public int cancelReservation(String chargeBoxId, Integer reservationId) {
        checkOnline(chargeBoxId);
        if (reservationId == null || !reservationRepository.getActiveReservationIds(chargeBoxId).contains(reservationId)) {
            throw new SteveException.BadRequest("This reservation is not active any more");
        }

        var params = select(new CancelReservationParams(), chargeBoxId);
        params.setReservationId(reservationId);
        return client.cancelReservation(params);
    }

    // -------------------------------------------------------------------------
    // Controls
    // -------------------------------------------------------------------------

    public List<Integer> getActiveTransactionIds(String chargeBoxId) {
        return transactionRepository.getActiveTransactionIds(chargeBoxId);
    }

    /** Cards that can start a session or reserve a connector now */
    public List<String> getUsableCards() {
        return ocppTagService.getActiveIdTags();
    }

    public int start(String chargeBoxId, Integer connectorId, String idTag) {
        checkConnector(chargeBoxId, connectorId);
        checkUsableCard(idTag);
        checkOnline(chargeBoxId);

        var params = select(new RemoteStartTransactionParams(), chargeBoxId);
        params.setConnectorId(connectorId);
        params.setIdTag(idTag);
        return client.remoteStartTransaction(params);
    }

    public int stop(String chargeBoxId, Integer transactionId) {
        checkOnline(chargeBoxId);
        if (transactionId == null || !getActiveTransactionIds(chargeBoxId).contains(transactionId)) {
            throw new SteveException.BadRequest("This session is not active any more");
        }

        var params = select(new RemoteStopTransactionParams(), chargeBoxId);
        params.setTransactionId(transactionId);
        return client.remoteStopTransaction(params);
    }

    public int unlock(String chargeBoxId, Integer connectorId) {
        checkConnector(chargeBoxId, connectorId);
        checkOnline(chargeBoxId);

        var params = select(new UnlockConnectorParams(), chargeBoxId);
        params.setConnectorId(connectorId);
        return client.unlockConnector(params);
    }

    public int changeAvailability(String chargeBoxId, Integer connectorId, boolean available) {
        checkConnector(chargeBoxId, connectorId);
        checkOnline(chargeBoxId);

        var params = select(new ChangeAvailabilityParams(), chargeBoxId);
        params.setConnectorId(connectorId);
        params.setAvailType(available ? AvailabilityType.OPERATIVE : AvailabilityType.INOPERATIVE);
        return client.changeAvailability(params);
    }

    public int restart(String chargeBoxId) {
        checkOnline(chargeBoxId);
        var params = select(new ResetParams(), chargeBoxId);
        params.setResetType(ResetType.SOFT);
        return client.reset(params);
    }

    // -------------------------------------------------------------------------
    // Answers of the station
    // -------------------------------------------------------------------------

    public EvCommandReply getReply(int taskId) {
        CommunicationTask<?, ?> task = taskStore.get(taskId);
        Map<String, RequestResult> results = task.getResultMap();
        RequestResult result = results.values().iterator().next();
        return new EvCommandReply(taskId, task.isFinished(), result.getResponse(), result.getErrorMessage());
    }

    // -------------------------------------------------------------------------
    // Checks
    // -------------------------------------------------------------------------

    private void checkRegistered(@Nullable String chargeBoxId) {
        if (chargeBoxId == null || !chargePointService.getChargeBoxIds().contains(chargeBoxId)) {
            throw new SteveException.BadRequest("Unknown charger");
        }
    }

    private void checkOnline(@Nullable String chargeBoxId) {
        checkRegistered(chargeBoxId);
        if (!isOnline(chargeBoxId)) {
            throw new SteveException.BadRequest("The charger is offline. Nothing was sent.");
        }
    }

    private void checkConnector(@Nullable String chargeBoxId, @Nullable Integer connectorId) {
        checkRegistered(chargeBoxId);
        if (connectorId == null || !chargePointService.getNonZeroConnectorIds(chargeBoxId).contains(connectorId)) {
            throw new SteveException.BadRequest("Unknown connector");
        }
    }

    private void checkUsableCard(@Nullable String idTag) {
        if (idTag == null || !getUsableCards().contains(idTag)) {
            throw new SteveException.BadRequest("Select a card that is not blocked, expired or already charging");
        }
    }

    private static <T extends MultipleChargePointSelect> T select(T params, String chargeBoxId) {
        params.setChargeBoxIdList(List.of(Objects.requireNonNull(chargeBoxId)));
        return params;
    }

    private static <T extends SingleChargePointSelect> T select(T params, String chargeBoxId) {
        params.setChargeBoxIdList(List.of(Objects.requireNonNull(chargeBoxId)));
        return params;
    }
}
