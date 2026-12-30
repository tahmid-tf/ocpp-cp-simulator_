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
package de.rwth.idsg.steve.ocpp.ws;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WebSocketLoggerTest {

    @Test
    public void dataTransferContentIsHidden() {
        assertEquals(
            "[2,\"id\",\"DataTransfer\",{\"vendorId\":\"1\",\"data\":\"***\"}]",
            WebSocketLogger.mask("[2,\"id\",\"DataTransfer\",{\"vendorId\":\"1\",\"data\":"
                + "\"[{\\\"dataId\\\":407,\\\"dataValue\\\":\\\"se\\\\\\\"cret\\\\\\\\\\\"}]\"}]"));
        assertEquals(
            "[2,\"id\",\"DataTransfer\",{\"data\" : \"***\",\"vendorId\":\"1\"}]",
            WebSocketLogger.mask("[2,\"id\",\"DataTransfer\",{\"data\" : \"secret\",\"vendorId\":\"1\"}]"));
    }

    @Test
    public void responseContentIsHidden() {
        assertEquals(
            "[3,\"id\",{\"status\":\"Accepted\",\"data\":\"***\"}]",
            WebSocketLogger.mask("[3,\"id\",{\"status\":\"Accepted\",\"data\":\"secret\"}]"));
    }

    @Test
    public void longContentIsHidden() {
        assertEquals("{\"data\":\"***\"}", WebSocketLogger.mask("{\"data\":\"" + "a\\\"".repeat(100_000) + "\"}"));
    }

    @Test
    public void otherMessagesStayTheSame() {
        String msg = "[2,\"id\",\"StatusNotification\",{\"connectorId\":1,\"errorCode\":\"NoError\",\"info\":\"data\"}]";
        assertEquals(msg, WebSocketLogger.mask(msg));
    }
}
