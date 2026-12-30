-- Price history of the EV Configuration page. A session is charged with the price that was valid when it started.
CREATE TABLE ev_tariff (
    ev_tariff_pk INT NOT NULL AUTO_INCREMENT,
    currency VARCHAR(3) NOT NULL,
    price_per_kwh DECIMAL(12, 4) NOT NULL,
    service_fee_per_kwh DECIMAL(12, 4) NOT NULL DEFAULT 0,
    valid_from TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (ev_tariff_pk),
    UNIQUE KEY ev_tariff_valid_from_uq (currency, valid_from)
);
