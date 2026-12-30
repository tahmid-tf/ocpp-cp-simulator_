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
package de.rwth.idsg.steve.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Everything on the page "Dashboard". Energy is in kWh and times are formatted in the time zone of the dashboard.
 * A null means that the value is not known. It must not be shown as 0.
 */
public record DashboardData(String currency, String timeZone, String generatedAt, boolean priceSet,
                            Summary summary, List<Connector> connectors,
                            List<EnergyBucket> daily, List<EnergyBucket> monthly,
                            List<Session> recentSessions) {

    /**
     * @param revenueMonth       null when no session of this month has a price
     * @param unpricedMonth      finished sessions of this month that are missing in revenueMonth
     */
    public record Summary(int chargersOnline, int chargersTotal, int activeSessions,
                          BigDecimal energyToday, BigDecimal energyMonth, int sessionsMonth,
                          BigDecimal revenueMonth, int unpricedMonth) {
    }

    public record Connector(String chargeBoxId, int connectorId, boolean online, String status, String errorCode,
                            String statusSince, Live live) {
    }

    /**
     * @param readingAgeSeconds null when the station did not send any reading for this session yet
     */
    public record Live(int transactionId, String idTag, String startedAt, long durationSeconds,
                       BigDecimal energy, BigDecimal powerKw, List<PhaseValue> voltage, List<PhaseValue> current,
                       BigDecimal currentOffered, BigDecimal stateOfCharge, BigDecimal cost,
                       Long readingAgeSeconds, boolean stale) {
    }

    public record PhaseValue(String phase, BigDecimal value) {
    }

    public record EnergyBucket(String label, BigDecimal energy, int sessions) {
    }

    public record Session(int transactionId, String chargeBoxId, int connectorId, String idTag,
                          String startedAt, String stoppedAt, Long durationSeconds,
                          BigDecimal energy, BigDecimal cost, String stopReason) {
    }
}
