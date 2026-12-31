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
import de.rwth.idsg.steve.repository.ChargePasswordRepository;
import de.rwth.idsg.steve.web.dto.ChargePageData.State;
import de.rwth.idsg.steve.web.dto.DashboardData;
import de.rwth.idsg.steve.web.dto.EvCommandReply;
import de.rwth.idsg.steve.web.dto.OcppTagForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ChargePasswordServiceTest {

    private static final String PHONE = "192.0.2.1";
    private static final Instant NOW = Instant.parse("2026-12-31T10:00:00Z");

    @Mock private ChargePasswordRepository repository;
    @Mock private EvConfigService evConfigService;
    @Mock private DashboardService dashboardService;
    @Mock private OcppTagService ocppTagService;
    @Mock private TariffService tariffService;
    @Mock private Clock clock;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private ChargePasswordService service;

    @BeforeEach
    public void setup() {
        service = new ChargePasswordService(repository, encoder, evConfigService, dashboardService, ocppTagService, tariffService, clock);
        when(clock.instant()).thenReturn(NOW);
        when(repository.getHash()).thenReturn(encoder.encode("1234"));
        when(ocppTagService.getIdTags(List.of("PASSWORD"))).thenReturn(List.of("PASSWORD"));
        when(evConfigService.getUsableCards()).thenReturn(List.of("PASSWORD"));
        when(evConfigService.start(any(), any(), any())).thenReturn(7);
        when(evConfigService.stop(any(), any())).thenReturn(8);
        when(evConfigService.getReply(anyInt())).thenReturn(new EvCommandReply(7, true, "Accepted", null));
        connectors(connector(1, true, "Preparing", null), connector(2, true, "Charging", "CARD"));
    }

    @Test
    public void startsWithTheRightPassword() {
        assertEquals("Accepted", service.start(PHONE, "1234", "Z1", 1).response());
        verify(evConfigService).start("Z1", 1, "PASSWORD");
    }

    @Test
    public void wrongPasswordSendsNothing() {
        for (String password : new String[]{"1235", "", null, "1234 ", "x".repeat(100)}) {
            assertMessage("Wrong password", () -> service.start(PHONE, password, "Z1", 1));
        }
        verify(evConfigService, never()).start(any(), any(), any());
    }

    @Test
    public void tooManyWrongPasswordsLockOnlyThisAddressForAWhile() {
        for (int i = 0; i < ChargePasswordService.MAX_FAILURES_PER_ADDRESS; i++) {
            assertMessage("Wrong password", () -> service.stop(PHONE, "0000", null, "Z1", 1));
        }
        assertMessage("Too many", () -> service.start(PHONE, "1234", "Z1", 1));
        service.start("192.0.2.2", "1234", "Z1", 1);

        when(clock.instant()).thenReturn(NOW.plus(ChargePasswordService.FAILURE_WINDOW));
        service.start(PHONE, "1234", "Z1", 1);
    }

    @Test
    public void manyAddressesAreLockedTogether() {
        for (int i = 0; i < ChargePasswordService.MAX_FAILURES; i++) {
            String address = "198.51.100." + i;
            assertMessage("Wrong password", () -> service.start(address, "0000", "Z1", 1));
        }
        assertMessage("Too many", () -> service.start(PHONE, "1234", "Z1", 1));
    }

    @Test
    public void startNeedsAFreeConnectorWithACable() {
        connectors(connector(1, true, "Available", null), connector(2, true, "Faulted", null), connector(3, false, "Preparing", null));
        assertMessage("Plug the cable", () -> service.start(PHONE, "1234", "Z1", 1));
        assertMessage("in use or not available", () -> service.start(PHONE, "1234", "Z1", 2));
        assertMessage("offline", () -> service.start(PHONE, "1234", "Z1", 3));
        assertMessage("Unknown", () -> service.start(PHONE, "1234", "Z1", 4));
        assertMessage("Unknown", () -> service.start(PHONE, "1234", null, null));
        verify(evConfigService, never()).start(any(), any(), any());
    }

    @Test
    public void blockedCardBlocksThePassword() {
        when(evConfigService.getUsableCards()).thenReturn(List.of("CARD"));
        assertMessage("blocked", () -> service.start(PHONE, "1234", "Z1", 1));
    }

    @Test
    public void stopsOnlySessionsOfThePassword() {
        assertMessage("no session", () -> service.stop(PHONE, "1234", null, "Z1", 1));
        assertMessage("no session", () -> service.stop(PHONE, "1234", null, "Z1", 2));
        verify(evConfigService, never()).stop(any(), any());

        connectors(connector(2, true, "Charging", "PASSWORD"));
        service.stop(PHONE, "1234", null, "Z1", 2);
        verify(evConfigService).stop("Z1", 42);
    }

    @Test
    public void browserThatStartedCanStopWithoutPassword() {
        String token = service.start(PHONE, "1234", "Z1", 1).stopToken();
        connectors(connector(1, true, "Charging", "PASSWORD"), connector(2, true, "Charging", "PASSWORD"));

        for (String wrong : new String[]{null, "", token + "x"}) {
            assertEquals("PasswordRequired", service.stop(PHONE, null, wrong, "Z1", 1).response());
        }
        assertEquals("PasswordRequired", service.stop(PHONE, null, token, "Z1", 2).response());
        assertEquals("PasswordRequired", service.stop(PHONE, null, token, null, null).response());
        verify(evConfigService, never()).stop(any(), any());

        assertEquals("Accepted", service.stop(PHONE, null, token, "Z1", 1).response());
        verify(evConfigService).stop("Z1", 42);
    }

    @Test
    public void tokenEndsWithTheNextStartAndDoesNotStopCards() {
        String old = service.start(PHONE, "1234", "Z1", 1).stopToken();
        service.start("192.0.2.2", "1234", "Z1", 1);
        assertEquals("PasswordRequired", service.stop(PHONE, null, old, "Z1", 1).response());

        String token = service.start(PHONE, "1234", "Z1", 1).stopToken();
        connectors(connector(1, true, "Charging", "CARD"));
        assertMessage("no session", () -> service.stop(PHONE, null, token, "Z1", 1));
        verify(evConfigService, never()).stop(any(), any());
    }

    @Test
    public void refusedStartGivesNoToken() {
        when(evConfigService.getReply(anyInt())).thenReturn(new EvCommandReply(7, true, "Rejected", null));
        assertNull(service.start(PHONE, "1234", "Z1", 1).stopToken());
    }

    @Test
    public void pageDoesNotShowCardsOfOthers() {
        var data = service.getData();
        assertEquals(List.of(State.Ready, State.Busy), data.connectors().stream().map(c -> c.state()).toList());
        assertNull(data.connectors().get(1).session());
        assertFalse(data.toString().contains("CARD"));

        connectors(connector(2, true, "Charging", "PASSWORD"));
        var session = service.getData().connectors().getFirst().session();
        assertEquals(new BigDecimal("1.5"), session.energy());
        assertEquals("Charging", session.status());
        assertEquals(60, session.durationSeconds());
        assertNull(session.powerKw()); // unknown, not 0
    }

    @Test
    public void withoutPasswordEverythingIsOff() {
        when(repository.getHash()).thenReturn(null);
        assertFalse(service.getData().enabled());
        assertTrue(service.getData().connectors().isEmpty());
        assertMessage("turned off", () -> service.start(PHONE, "1234", "Z1", 1));
        assertMessage("turned off", () -> service.stop(PHONE, "1234", null, "Z1", 1));
    }

    @Test
    public void passwordIsStoredAsHashAndGetsACard() {
        when(ocppTagService.getIdTags(List.of("PASSWORD"))).thenReturn(List.of());
        for (String password : new String[]{null, "", "123", "x".repeat(73)}) {
            assertThrows(SteveException.BadRequest.class, () -> service.setPassword(password));
        }
        service.setPassword("1234");

        var hash = ArgumentCaptor.forClass(String.class);
        verify(repository).setHash(hash.capture());
        assertTrue(encoder.matches("1234", hash.getValue()));

        var card = ArgumentCaptor.forClass(OcppTagForm.class);
        verify(ocppTagService).addOcppTag(card.capture());
        assertEquals("PASSWORD", card.getValue().getIdTag());
        assertEquals(-1, card.getValue().getMaxActiveTransactionCount());
    }

    private void connectors(DashboardData.Connector... connectors) {
        when(dashboardService.getConnectors()).thenReturn(List.of(connectors));
    }

    private static DashboardData.Connector connector(int id, boolean online, String status, String idTag) {
        var live = idTag == null ? null : new DashboardData.Live(42, idTag, "", 60, new BigDecimal("1.5"), null,
            List.of(), List.of(), null, null, null, null, false);
        return new DashboardData.Connector("Z1", id, online, status, "NoError", null, live);
    }

    private static void assertMessage(String part, Runnable action) {
        var e = assertThrows(SteveException.BadRequest.class, action::run);
        assertTrue(e.getMessage().contains(part), e.getMessage());
    }
}
