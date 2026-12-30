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
package de.rwth.idsg.steve.service.notification;

import org.joda.time.DateTime;

/**
 * A station sent a card (idTag), and it is valid.
 *
 * @param connectorId null when the station did not say which one
 */
public record OcppCardAccepted(String chargeBoxId, Integer connectorId, String idTag, Action action, DateTime timestamp) {

    public enum Action {
        /** The station asked whether the card is valid */
        Checked,
        /** Stations with a local list may start without asking first. This can also be a remote start. */
        ChargingStarted,
        ChargingStopped
    }
}
