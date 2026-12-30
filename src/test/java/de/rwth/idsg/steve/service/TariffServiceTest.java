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

import de.rwth.idsg.steve.SteveException;
import de.rwth.idsg.steve.config.SteveProperties;
import de.rwth.idsg.steve.repository.TariffRepository;
import de.rwth.idsg.steve.repository.dto.Tariff;
import org.joda.time.DateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TariffServiceTest {

    private static final DateTime NOW = DateTime.parse("2026-02-28T19:00:00Z");

    @Mock private TariffRepository repository;

    private TariffService service;

    @BeforeEach
    public void setup() {
        var properties = new SteveProperties();
        properties.getDashboard().setCurrency("BDT");
        service = new TariffService(repository, properties);
    }

    @Test
    public void startsNowWithoutFeeByDefault() {
        service.add(new BigDecimal("18.5"), null, null, NOW);
        verify(repository).add(new Tariff(null, "BDT", new BigDecimal("18.5"), BigDecimal.ZERO, NOW));
    }

    @Test
    public void invalidPrices() {
        for (String price : new String[]{"-1", "10000", "1.00001"}) {
            assertThrows(SteveException.BadRequest.class, () -> service.add(new BigDecimal(price), null, null, NOW));
            assertThrows(SteveException.BadRequest.class, () -> service.add(BigDecimal.ONE, new BigDecimal(price), null, NOW));
        }
        assertThrows(SteveException.BadRequest.class, () -> service.add(null, null, null, NOW));
        verify(repository, never()).add(any());
    }

    @Test
    public void cannotStartInThePastOrTwice() {
        assertThrows(SteveException.BadRequest.class, () -> service.add(BigDecimal.ONE, null, NOW.minusSeconds(1), NOW));

        when(repository.getTariffs("BDT")).thenReturn(List.of(tariff(1, NOW.plusDays(1))));
        assertThrows(SteveException.BadRequest.class, () -> service.add(BigDecimal.ONE, null, NOW.plusDays(1), NOW));
        verify(repository, never()).add(any());
    }

    @Test
    public void startedPriceCannotBeDeleted() {
        when(repository.deleteIfStartsAfter(anyInt(), any())).thenReturn(false);
        assertThrows(SteveException.BadRequest.class, () -> service.deleteUpcoming(1));
    }

    @Test
    public void findAt() {
        var tariffs = List.of(tariff(1, NOW), tariff(2, NOW.plusDays(1)));
        assertNull(TariffService.findAt(tariffs, NOW.minusMillis(1)));
        assertEquals(1, TariffService.findAt(tariffs, NOW).id());
        assertEquals(1, TariffService.findAt(tariffs, NOW.plusDays(1).minusMillis(1)).id());
        assertEquals(2, TariffService.findAt(tariffs, NOW.plusDays(1)).id());
    }

    private static Tariff tariff(int id, DateTime from) {
        return new Tariff(id, "BDT", BigDecimal.ONE, BigDecimal.ZERO, from);
    }
}
