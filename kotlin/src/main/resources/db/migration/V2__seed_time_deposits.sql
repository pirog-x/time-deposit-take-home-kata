-- Include deposits on both sides of each plan's interest threshold.
insert into time_deposits (id, plan_type, days, balance)
values
    (1, 'basic', 31, 15000.00),
    (2, 'student', 365, 5000.00),
    (3, 'student', 366, 7500.00),
    (4, 'premium', 45, 25000.00),
    (5, 'premium', 46, 100000.00),
    (6, 'basic', 30, 1000.00);

-- Include multiple withdrawals for one deposit and none for others.
insert into withdrawals (id, time_deposit_id, amount, date)
values
    (1, 1, 500.00, '2026-11-15'),
    (2, 1, 125.75, '2026-11-28'),
    (3, 5, 2500.00, '2026-12-01');
