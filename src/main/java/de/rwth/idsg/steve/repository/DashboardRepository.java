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
package de.rwth.idsg.steve.repository;

import de.rwth.idsg.steve.repository.dto.ChargingSession;
import de.rwth.idsg.steve.repository.dto.SessionQuery;
import de.rwth.idsg.steve.repository.dto.TransactionMeterValue;
import org.joda.time.DateTime;

import java.util.List;

public interface DashboardRepository {

    List<ChargingSession> getActiveSessions();

    /**
     * Sessions that were stopped at or after this time
     */
    List<ChargingSession> getSessionsStoppedSince(DateTime from);

    /**
     * Active and stopped sessions, the most recent first
     */
    List<ChargingSession> getRecentSessions(int limit);

    int countSessions(SessionQuery query);

    List<ChargingSession> getSessions(SessionQuery query, int offset, int limit);

    /**
     * The last meter values of a transaction, the most recent first
     */
    List<TransactionMeterValue> getLatestMeterValues(int transactionPk);

    boolean hasSessions(String idTag);
}
