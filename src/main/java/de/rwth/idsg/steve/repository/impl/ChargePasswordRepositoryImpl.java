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

import de.rwth.idsg.steve.repository.ChargePasswordRepository;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static jooq.steve.db.Tables.EV_CHARGE_PASSWORD;

@Repository
@RequiredArgsConstructor
public class ChargePasswordRepositoryImpl implements ChargePasswordRepository {

    private static final byte PK = 1;

    private final DSLContext ctx;

    @Nullable
    @Override
    public String getHash() {
        return ctx.select(EV_CHARGE_PASSWORD.PASSWORD_HASH)
                  .from(EV_CHARGE_PASSWORD)
                  .where(EV_CHARGE_PASSWORD.EV_CHARGE_PASSWORD_PK.eq(PK))
                  .fetchOne(EV_CHARGE_PASSWORD.PASSWORD_HASH);
    }

    @Override
    public void setHash(String hash) {
        ctx.insertInto(EV_CHARGE_PASSWORD)
           .set(EV_CHARGE_PASSWORD.EV_CHARGE_PASSWORD_PK, PK)
           .set(EV_CHARGE_PASSWORD.PASSWORD_HASH, hash)
           .onDuplicateKeyUpdate()
           .set(EV_CHARGE_PASSWORD.PASSWORD_HASH, hash)
           .execute();
    }

    @Override
    public void delete() {
        ctx.deleteFrom(EV_CHARGE_PASSWORD).execute();
    }
}
