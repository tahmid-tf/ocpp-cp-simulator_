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
 * Answer to the page "Charge".
 *
 * @param finished  whether the station answered, or nothing was sent
 * @param response  the answer of the station
 * @param error     why nothing was sent
 * @param stopToken after a start: lets this browser stop the session without the password
 */
public record ChargeReply(boolean finished, String response, String error, String stopToken) {

    /** Instead of an answer of the station: the stop token is not valid (any more) */
    public static final String PASSWORD_REQUIRED = "PasswordRequired";

    public static ChargeReply of(EvCommandReply reply, String stopToken) {
        return new ChargeReply(reply.finished(), reply.response(), reply.error(), stopToken);
    }

    public static ChargeReply error(String message) {
        return new ChargeReply(true, null, message, null);
    }
}
