-- The password of the page "Charge", as a hash. At most one row. No row means that the page is turned off.
CREATE TABLE ev_charge_password (
    ev_charge_password_pk TINYINT NOT NULL DEFAULT 1,
    password_hash VARCHAR(100) NOT NULL,
    PRIMARY KEY (ev_charge_password_pk)
);
