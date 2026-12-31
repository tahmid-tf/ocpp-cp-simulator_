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
import de.rwth.idsg.steve.web.dto.ChargePageData;
import de.rwth.idsg.steve.web.dto.ChargePageData.State;
import de.rwth.idsg.steve.web.dto.ChargeReply;
import de.rwth.idsg.steve.web.dto.DashboardData;
import de.rwth.idsg.steve.web.dto.EvCommandReply;
import de.rwth.idsg.steve.web.dto.OcppTagForm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Behind the page "Charge", where a password starts and stops charging without a card and without signing in to SteVe.
 *
 * The browser that started a session gets a token, with which it can stop this session without the password.
 *
 * The sessions belong to a card that exists only in SteVe. Blocking it also blocks charging with the password. The password
 * cannot stop sessions of other cards.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChargePasswordService {

    public static final String ID_TAG = "PASSWORD";
    static final int NO_SESSION_LIMIT = -1;

    public static final int MIN_LENGTH = 4;
    private static final int MAX_BYTES = 72; // of BCrypt

    static final int MAX_FAILURES_PER_ADDRESS = 5;
    /** Against someone who uses many addresses */
    static final int MAX_FAILURES = 30;
    static final Duration FAILURE_WINDOW = Duration.ofMinutes(5);
    private static final String ALL = "all";

    private static final String ACCEPTED = "Accepted";
    private static final Set<String> PLUGGED_IN = Set.of("Preparing", "Finishing");

    private static final Duration REPLY_TIMEOUT = Duration.ofSeconds(15);
    private static final long REPLY_POLL_MS = 200;

    private final ChargePasswordRepository chargePasswordRepository;
    private final PasswordEncoder passwordEncoder;
    private final EvConfigService evConfigService;
    private final DashboardService dashboardService;
    private final OcppTagService ocppTagService;
    private final TariffService tariffService;
    private final Clock clock;

    private final Map<String, Failures> failures = new HashMap<>();

    /** Of the last start on each connector. In memory only: after a restart of SteVe, a stop needs the password. */
    private final Map<ConnectorKey, String> stopTokens = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    // -------------------------------------------------------------------------
    // Settings
    // -------------------------------------------------------------------------

    public boolean isEnabled() {
        return chargePasswordRepository.getHash() != null;
    }

    public void setPassword(@Nullable String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new SteveException.BadRequest("The password must have at least " + MIN_LENGTH + " characters");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new SteveException.BadRequest("The password is too long");
        }
        addCardIfMissing();
        chargePasswordRepository.setHash(passwordEncoder.encode(password));
    }

    public void turnOff() {
        chargePasswordRepository.delete();
    }

    private void addCardIfMissing() {
        if (ocppTagService.getIdTags(List.of(ID_TAG)).isEmpty()) {
            var form = new OcppTagForm();
            form.setIdTag(ID_TAG);
            form.setNote("Charging with password");
            form.setMaxActiveTransactionCount(NO_SESSION_LIMIT); // several connectors at the same time
            ocppTagService.addOcppTag(form);
        }
    }

    // -------------------------------------------------------------------------
    // Page
    // -------------------------------------------------------------------------

    public ChargePageData getData() {
        if (!isEnabled()) {
            return new ChargePageData(false, null, List.of());
        }
        return new ChargePageData(true, tariffService.getCurrency(),
            dashboardService.getConnectors().stream().map(ChargePasswordService::toConnector).toList());
    }

    private static ChargePageData.Connector toConnector(DashboardData.Connector c) {
        State state = stateOf(c);
        var session = state == State.Charging ? toSession(c.status(), c.live()) : null;
        return new ChargePageData.Connector(c.chargeBoxId(), c.connectorId(), state, session);
    }

    private static ChargePageData.Session toSession(String status, DashboardData.Live live) {
        return new ChargePageData.Session(status, live.startedAt(), live.durationSeconds(),
            live.energy(), live.powerKw(), live.cost(), live.voltage(), live.current(), live.stateOfCharge(),
            live.readingAgeSeconds(), live.stale());
    }

    private static State stateOf(DashboardData.Connector c) {
        if (!c.online()) {
            return State.Offline;
        } else if (c.live() != null) {
            return ID_TAG.equals(c.live().idTag()) ? State.Charging : State.Busy;
        } else if (PLUGGED_IN.contains(c.status())) {
            return State.Ready;
        }
        return "Available".equals(c.status()) ? State.PlugIn : State.Busy;
    }

    public ChargeReply start(String address, String password, String chargeBoxId, Integer connectorId) {
        checkPassword(address, password);

        switch (stateOf(find(chargeBoxId, connectorId))) {
            case Ready -> { }
            case PlugIn -> throw new SteveException.BadRequest("Plug the cable into the car first");
            case Offline -> throw new SteveException.BadRequest("The charger is offline");
            default -> throw new SteveException.BadRequest("This connector is in use or not available");
        }

        addCardIfMissing();
        if (!evConfigService.getUsableCards().contains(ID_TAG)) {
            throw new SteveException.BadRequest("Charging with a password is blocked");
        }
        log.info("Start with password on connector {} of '{}' from {}", connectorId, chargeBoxId, address);
        EvCommandReply reply = waitForReply(evConfigService.start(chargeBoxId, connectorId, ID_TAG));
        if (reply.finished() && !ACCEPTED.equals(reply.response())) {
            return ChargeReply.of(reply, null);
        }
        // also without an answer, because the station might still start
        String token = newToken();
        stopTokens.put(new ConnectorKey(chargeBoxId, connectorId), token);
        return ChargeReply.of(reply, token);
    }

    /**
     * @param stopToken used if there is no password
     */
    public ChargeReply stop(String address, @Nullable String password, @Nullable String stopToken,
                            String chargeBoxId, Integer connectorId) {
        if (password != null) {
            checkPassword(address, password);
        } else if (!isEnabled() || !isStopToken(stopToken, chargeBoxId, connectorId)) {
            return new ChargeReply(true, ChargeReply.PASSWORD_REQUIRED, null, null);
        }

        var connector = find(chargeBoxId, connectorId);
        if (stateOf(connector) != State.Charging) {
            throw new SteveException.BadRequest("There is no session on this connector that was started with the password");
        }
        log.info("Stop from the page \"Charge\" on connector {} of '{}' from {}", connectorId, chargeBoxId, address);
        return ChargeReply.of(waitForReply(evConfigService.stop(chargeBoxId, connector.live().transactionId())), null);
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean isStopToken(@Nullable String token, @Nullable String chargeBoxId, @Nullable Integer connectorId) {
        String expected = stopTokens.get(new ConnectorKey(chargeBoxId, connectorId));
        return expected != null && token != null
            && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }

    private DashboardData.Connector find(@Nullable String chargeBoxId, @Nullable Integer connectorId) {
        return dashboardService.getConnectors().stream()
            .filter(c -> c.chargeBoxId().equals(chargeBoxId) && Integer.valueOf(c.connectorId()).equals(connectorId))
            .findFirst()
            .orElseThrow(() -> new SteveException.BadRequest("Unknown connector"));
    }

    /**
     * Waits here, so that the page does not need access to the commands of others.
     */
    private EvCommandReply waitForReply(int taskId) {
        Instant end = Instant.now().plus(REPLY_TIMEOUT);
        EvCommandReply reply = evConfigService.getReply(taskId);
        while (!reply.finished() && Instant.now().isBefore(end)) {
            try {
                Thread.sleep(REPLY_POLL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            reply = evConfigService.getReply(taskId);
        }
        return reply;
    }

    // -------------------------------------------------------------------------
    // Password
    // -------------------------------------------------------------------------

    /**
     * One at a time, so that parallel requests cannot try more passwords than allowed.
     */
    private synchronized void checkPassword(String address, @Nullable String password) {
        String hash = chargePasswordRepository.getHash();
        if (hash == null) {
            throw new SteveException.BadRequest("Charging with a password is turned off");
        }

        Instant now = clock.instant();
        failures.values().removeIf(f -> !f.end().isAfter(now));
        if (countOf(address) >= MAX_FAILURES_PER_ADDRESS || countOf(ALL) >= MAX_FAILURES) {
            throw new SteveException.BadRequest("Too many wrong passwords. Try again in " + FAILURE_WINDOW.toMinutes() + " minutes.");
        }

        if (password == null || password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES || !passwordEncoder.matches(password, hash)) {
            addFailure(address, now);
            addFailure(ALL, now);
            log.warn("Wrong password for charging from {}", address);
            throw new SteveException.BadRequest("Wrong password");
        }
        failures.remove(address);
    }

    private int countOf(String key) {
        var f = failures.get(key);
        return f == null ? 0 : f.count();
    }

    private void addFailure(String key, Instant now) {
        failures.put(key, new Failures(countOf(key) + 1, now.plus(FAILURE_WINDOW)));
    }

    private record Failures(int count, Instant end) {
    }

    private record ConnectorKey(String chargeBoxId, Integer connectorId) {
    }
}
