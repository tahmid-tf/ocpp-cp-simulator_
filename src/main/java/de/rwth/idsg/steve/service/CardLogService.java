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
import de.rwth.idsg.steve.repository.dto.OcppTag;
import de.rwth.idsg.steve.service.notification.OcppCardAccepted;
import de.rwth.idsg.steve.web.dto.CardLog;
import de.rwth.idsg.steve.web.dto.CardLogEntry;
import de.rwth.idsg.steve.web.dto.OcppTagQueryForm.OcppTagQueryFormForApi;
import de.rwth.idsg.steve.service.notification.OcppCardAccepted.Action;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The last valid cards that stations have sent over OCPP, for the live log of the dashboard. Kept in memory only.
 * After a restart, it is filled again from the charging sessions in the database. Cards that were only checked are lost.
 */
@Slf4j
@Service
public class CardLogService {

    static final int MAX_ENTRIES = 20;

    private final OcppTagService ocppTagService;
    private final DashboardRepository dashboardRepository;
    private final DateTimeFormatter format;

    private final Deque<Entry> entries = new ArrayDeque<>();
    private long lastId = 0;

    public CardLogService(OcppTagService ocppTagService, DashboardRepository dashboardRepository, SteveProperties steveProperties) {
        this.ocppTagService = ocppTagService;
        this.dashboardRepository = dashboardRepository;
        this.format = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(DateTimeZone.forID(steveProperties.getDashboard().getTimeZone()));
    }

    /** Before the first station can connect */
    @PostConstruct
    void restore() {
        try {
            List<OcppCardAccepted> events = new ArrayList<>();
            for (ChargingSession s : dashboardRepository.getRecentSessions(MAX_ENTRIES)) {
                if (DashboardService.isRefused(s)) {
                    continue; // the card was not valid
                }
                events.add(new OcppCardAccepted(s.chargeBoxId(), s.connectorId(), s.idTag(), Action.ChargingStarted, s.startTimestamp()));
                if (s.stopTimestamp() != null) {
                    events.add(new OcppCardAccepted(s.chargeBoxId(), s.connectorId(), s.idTag(), Action.ChargingStopped, s.stopTimestamp()));
                }
            }
            events.sort(Comparator.comparing(OcppCardAccepted::timestamp).thenComparing(OcppCardAccepted::action));
            events.forEach(this::cardAccepted);
        } catch (Exception e) {
            log.warn("The live card log could not be filled from the database", e); // must not prevent the start of SteVe
        }
    }

    @EventListener
    public void cardAccepted(OcppCardAccepted event) {
        synchronized (entries) {
            entries.addFirst(new Entry(++lastId, event.timestamp(), event.idTag(), event.chargeBoxId(),
                event.connectorId(), event.action().name()));
            if (entries.size() > MAX_ENTRIES) {
                entries.removeLast();
            }
        }
    }

    public CardLog getLog() {
        return new CardLog(getEntries());
    }

    private List<CardLogEntry> getEntries() {
        List<Entry> copy;
        synchronized (entries) {
            copy = List.copyOf(entries);
        }
        if (copy.isEmpty()) {
            return List.of();
        }

        Map<String, OcppTag.OcppTagOverview> tags = new HashMap<>();
        for (OcppTag.OcppTagOverview tag : ocppTagService.getOverview(new OcppTagQueryFormForApi())) {
            tags.put(tag.getIdTag(), tag);
        }
        return copy.stream()
            .map(e -> {
                var tag = tags.get(e.idTag());
                return new CardLogEntry(e.id(), format.print(e.time()), e.idTag(), tag == null ? null : tag.getNote(),
                    stateOf(tag), e.chargeBoxId(), e.connectorId(), e.action());
            })
            .toList();
    }

    private static String stateOf(@Nullable OcppTag.OcppTagOverview tag) {
        if (tag == null) {
            return "Unknown";
        } else if (tag.isBlocked()) {
            return "Blocked";
        } else if (tag.getExpiryDate() != null && tag.getExpiryDate().isBeforeNow()) {
            return "Expired";
        }
        return "Active";
    }

    private record Entry(long id, DateTime time, String idTag, String chargeBoxId, @Nullable Integer connectorId,
                         String action) {
    }
}
