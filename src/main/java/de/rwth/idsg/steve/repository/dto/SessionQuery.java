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
package de.rwth.idsg.steve.repository.dto;

import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;

/**
 * Which sessions to show, and in which order. Without a value, a filter is not used.
 *
 * @param search      part of a card ID, charge box ID or stop reason, or a transaction ID
 * @param connectorId 0 for sessions of which the connector is not known
 * @param from        sessions that started at or after this time
 * @param to          sessions that started before this time
 */
public record SessionQuery(@Nullable String search, @Nullable String chargeBoxId, @Nullable Integer connectorId,
                           @Nullable String idTag, State state, @Nullable DateTime from, @Nullable DateTime to,
                           Sort sort, boolean descending) {

    /** Refused: the card was not accepted, and nothing was charged */
    public enum State { All, Active, Finished, Refused }

    public enum Sort { Id, Connector, Card, Started, Stopped, Duration, Energy, StopReason }
}
