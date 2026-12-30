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
package de.rwth.idsg.steve.repository.impl;

import de.rwth.idsg.steve.SteveException;
import de.rwth.idsg.steve.repository.TariffRepository;
import de.rwth.idsg.steve.repository.dto.Tariff;
import lombok.RequiredArgsConstructor;
import org.joda.time.DateTime;
import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;

import static jooq.steve.db.Tables.EV_TARIFF;

@Repository
@RequiredArgsConstructor
public class TariffRepositoryImpl implements TariffRepository {

    private final DSLContext ctx;

    @Override
    public List<Tariff> getTariffs(String currency) {
        return ctx.selectFrom(EV_TARIFF)
                  .where(EV_TARIFF.CURRENCY.eq(currency))
                  .orderBy(EV_TARIFF.VALID_FROM)
                  .fetch()
                  .map(r -> new Tariff(r.getEvTariffPk(), r.getCurrency(), r.getPricePerKwh(), r.getServiceFeePerKwh(), r.getValidFrom()));
    }

    @Override
    public void add(Tariff tariff) {
        try {
            ctx.insertInto(EV_TARIFF)
               .set(EV_TARIFF.CURRENCY, tariff.currency())
               .set(EV_TARIFF.PRICE_PER_KWH, tariff.pricePerKwh())
               .set(EV_TARIFF.SERVICE_FEE_PER_KWH, tariff.serviceFeePerKwh())
               .set(EV_TARIFF.VALID_FROM, tariff.validFrom())
               .execute();
        } catch (DataAccessException e) {
            throw new SteveException("Failed to save the price", e);
        }
    }

    @Override
    public boolean deleteIfStartsAfter(int id, DateTime now) {
        return ctx.deleteFrom(EV_TARIFF)
                  .where(EV_TARIFF.EV_TARIFF_PK.eq(id))
                  .and(EV_TARIFF.VALID_FROM.gt(now))
                  .execute() == 1;
    }
}
