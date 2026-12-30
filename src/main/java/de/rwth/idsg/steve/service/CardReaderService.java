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

import com.fazecast.jSerialComm.SerialPort;
import de.rwth.idsg.steve.config.SteveProperties;
import de.rwth.idsg.steve.service.notification.CardRead;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Listens on the debug cable of a station for the cards it reads. Never writes to the port.
 */
@Slf4j
@Service
public class CardReaderService {

    // [12-30 10:51:32][I/RFID] LOCAL_UNLOCK cardId=179261402 lock=0 owner=00000000 bal=10000
    private static final Pattern CARD = Pattern.compile("/RFID].*\\bcardId=(\\d{1,20})\\b");
    private static final int MAX_LINE_LENGTH = 1000;
    private static final int RETRY_MS = 5000;
    /** The station prints several lines for one tap */
    private static final int SAME_TAP_MS = 3000;

    private final ApplicationEventPublisher eventPublisher;
    private final SteveProperties.Dashboard.CardReader config;
    private final StringBuilder line = new StringBuilder();

    private String lastCard;
    private DateTime lastCardTime;

    private volatile boolean running = false;
    private volatile boolean connected = false;
    private Thread thread;

    public CardReaderService(ApplicationEventPublisher eventPublisher, SteveProperties steveProperties) {
        this.eventPublisher = eventPublisher;
        this.config = steveProperties.getDashboard().getCardReader();
    }

    @Nullable
    public String getPort() {
        return config.getPort() == null || config.getPort().isBlank() ? null : config.getPort();
    }

    public boolean isConnected() {
        return connected;
    }

    @PostConstruct
    public void start() {
        if (getPort() != null) {
            running = true;
            thread = Thread.ofPlatform().daemon().name("card-reader").start(this::run);
        }
    }

    @PreDestroy
    public void stop() throws InterruptedException {
        running = false;
        if (thread != null) {
            thread.interrupt();
            thread.join(3000);
        }
    }

    private void run() {
        boolean failureLogged = false;
        while (running) {
            try {
                if (listen()) {
                    failureLogged = false;
                } else if (!failureLogged) {
                    log.warn("Cannot open {} for the live card log. It may be used by another program. Will keep trying.", getPort());
                    failureLogged = true;
                }
            } catch (Exception | LinkageError e) {
                if (!failureLogged) {
                    log.error("Error while reading {}. Will keep trying.", getPort(), e);
                    failureLogged = true;
                }
            }
            connected = false;
            try {
                Thread.sleep(RETRY_MS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    /**
     * @return false if the port could not be opened, true after it was closed again
     */
    private boolean listen() {
        SerialPort port = SerialPort.getCommPort(getPort());
        port.setComPortParameters(config.getBaudRate(), 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
        port.setFlowControl(SerialPort.FLOW_CONTROL_DISABLED);
        port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 1000, 0);
        // some boards are wired to restart on these signals
        port.clearDTR();
        port.clearRTS();
        if (!port.openPort()) {
            return false;
        }
        try {
            connected = true;
            line.setLength(0);
            log.info("Listening on {} for the live card log", getPort());
            byte[] buffer = new byte[1024];
            while (running) {
                int count = port.readBytes(buffer, buffer.length); // 0 after a timeout
                if (count < 0) {
                    log.warn("Lost the connection to {}", getPort());
                    break;
                }
                receive(new String(buffer, 0, count, StandardCharsets.ISO_8859_1), DateTime.now());
            }
            return true;
        } finally {
            port.closePort();
        }
    }

    /**
     * @param text any part of the output, it does not have to end with a line
     */
    void receive(String text, DateTime now) {
        for (char c : text.toCharArray()) {
            if (c == '\n' || c == '\r') {
                processLine(now);
                line.setLength(0);
            } else if (line.length() < MAX_LINE_LENGTH) {
                line.append(c);
            }
        }
    }

    private void processLine(DateTime now) {
        Matcher matcher = CARD.matcher(line);
        if (!matcher.find()) {
            return;
        }
        String card = matcher.group(1);
        boolean sameTap = card.equals(lastCard) && now.isBefore(lastCardTime.plusMillis(SAME_TAP_MS));
        lastCard = card;
        lastCardTime = now;
        if (!sameTap) {
            eventPublisher.publishEvent(new CardRead(config.getChargeBoxId(), card, now));
        }
    }
}
