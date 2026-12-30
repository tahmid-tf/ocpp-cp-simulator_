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
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.ocpp.ws.SessionContextStoreHolder;
import de.rwth.idsg.steve.ocpp.ws.data.OcppJsonError;
import de.rwth.idsg.steve.repository.ChargePointRepository;
import de.rwth.idsg.steve.repository.ChargingProfileRepository;
import de.rwth.idsg.steve.repository.DashboardRepository;
import de.rwth.idsg.steve.repository.ReservationRepository;
import de.rwth.idsg.steve.repository.TaskStore;
import de.rwth.idsg.steve.repository.TransactionRepository;
import de.rwth.idsg.steve.repository.dto.ChargePoint;
import de.rwth.idsg.steve.repository.dto.OcppTag;
import de.rwth.idsg.steve.web.dto.ChargingProfileForm;
import de.rwth.idsg.steve.web.dto.OcppTagForm;
import de.rwth.idsg.steve.web.dto.ocpp.ChangeConfigurationParams;
import de.rwth.idsg.steve.web.dto.ocpp.SendLocalListParams;
import de.rwth.idsg.steve.web.dto.ocpp.SetChargingProfileParams;
import jakarta.validation.Validation;
import jooq.steve.db.tables.records.ChargeBoxRecord;
import ocpp.cp._2015._10.ChargingProfilePurposeType;
import ocpp.cp._2015._10.ChargingProfileStatus;
import ocpp.cp._2015._10.ChargingRateUnitType;
import org.joda.time.DateTime;
import org.jooq.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class EvConfigServiceTest {

    private static final int PROFILE_PK = 55;

    @Mock private ChargePointService chargePointService;
    @Mock private ChargePointServiceClient client;
    @Mock private ChargePointRepository chargePointRepository;
    @Mock private ChargingProfileRepository chargingProfileRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private DashboardRepository dashboardRepository;
    @Mock private OcppTagService ocppTagService;
    @Mock private DashboardService dashboardService;
    @Mock private SessionContextStoreHolder sessionContextStoreHolder;
    @Mock private TaskStore taskStore;

    private EvConfigService service;

    @BeforeEach
    public void setup() {
        service = new EvConfigService(chargePointService, client, chargePointRepository, chargingProfileRepository,
            reservationRepository, transactionRepository, dashboardRepository, ocppTagService, dashboardService,
            sessionContextStoreHolder, taskStore, Validation.buildDefaultValidatorFactory().getValidator());

        when(chargePointService.getChargeBoxIds()).thenReturn(List.of("Z1", "OFF"));
        when(chargePointService.getChargeBoxIdsOfConnectedJsonStations()).thenReturn(Set.of("Z1"));
        when(chargePointService.getNonZeroConnectorIds(any())).thenReturn(List.of(1, 2));
        when(chargePointRepository.getChargeBoxIdPkPair(any())).thenReturn(Map.of("Z1", 9));
        when(chargePointService.getDetails(9)).thenReturn(new ChargePoint.Details(
            new ChargeBoxRecord().setOcppConfiguration(JSON.valueOf(
                "{\"MeterValueSampleInterval\":\"30\",\"AuthorizationKey\":\"secret\",\"SendLocalListMaxLength\":\"2\"}")),
            null, List.of(), Map.of()));
        when(chargingProfileRepository.add(any())).thenReturn(PROFILE_PK);
        when(ocppTagService.getActiveIdTags()).thenReturn(List.of("CARD"));
    }

    @Test
    public void onlyListedSettingsCanBeChanged() {
        for (String key : new String[]{"AuthorizationKey", "SecurityProfile", "AllowOfflineTxForUnknownId", "", null}) {
            assertBadRequest(() -> service.changeSetting("Z1", key, "1"));
        }
        for (String value : new String[]{"9", "901", "abc", "-30", "1.5", "", null, "99999999999"}) {
            assertBadRequest(() -> service.changeSetting("Z1", "MeterValueSampleInterval", value));
        }
        assertBadRequest(() -> service.changeSetting("Z1", "LocalAuthListEnabled", "yes"));
        assertBadRequest(() -> service.changeSetting("Z1", "QRCode1", "a\nb"));
        assertBadRequest(() -> service.changeSetting("Z1", "QRCode1", "a".repeat(201)));
        verifyNoInteractions(client);
    }

    @Test
    public void standardAndManufacturerSettings() {
        service.changeSetting("Z1", "MeterValueSampleInterval", " 60 ");
        service.changeSetting("Z1", "QRCode1", null);

        var captor = ArgumentCaptor.forClass(ChangeConfigurationParams.class);
        verify(client, times(2)).changeConfiguration(captor.capture());
        assertEquals("MeterValueSampleInterval", captor.getAllValues().get(0).getConfKey());
        assertEquals("60", captor.getAllValues().get(0).getValue());
        assertEquals("QRCode1", captor.getAllValues().get(1).getCustomConfKey());
        assertEquals("", captor.getAllValues().get(1).getValue());
    }

    @Test
    public void secretSettingsAreNotOnThePage() {
        var station = service.getStation("Z1");

        assertEquals("30", station.settings().getFirst().value());
        assertFalse(station.toString().contains("secret"));
        assertNull(station.network());
        assertNull(station.connectors().getFirst().currentLimit());
    }

    @Test
    public void currentLimitRange() {
        for (Integer ampere : new Integer[]{null, -1, 0, 5, 17, 32}) {
            assertBadRequest(() -> service.setCurrentLimit("Z1", 1, ampere));
        }
        for (Integer connector : new Integer[]{null, 0, 3}) {
            assertBadRequest(() -> service.setCurrentLimit("Z1", connector, 10));
        }
        verifyNoInteractions(client);
        verify(chargingProfileRepository, never()).add(any());
    }

    @Test
    public void acceptedLimitReplacesTheOldOne() {
        for (int ampere : new int[]{EvConfigService.MIN_AMPERE, EvConfigService.MAX_AMPERE}) {
            service.setCurrentLimit("Z1", 1, ampere);
        }
        var form = ArgumentCaptor.forClass(ChargingProfileForm.class);
        verify(chargingProfileRepository, times(2)).add(form.capture());
        assertEquals(new BigDecimal("16"), form.getValue().getSchedulePeriods().getFirst().getPowerLimit());
        assertEquals(ChargingRateUnitType.A, form.getValue().getChargingRateUnit());

        limitCallback().success(null, "Z1", ChargingProfileStatus.ACCEPTED);

        InOrder order = inOrder(chargingProfileRepository);
        order.verify(chargingProfileRepository).clearProfile("Z1", 1, ChargingProfilePurposeType.TX_DEFAULT_PROFILE, 0);
        order.verify(chargingProfileRepository).setProfile(PROFILE_PK, "Z1", 1);
        verify(chargingProfileRepository, never()).delete(anyInt());
    }

    @Test
    public void rejectedLimitKeepsTheOldOne() {
        service.setCurrentLimit("Z1", 1, 10);
        var callback = limitCallback();
        callback.success(null, "Z1", ChargingProfileStatus.REJECTED);
        callback.success(null, "Z1", mock(OcppJsonError.class));
        callback.failed(null, "Z1", new RuntimeException());

        verify(chargingProfileRepository, times(3)).delete(PROFILE_PK);
        verify(chargingProfileRepository, never()).clearProfile(any(), any(), any(), any());
        verify(chargingProfileRepository, never()).setProfile(anyInt(), any(), anyInt());
    }

    @Test
    public void nothingIsSentToOfflineOrUnknownStations() {
        for (String id : new String[]{"OFF", "NOPE", null}) {
            assertBadRequest(() -> service.changeSetting(id, "MeterValueSampleInterval", "60"));
            assertBadRequest(() -> service.setCurrentLimit(id, 1, 10));
            assertBadRequest(() -> service.removeCurrentLimit(id, 1));
            assertBadRequest(() -> service.reserve(id, 1, "CARD", 30));
            assertBadRequest(() -> service.cancelReservation(id, 1));
            assertBadRequest(() -> service.start(id, 1, "CARD"));
            assertBadRequest(() -> service.stop(id, 1));
            assertBadRequest(() -> service.unlock(id, 1));
            assertBadRequest(() -> service.changeAvailability(id, 1, true));
            assertBadRequest(() -> service.restart(id));
            assertBadRequest(() -> service.sendCards(id));
            assertBadRequest(() -> service.readSettings(id));
        }
        verifyNoInteractions(client);
    }

    @Test
    public void startAndReserveNeedAUsableCard() {
        assertBadRequest(() -> service.start("Z1", 1, "BLOCKED"));
        assertBadRequest(() -> service.reserve("Z1", 1, null, 30));
        assertBadRequest(() -> service.reserve("Z1", 1, "CARD", 4));
        assertBadRequest(() -> service.reserve("Z1", 1, "CARD", 1441));
        assertBadRequest(() -> service.stop("Z1", 77));
        assertBadRequest(() -> service.cancelReservation("Z1", 77));
        verifyNoInteractions(client);

        service.start("Z1", 1, "CARD");
        verify(client).remoteStartTransaction(any());
    }

    @Test
    public void cardWithSessionsIsNotDeleted() {
        card(3, "USED");
        card(4, "UNUSED");
        when(dashboardRepository.hasSessions("USED")).thenReturn(true);

        assertBadRequest(() -> service.deleteCard(3));
        service.deleteCard(4);

        verify(ocppTagService, never()).deleteOcppTag(3);
        verify(ocppTagService).deleteOcppTag(4);
    }

    @Test
    public void blockingKeepsTheOtherValues() {
        var expiry = DateTime.now().plusDays(1);
        when(ocppTagService.getDetails(3)).thenReturn((OcppTag.OcppTagDetails) new OcppTag.OcppTagDetails()
            .setOcppTagPk(3).setIdTag("CARD").setNote("note").setExpiryDate(expiry).setParentIdTag("P"));

        service.setCardBlocked(3, true);
        service.setCardBlocked(3, false);

        var captor = ArgumentCaptor.forClass(OcppTagForm.class);
        verify(ocppTagService, times(2)).updateOcppTag(captor.capture());
        var blocked = captor.getAllValues().get(0);
        assertEquals(0, blocked.getMaxActiveTransactionCount());
        assertEquals("note", blocked.getNote());
        assertEquals("P", blocked.getParentIdTag());
        assertEquals(expiry, blocked.getExpiryDate());
        assertEquals(1, captor.getAllValues().get(1).getMaxActiveTransactionCount());
    }

    @Test
    public void invalidCards() {
        when(ocppTagService.getIdTags(List.of("DUPLICATE"))).thenReturn(List.of("DUPLICATE"));
        for (String id : new String[]{null, "has space", "<b>", "a".repeat(21), "DUPLICATE"}) {
            assertBadRequest(() -> service.addCard(id, null, null));
        }
        assertBadRequest(() -> service.addCard("CARD", null, DateTime.now().minusDays(1)));
        verify(ocppTagService, never()).addOcppTag(any());

        service.addCard("CARD", null, null);
        verify(ocppTagService).addOcppTag(any());
    }

    @Test
    public void cardListIsSentWithTheNextVersion() {
        when(ocppTagService.getIdTags()).thenReturn(List.of("A", "B"));
        answerListVersion(4);

        service.sendCards("Z1");

        var captor = ArgumentCaptor.forClass(SendLocalListParams.class);
        verify(client).sendLocalList(captor.capture());
        assertEquals(5, captor.getValue().getListVersion());
        assertFalse(captor.getValue().getSendEmptyListWhenFull());
    }

    @Test
    public void cardListLimits() {
        when(ocppTagService.getIdTags()).thenReturn(List.of("A", "B", "C"));
        assertBadRequest(() -> service.sendCards("Z1"));

        when(ocppTagService.getIdTags()).thenReturn(List.of());
        answerListVersion(-1);
        assertBadRequest(() -> service.sendCards("Z1"));
        verify(client, never()).sendLocalList(any());

        answerListVersion(0);
        service.sendCards("Z1");
        var captor = ArgumentCaptor.forClass(SendLocalListParams.class);
        verify(client).sendLocalList(captor.capture());
        assertTrue(captor.getValue().getSendEmptyListWhenFull());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void card(int pk, String idTag) {
        when(ocppTagService.getDetails(pk)).thenReturn((OcppTag.OcppTagDetails) new OcppTag.OcppTagDetails().setIdTag(idTag));
    }

    @SuppressWarnings("unchecked")
    private OcppCallback<ChargingProfileStatus> limitCallback() {
        ArgumentCaptor<OcppCallback<ChargingProfileStatus>> captor = ArgumentCaptor.forClass(OcppCallback.class);
        verify(client, atLeastOnce())
            .setChargingProfile(any(SetChargingProfileParams.class), captor.capture());
        return captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private void answerListVersion(int version) {
        when(client.getLocalListVersion(any(), any(OcppCallback.class))).thenAnswer(i -> {
            ((OcppCallback<Integer>) i.getArgument(1)).success(null, "Z1", version);
            return 1;
        });
    }

    private static void assertBadRequest(Executable executable) {
        assertThrows(SteveException.BadRequest.class, executable);
    }
}
