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

import de.rwth.idsg.steve.repository.OcppServerRepository;
import de.rwth.idsg.steve.repository.dto.UpdateTransactionParams;
import de.rwth.idsg.steve.service.dto.AuthTagContext;
import jooq.steve.db.enums.TransactionStopEventActor;
import jooq.steve.db.tables.records.TransactionRecord;
import ocpp.cs._2015._10.AuthorizationStatus;
import ocpp.cs._2015._10.IdTagInfo;
import ocpp.cs._2015._10.StartTransactionRequest;
import org.joda.time.DateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class RefusedTransactionTest {

    private static final DateTime TIME = DateTime.parse("2026-12-31T07:16:57Z");

    @Mock private OcppTagService ocppTagService;
    @Mock private ApplicationEventPublisher publisher;
    @Mock private OcppServerRepository ocppServerRepository;
    @Mock private CentralSystemService16_ServiceValidator serviceValidator;
    @InjectMocks private CentralSystemService16_Service centralSystem;

    @ParameterizedTest
    @EnumSource(value = AuthorizationStatus.class, names = "ACCEPTED", mode = EnumSource.Mode.EXCLUDE)
    public void refusedTransactionIsEnded(AuthorizationStatus status) {
        when(ocppServerRepository.getTransaction("Z1", null, 5)).thenReturn(new TransactionRecord());

        assertEquals(status, start(status));

        var captor = ArgumentCaptor.forClass(UpdateTransactionParams.class);
        verify(ocppServerRepository).updateTransaction(captor.capture());
        var stop = captor.getValue();
        assertEquals(5, stop.getTransactionId());
        assertEquals("1200", stop.getStopMeterValue());
        assertEquals(TIME, stop.getStopTimestamp());
        assertEquals("DeAuthorized", stop.getStopReason());
        // "station" would make the validator reject a StopTransaction that the station sends later
        assertEquals(TransactionStopEventActor.manual, stop.getEventActor());
    }

    @Test
    public void acceptedTransactionStaysActive() {
        start(AuthorizationStatus.ACCEPTED);
        verify(ocppServerRepository, never()).updateTransaction(any());
    }

    @Test
    public void repeatedStartKeepsTheRealStop() {
        when(ocppServerRepository.getTransaction("Z1", null, 5)).thenReturn(new TransactionRecord().setStopTimestamp(TIME));
        start(AuthorizationStatus.BLOCKED);
        verify(ocppServerRepository, never()).updateTransaction(any());
    }

    private AuthorizationStatus start(AuthorizationStatus status) {
        when(ocppTagService.getIdTagInfo(eq("A"), any(AuthTagContext.class), eq("Z1"), any(), any()))
            .thenReturn(new IdTagInfo().withStatus(status));
        when(ocppServerRepository.insertTransaction(any())).thenReturn(5);
        return centralSystem.startTransaction(new StartTransactionRequest()
            .withIdTag("A").withConnectorId(2).withTimestamp(TIME).withMeterStart(1200), "Z1").getIdTagInfo().getStatus();
    }
}
