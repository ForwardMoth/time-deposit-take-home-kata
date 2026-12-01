INSERT INTO time_deposits (id, plan_type, days, balance)
VALUES (1, 'basic', 31, 1200.00);

INSERT INTO withdrawals (id, time_deposit_id, amount, date)
VALUES (10, 1, 25.50, DATE '2026-01-10');
