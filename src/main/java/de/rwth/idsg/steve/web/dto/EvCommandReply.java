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

/**
 * Answer to the JavaScript of the page "EV Configuration".
 *
 * @param taskId   set when the command was sent to the station
 * @param finished whether the station answered, or sending failed
 * @param response the answer of the station
 * @param error    why there is no answer
 */
public record EvCommandReply(Integer taskId, boolean finished, String response, String error) {

    public static EvCommandReply sent(int taskId) {
        return new EvCommandReply(taskId, false, null, null);
    }

    public static EvCommandReply error(String message) {
        return new EvCommandReply(null, true, null, message);
    }
}
