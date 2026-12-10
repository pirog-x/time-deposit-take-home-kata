-- Store deposits and their withdrawals using snake_case identifiers.
create table time_deposits (
    id integer primary key,
    plan_type varchar(50) not null,
    opened_date date not null,
    last_interest_applied_date date,
    balance numeric(19, 2) not null
);

create table withdrawals (
    id integer primary key,
    time_deposit_id integer not null references time_deposits (id),
    amount numeric(19, 2) not null,
    date date not null
);

-- Support withdrawal lookups by deposit.
create index idx_withdrawals_time_deposit_id on withdrawals (time_deposit_id);
