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

import de.rwth.idsg.steve.repository.DashboardRepository;
import de.rwth.idsg.steve.repository.dto.ChargingSession;
import de.rwth.idsg.steve.repository.dto.SessionQuery;
import de.rwth.idsg.steve.repository.dto.TransactionMeterValue;
import jooq.steve.db.enums.EvseTopologySource;
import lombok.RequiredArgsConstructor;
import ocpp.cs._2015._10.Reason;
import org.joda.time.DateTime;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record9;
import org.jooq.SelectConditionStep;
import org.jooq.SortField;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static jooq.steve.db.Tables.CONNECTOR_METER_VALUE;
import static jooq.steve.db.Tables.EVSE;
import static jooq.steve.db.Tables.TRANSACTION;

@Repository
@RequiredArgsConstructor
public class DashboardRepositoryImpl implements DashboardRepository {

    /**
     * One sample of a three-phase station has around 15 values. This is enough to find the last value of each
     * measurand, also when clock-aligned samples with fewer measurands are in between.
     */
    private static final int METER_VALUE_LIMIT = 100;

    private static final String REFUSED = Reason.DE_AUTHORIZED.value();

    /** Stations send the meter values as text */
    private static final Field<BigDecimal> ENERGY_WH = TRANSACTION.STOP_VALUE.cast(SQLDataType.DECIMAL(20, 3))
        .minus(TRANSACTION.START_VALUE.cast(SQLDataType.DECIMAL(20, 3)));

    private final DSLContext ctx;

    @Override
    public List<ChargingSession> getActiveSessions() {
        return select(TRANSACTION.STOP_TIMESTAMP.isNull())
            .orderBy(TRANSACTION.TRANSACTION_PK)
            .fetch(DashboardRepositoryImpl::map);
    }

    @Override
    public List<ChargingSession> getSessionsStoppedSince(DateTime from) {
        return select(TRANSACTION.STOP_TIMESTAMP.ge(from))
            .orderBy(TRANSACTION.TRANSACTION_PK)
            .fetch(DashboardRepositoryImpl::map);
    }

    @Override
    public List<ChargingSession> getRecentSessions(int limit) {
        return select(DSL.trueCondition())
            .orderBy(TRANSACTION.TRANSACTION_PK.desc())
            .limit(limit)
            .fetch(DashboardRepositoryImpl::map);
    }

    @Override
    public int countSessions(SessionQuery query) {
        return ctx.fetchCount(select(conditionOf(query)));
    }

    @Override
    public List<ChargingSession> getSessions(SessionQuery query, int offset, int limit) {
        List<Field<?>> fields = switch (query.sort()) {
            case Id -> List.of();
            case Connector -> List.of(EVSE.CHARGE_BOX_ID, EVSE.EVSE_ID);
            case Card -> List.of(TRANSACTION.ID_TAG);
            case Started -> List.of(TRANSACTION.START_TIMESTAMP);
            case Stopped -> List.of(TRANSACTION.STOP_TIMESTAMP);
            case Duration -> List.of(DSL.field("timestampdiff(second, {0}, {1})", Long.class,
                TRANSACTION.START_TIMESTAMP, TRANSACTION.STOP_TIMESTAMP));
            case Energy -> List.of(ENERGY_WH);
            case StopReason -> List.of(TRANSACTION.STOP_REASON);
        };
        // the ID at last, so that equal values have the same order on every page
        List<SortField<?>> order = Stream.concat(fields.stream(), Stream.of(TRANSACTION.TRANSACTION_PK))
            .<SortField<?>>map(f -> query.descending() ? f.desc() : f.asc())
            .toList();

        return select(conditionOf(query))
            .orderBy(order)
            .limit(limit)
            .offset(offset)
            .fetch(DashboardRepositoryImpl::map);
    }

    private static Condition conditionOf(SessionQuery q) {
        Condition condition = DSL.trueCondition();
        if (q.search() != null) {
            condition = condition.and(TRANSACTION.ID_TAG.containsIgnoreCase(q.search())
                .or(EVSE.CHARGE_BOX_ID.containsIgnoreCase(q.search()))
                .or(TRANSACTION.STOP_REASON.containsIgnoreCase(q.search()))
                .or(TRANSACTION.TRANSACTION_PK.cast(String.class).eq(q.search())));
        }
        if (q.chargeBoxId() != null) {
            condition = condition.and(EVSE.CHARGE_BOX_ID.eq(q.chargeBoxId()));
        }
        if (q.connectorId() != null) {
            condition = condition.and(EVSE.EVSE_ID.eq(q.connectorId()));
        }
        if (q.idTag() != null) {
            condition = condition.and(TRANSACTION.ID_TAG.eq(q.idTag()));
        }
        if (q.from() != null) {
            condition = condition.and(TRANSACTION.START_TIMESTAMP.ge(q.from()));
        }
        if (q.to() != null) {
            condition = condition.and(TRANSACTION.START_TIMESTAMP.lt(q.to()));
        }
        return switch (q.state()) {
            case All -> condition;
            case Active -> condition.and(TRANSACTION.STOP_TIMESTAMP.isNull());
            case Finished -> condition.and(TRANSACTION.STOP_TIMESTAMP.isNotNull())
                .and(TRANSACTION.STOP_REASON.isNull().or(TRANSACTION.STOP_REASON.ne(REFUSED)).or(ENERGY_WH.ne(BigDecimal.ZERO)));
            case Refused -> condition.and(TRANSACTION.STOP_REASON.eq(REFUSED)).and(ENERGY_WH.eq(BigDecimal.ZERO));
        };
    }

    @Override
    public List<TransactionMeterValue> getLatestMeterValues(int transactionPk) {
        return ctx.selectFrom(CONNECTOR_METER_VALUE)
                  .where(CONNECTOR_METER_VALUE.TRANSACTION_PK.eq(transactionPk))
                  .orderBy(CONNECTOR_METER_VALUE.VALUE_TIMESTAMP.desc())
                  .limit(METER_VALUE_LIMIT)
                  .fetch()
                  .map(TransactionMeterValue::fromRecord);
    }

    @Override
    public boolean hasSessions(String idTag) {
        return ctx.fetchExists(TRANSACTION, TRANSACTION.ID_TAG.eq(idTag));
    }

    private SelectConditionStep<Record9<Integer, String, Integer, String, DateTime, String, DateTime, String, String>> select(Condition condition) {
        return ctx.select(
                TRANSACTION.TRANSACTION_PK,
                EVSE.CHARGE_BOX_ID,
                EVSE.EVSE_ID,
                TRANSACTION.ID_TAG,
                TRANSACTION.START_TIMESTAMP,
                TRANSACTION.START_VALUE,
                TRANSACTION.STOP_TIMESTAMP,
                TRANSACTION.STOP_VALUE,
                TRANSACTION.STOP_REASON)
            .from(TRANSACTION)
            .join(EVSE).on(TRANSACTION.EVSE_PK.eq(EVSE.EVSE_PK))
            .where(EVSE.TOPOLOGY_SOURCE.eq(EvseTopologySource.ocpp1))
            .and(condition);
    }

    private static ChargingSession map(Record9<Integer, String, Integer, String, DateTime, String, DateTime, String, String> r) {
        return new ChargingSession(r.value1(), r.value2(), r.value3(), r.value4(),
            r.value5(), r.value6(), r.value7(), r.value8(), r.value9());
    }
}
