create table merchants
(
    cnpj           varchar(14)  not null
        constraint pk_merchant
            primary key,
    name           varchar(100) not null
        constraint unique_merchant_name
            unique,
    email          varchar(100) not null
        constraint unique_merchant_email
            unique
        constraint valid_email
            check ((email)::text ~~ '%@%.com'::text),
    phone          varchar(20)  not null
        constraint unique_merchant_phone
            unique,
    created_at     timestamp default CURRENT_TIMESTAMP,
    account_number varchar(20)  not null
        constraint unique_account_number
            unique
);

alter table merchants
    owner to postgres;

create table customers
(
    id         varchar(14)  not null
        constraint pk_customer
            primary key,
    type       varchar(20)  not null
        constraint customer_type
            check ((type)::text = ANY ((ARRAY ['PERSON'::character varying, 'BUSINESS'::character varying])::text[])),
    name       varchar(100) not null,
    email      varchar(100) not null
        constraint unique_customer_email
            unique
        constraint valid_email
            check ((email)::text ~~ '%@%.com'::text),
    phone      varchar(20)  not null
        constraint unique_customer_phone
            unique,
    created_at timestamp default CURRENT_TIMESTAMP,
    cpf        varchar(11),
    cnpj       varchar(14)
);

alter table customers
    owner to postgres;

create table merchant_acc_balance
(
    cnpj              varchar(14) not null
        constraint pk_merchant_acc
            primary key
        constraint fk_merchant
            references merchants,
    available_balance numeric(15, 2) default 0.00
        constraint valid_available_balance
            check (available_balance >= (0)::numeric),
    pending_balance   numeric(15, 2) default 0.00
        constraint valid_pending_balance
            check (pending_balance >= (0)::numeric)
);

alter table merchant_acc_balance
    owner to postgres;

create table payments
(
    payment_id   integer generated always as identity (start with 5000)
        constraint pk_payments
            primary key,
    status       varchar(20) default 'PENDING'::character varying not null
        constraint valid_payment_status
            check ((status)::text = ANY
                   ((ARRAY ['PENDING'::character varying, 'APPROVED'::character varying, 'FAILED'::character varying])::text[])),
    created_at   timestamp   default CURRENT_TIMESTAMP,
    completed_at timestamp
);

alter table payments
    owner to postgres;

create table payment_requests
(
    pay_request_id  integer generated always as identity (start with 100)
        constraint pk_pay_request
            primary key,
    status          varchar(20) default 'PENDING'::character varying not null
        constraint pay_request_status
            check ((status)::text = ANY
                   ((ARRAY ['PENDING'::character varying, 'PAID'::character varying, 'EXPIRED'::character varying])::text[])),
    recipient_cnpj  varchar(14)                                      not null
        constraint fk_recipient_pay_request
            references merchants,
    sender_id       varchar(14)                                      not null
        constraint fk_sender_pay_request
            references customers,
    amount          numeric(15, 2)                                   not null
        constraint valid_pay_request_amount
            check (amount > (0)::numeric),
    created_at      timestamp   default CURRENT_TIMESTAMP,
    expiration_date timestamp generated always as ((created_at + '3 days'::interval)) stored,
    payment_id      integer                                          not null
        constraint fk_payment
            references payments,
    payment_method  varchar(20)                                      not null
        constraint valid_payment_method
            check ((payment_method)::text = ANY
                   ((ARRAY ['PIX'::character varying, 'CREDIT CARD'::character varying, 'BOLETO'::character varying])::text[]))
);

alter table payment_requests
    owner to postgres;

create unique index unique_paid_request_per_payment
    on payment_requests (payment_id)
    where ((status)::text = 'PAID'::text);

create table withdrawals
(
    withdraw_id       integer generated always as identity (start with 200000)
        constraint pk_withdraw
            primary key,
    status            varchar(20) default 'PROCESSING'::character varying not null
        constraint valid_withdraw_status
            check ((status)::text = ANY
                   ((ARRAY ['PROCESSING'::character varying, 'APPROVED'::character varying, 'FAILED'::character varying])::text[])),
    merchant_cnpj     varchar(14)                                         not null
        constraint fk_merchant_withdraw
            references merchants,
    recipient_account varchar(20)                                         not null
        constraint merchant_account_number
            references merchants (account_number),
    amount            numeric(15, 2)                                      not null
        constraint valid_withdraw_amount
            check (amount > (0)::numeric),
    created_at        timestamp   default CURRENT_TIMESTAMP,
    completed_at      timestamp
);

alter table withdrawals
    owner to postgres;

create table financial_ledger
(
    transaction_id integer generated always as identity (start with 100000)
        constraint pk_transaction
            primary key,
    merchant_cnpj  varchar(14)    not null
        constraint fk_merchant_cnpj
            references merchants,
    type           varchar(20)    not null
        constraint valid_transaction_type
            check ((type)::text = ANY ((ARRAY ['CREDIT'::character varying, 'DEBIT'::character varying])::text[])),
    amount         numeric(15, 2) not null
        constraint valid_transaction_amount
            check (amount > (0)::numeric),
    payment_id     integer
        constraint unique_ledger_payment
            unique
        constraint fk_payment_id
            references payments,
    withdraw_id    integer
        constraint unique_ledger_withdrawn
            unique
        constraint fk_withdraw_id
            references withdrawals,
    created_at     timestamp default CURRENT_TIMESTAMP,
    constraint valid_transaction_source
        check ((((type)::text = 'CREDIT'::text) AND (payment_id IS NOT NULL) AND (withdraw_id IS NULL)) OR
               (((type)::text = 'DEBIT'::text) AND (payment_id IS NULL) AND (withdraw_id IS NOT NULL)))
);

alter table financial_ledger
    owner to postgres;

create table customers_credentials
(
    customer_id       varchar(14) not null
        constraint pk_cust_credentials
            primary key
        constraint fk_cust_credentials
            references customers,
    customer_password varchar(60) not null,
    updated_at        timestamp default CURRENT_TIMESTAMP
);

alter table customers_credentials
    owner to postgres;

create table merchant_credentials
(
    merchant_cnpj     varchar(14) not null
        constraint pk_merch_credentials
            primary key
        constraint fk_merch_credentials
            references merchants,
    merchant_password varchar(60) not null,
    updated_at        timestamp default CURRENT_TIMESTAMP
);

alter table merchant_credentials
    owner to postgres;


