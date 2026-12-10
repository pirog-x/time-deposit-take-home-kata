-- Include deposits on both sides of each plan's interest threshold as of 2026-12-10.
insert into time_deposits (id, plan_type, opened_date, balance)
values
    (1, 'basic', '2026-11-09', 15000.00),
    (2, 'student', '2025-12-10', 5000.00),
    (3, 'student', '2025-12-09', 7500.00),
    (4, 'premium', '2026-10-26', 25000.00),
    (5, 'premium', '2026-10-25', 100000.00),
    (6, 'basic', '2026-11-10', 1000.00);

-- Include multiple withdrawals for one deposit and none for others.
insert into withdrawals (id, time_deposit_id, amount, date)
values
    (1, 1, 500.00, '2026-11-15'),
    (2, 1, 125.75, '2026-11-28'),
    (3, 5, 2500.00, '2026-12-01');
