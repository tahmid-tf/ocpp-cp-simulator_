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

import de.rwth.idsg.steve.service.EvSetting;

import java.math.BigDecimal;
import java.util.List;

/**
 * The selected station on the page "EV Configuration"
 */
public record EvStation(String chargeBoxId, Integer chargeBoxPk, boolean online, List<Connector> connectors,
                        List<Setting> settings, Network network) {

    /**
     * @param currentLimit in ampere, null when there is no limit
     */
    public record Connector(int id, String status, BigDecimal currentLimit) {
    }

    /**
     * @param value null when the station did not report this setting
     */
    public record Setting(EvSetting setting, String value) {
    }

    public record Network(String stationAddress, String serverUrl, String ocppVersion, String connectedSince,
                          String lastMessage) {
    }
}
