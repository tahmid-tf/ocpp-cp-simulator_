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
import de.rwth.idsg.steve.service.notification.CardRead;
import org.joda.time.DateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CardReaderServiceTest {

    private static final DateTime TIME = DateTime.parse("2026-12-30T10:51:32Z");

    // the real output of the station for one tap
    private static final String TAP = """
        [12-30 10:51:30][I/RFID] gun=0 scene=LOCAL_UNLOCK NO_CARD (1 polls/idle)\r
        [12-30 10:51:32][I/RFID_DRV] DetectCard OK uidLen=4 sak=0x08\r
        [12-30 10:51:32][I/RFID] LOCAL_UNLOCK cardId=179261402 lock=0 owner=00000000 bal=10000\r
        [12-30 10:51:32][I/RFID] LOCAL_UNLOCK already unlocked\r
        [12-30 10:51:32][I/RFID] gun=0 scene=LOCAL_UNLOCK OK cardId=179261402 bal=10000 lock=0 type=0x4331\r
        """;

    private final List<Object> events = new ArrayList<>();
    private CardReaderService service;

    @BeforeEach
    public void setup() {
        var properties = new SteveProperties();
        properties.getDashboard().getCardReader().setChargeBoxId("Z1");
        service = new CardReaderService(events::add, properties);
    }

    @Test
    public void oneTapIsOneEvent() {
        service.receive(TAP, TIME);
        assertEquals(List.of(new CardRead("Z1", "179261402", TIME)), events);
    }

    @Test
    public void outputCanArriveInAnyParts() {
        for (char c : TAP.toCharArray()) {
            service.receive(String.valueOf(c), TIME);
        }
        assertEquals(1, events.size());
    }

    @Test
    public void laterTapAndOtherCardAreNewEvents() {
        service.receive(TAP, TIME);
        service.receive(TAP.replace("179261402", "175789578"), TIME.plusSeconds(1));
        service.receive(TAP, TIME.plusSeconds(2));
        service.receive(TAP, TIME.plusSeconds(8));
        assertEquals(4, events.size());
    }

    @Test
    public void otherOutputIsIgnored() {
        service.receive("[12-30 10:34:03][I/OCPP] cardId=123\r\ngarbage \u0000\u00ff cardId=\n" + "x".repeat(5000) + "\n", TIME);
        service.receive("[12-30 10:51:32][I/RFID] LOCAL_UNLOCK cardId=1792", TIME); // not complete yet
        assertEquals(List.of(), events);
    }
}
