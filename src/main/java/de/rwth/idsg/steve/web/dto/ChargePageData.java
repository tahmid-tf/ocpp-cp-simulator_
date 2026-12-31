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

import de.rwth.idsg.steve.web.dto.DashboardData.PhaseValue;

import java.math.BigDecimal;
import java.util.List;

/**
 * For the page "Charge". Everyone in the network can read it, so it must not contain card IDs or sessions of cards.
 */
public record ChargePageData(boolean enabled, String currency, List<Connector> connectors) {

    /**
     * @param state   what the visitor can do: Ready, PlugIn, Charging (started with the password), Busy, Offline
     * @param session only if the state is Charging
     */
    public record Connector(String chargeBoxId, int connectorId, State state, Session session) {
    }

    public enum State { Ready, PlugIn, Charging, Busy, Offline }

    /**
     * A null means that the value is not known. It must not be shown as 0.
     *
     * @param status            of the connector, as the station reports it
     * @param readingAgeSeconds null when the station did not send any reading for this session yet
     */
    public record Session(String status, String startedAt, long durationSeconds,
                          BigDecimal energy, BigDecimal powerKw, BigDecimal cost,
                          List<PhaseValue> voltage, List<PhaseValue> current, BigDecimal stateOfCharge,
                          Long readingAgeSeconds, boolean stale) {
    }
}
