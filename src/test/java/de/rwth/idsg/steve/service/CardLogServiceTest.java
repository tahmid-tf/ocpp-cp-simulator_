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

import de.rwth.idsg.steve.repository.dto.ChargingSession;
import de.rwth.idsg.steve.config.SteveProperties;
import de.rwth.idsg.steve.repository.dto.OcppTag.OcppTagOverview;
import de.rwth.idsg.steve.service.dto.AuthTagContext;
import de.rwth.idsg.steve.service.notification.OcppCardAccepted;
import de.rwth.idsg.steve.service.notification.OcppCardAccepted.Action;
import ocpp.cs._2015._10.AuthorizationStatus;
import ocpp.cs._2015._10.AuthorizeRequest;
import ocpp.cs._2015._10.IdTagInfo;
import ocpp.cs._2015._10.StartTransactionRequest;
import org.joda.time.DateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CardLogServiceTest {

    private static final DateTime TIME = DateTime.parse("2026-02-28T19:00:05Z");

    @Mock private OcppTagService ocppTagService;
    @Mock private de.rwth.idsg.steve.repository.DashboardRepository dashboardRepository;
    @Mock private ApplicationEventPublisher publisher;
    @Mock private de.rwth.idsg.steve.repository.OcppServerRepository ocppServerRepository;
    @Mock private CentralSystemService16_ServiceValidator serviceValidator;
    @InjectMocks private CentralSystemService16_Service centralSystem;

    private CardLogService log;

    @BeforeEach
    public void setup() {
        var properties = new SteveProperties();
        properties.getDashboard().setTimeZone("Asia/Dhaka");
        log = new CardLogService(ocppTagService, dashboardRepository, properties);
        OcppTagOverview tag = mock(OcppTagOverview.class);
        when(tag.getIdTag()).thenReturn("A");
        when(tag.getNote()).thenReturn("Card 2");
        when(ocppTagService.getOverview(any())).thenReturn(List.of(tag));
    }

    @Test
    public void newestFirstWithLocalTimeAndNote() {
        log.cardAccepted(new OcppCardAccepted("Z1", null, "A", Action.Checked, TIME));
        log.cardAccepted(new OcppCardAccepted("Z1", 2, "B", Action.ChargingStarted, TIME));

        var entries = log.getLog().entries();
        assertEquals(List.of("B", "A"), entries.stream().map(e -> e.idTag()).toList());
        assertEquals("2026-03-01 01:00:05", entries.getLast().time());
        assertEquals("Card 2", entries.getLast().note());
        assertNull(entries.getFirst().note());
        assertEquals("Active", entries.getLast().cardState());
        assertEquals("Unknown", entries.getFirst().cardState());
    }

    @Test
    public void filledFromTheDatabaseAfterARestart() {
        when(dashboardRepository.getRecentSessions(CardLogService.MAX_ENTRIES)).thenReturn(List.of(
            new ChargingSession(3, "Z1", 2, "A", TIME.plusMinutes(3), "0", null, null, null),
            new ChargingSession(2, "Z1", 1, "BLOCKED", TIME.plusMinutes(2), "0", TIME.plusMinutes(2), "0", "DeAuthorized"),
            new ChargingSession(1, "Z1", 1, "PASSWORD", TIME, "0", TIME.plusMinutes(1), "0", "Remote")));
        log.restore();

        assertEquals(List.of("A ChargingStarted", "PASSWORD ChargingStopped", "PASSWORD ChargingStarted"),
            log.getLog().entries().stream().map(e -> e.idTag() + " " + e.action()).toList());
    }

    @Test
    public void databaseErrorDoesNotPreventTheStart() {
        when(dashboardRepository.getRecentSessions(CardLogService.MAX_ENTRIES)).thenThrow(new IllegalStateException());
        log.restore();
        assertEquals(List.of(), log.getLog().entries());
    }

    @Test
    public void oldEntriesAreDropped() {
        for (int i = 0; i < CardLogService.MAX_ENTRIES + 5; i++) {
            log.cardAccepted(new OcppCardAccepted("Z1", 1, "A", Action.Checked, TIME));
        }
        var entries = log.getLog().entries();
        assertEquals(CardLogService.MAX_ENTRIES, entries.size());
        assertEquals(CardLogService.MAX_ENTRIES + 5, entries.getFirst().id());
    }

    @ParameterizedTest
    @EnumSource(AuthorizationStatus.class)
    public void onlyValidCardsArePublished(AuthorizationStatus status) {
        when(ocppTagService.getIdTagInfo(eq("A"), any(AuthTagContext.class), eq("Z1"), any(), any()))
            .thenReturn(new IdTagInfo().withStatus(status));

        centralSystem.authorize(new AuthorizeRequest().withIdTag("A"), "Z1");
        centralSystem.startTransaction(
            new StartTransactionRequest().withIdTag("A").withConnectorId(1).withTimestamp(TIME).withMeterStart(0), "Z1");

        if (status == AuthorizationStatus.ACCEPTED) {
            verify(publisher).publishEvent(new OcppCardAccepted("Z1", 1, "A", Action.ChargingStarted, TIME));
        } else {
            verify(publisher, never()).publishEvent(any(OcppCardAccepted.class));
        }
    }
}
