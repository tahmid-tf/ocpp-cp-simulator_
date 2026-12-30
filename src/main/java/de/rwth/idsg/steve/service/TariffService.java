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
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TariffService {

    private static final BigDecimal MAX_PRICE = BigDecimal.valueOf(9999);
    private static final int MAX_FRACTION_DIGITS = 4;

    private final TariffRepository tariffRepository;
    private final SteveProperties steveProperties;

    public String getCurrency() {
        return steveProperties.getDashboard().getCurrency();
    }

    /**
     * The oldest first
     */
    public List<Tariff> getTariffs() {
        return tariffRepository.getTariffs(getCurrency());
    }

    /**
     * @param validFrom null means from now on. Prices cannot start in the past, since this would change the cost of
     *                  sessions that are already finished.
     */
    public void add(BigDecimal pricePerKwh, @Nullable BigDecimal serviceFeePerKwh, @Nullable DateTime validFrom) {
        add(pricePerKwh, serviceFeePerKwh, validFrom, DateTime.now());
    }

    void add(BigDecimal pricePerKwh, @Nullable BigDecimal serviceFeePerKwh, @Nullable DateTime validFrom, DateTime now) {
        BigDecimal fee = Objects.requireNonNullElse(serviceFeePerKwh, BigDecimal.ZERO);
        checkPrice(pricePerKwh, "Price");
        checkPrice(fee, "Service fee");

        DateTime from = Objects.requireNonNullElse(validFrom, now);
        if (from.isBefore(now)) {
            throw new SteveException.BadRequest("The start of a price cannot be in the past");
        }
        if (getTariffs().stream().anyMatch(t -> t.validFrom().isEqual(from))) {
            throw new SteveException.BadRequest("There is already a price with this start");
        }

        tariffRepository.add(new Tariff(null, getCurrency(), pricePerKwh, fee, from));
    }

    public void deleteUpcoming(int id) {
        if (!tariffRepository.deleteIfStartsAfter(id, DateTime.now())) {
            throw new SteveException.BadRequest("Only prices that have not started yet can be deleted. Add a new price instead.");
        }
    }

    /**
     * @return null if no price was valid at this time
     */
    @Nullable
    public static Tariff findAt(List<Tariff> oldestFirst, DateTime time) {
        Tariff result = null;
        for (Tariff tariff : oldestFirst) {
            if (tariff.validFrom().isAfter(time)) {
                break;
            }
            result = tariff;
        }
        return result;
    }

    @Nullable
    public static BigDecimal cost(@Nullable BigDecimal kwh, @Nullable Tariff tariff) {
        if (kwh == null || tariff == null) {
            return null;
        }
        return kwh.multiply(tariff.totalPerKwh()).setScale(2, RoundingMode.HALF_UP);
    }

    private static void checkPrice(BigDecimal value, String name) {
        if (value == null) {
            throw new SteveException.BadRequest(name + " is required");
        }
        if (value.signum() < 0 || value.compareTo(MAX_PRICE) > 0) {
            throw new SteveException.BadRequest(name + " must be between 0 and " + MAX_PRICE);
        }
        if (value.stripTrailingZeros().scale() > MAX_FRACTION_DIGITS) {
            throw new SteveException.BadRequest(name + " can have at most " + MAX_FRACTION_DIGITS + " decimal places");
        }
    }
}
