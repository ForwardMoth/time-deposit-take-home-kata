CREATE TABLE interest_accruals (
    id BIGSERIAL PRIMARY KEY,
    deposit_id INTEGER NOT NULL REFERENCES time_deposits(id),
    accrual_period VARCHAR(7) NOT NULL,
    CONSTRAINT uk_interest_accrual_deposit_period UNIQUE (deposit_id, accrual_period)
);
