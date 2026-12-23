CREATE DATABASE payment_system;
CREATE SCHEMA IF NOT EXISTS payment_system;
SET search_path TO payment_system;

-- =========================================================
-- ENUM TYPES
-- =========================================================

CREATE TYPE payment_system.customer_type AS ENUM (
    'PERSON',
    'BUSINESS'
    );

CREATE TYPE payment_system.payment_status AS ENUM (
    'PENDING',
    'APPROVED',
    'FAILED',
    'CANCELED',
    'EXPIRED'
    );

CREATE TYPE payment_system.pay_request_status AS ENUM (
    'PENDING',
    'PAID',
    'EXPIRED',
    'CANCELED'
    );

CREATE TYPE payment_system.payment_method AS ENUM (
    'PIX',
    'CARD',
    'BOLETO'
    );

CREATE TYPE payment_system.withdraw_status AS ENUM (
    'PROCESSING',
    'APPROVED',
    'FAILED'
    );

CREATE TYPE payment_system.ledger_type AS ENUM (
    'CREDIT',
    'DEBIT'
    );

-- =========================================================
-- TABLES
-- =========================================================

CREATE TABLE payment_system.customers
(
    customer_id BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 10000)
        CONSTRAINT pk_customer PRIMARY KEY,
    type        payment_system.customer_type NOT NULL,
    name        VARCHAR(100)                 NOT NULL,
    email       VARCHAR(100)                 NOT NULL
        CONSTRAINT unique_customer_email UNIQUE
        CONSTRAINT valid_customer_email CHECK (email ~* '^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$'),
    phone       VARCHAR(11)                  NOT NULL
        CONSTRAINT unique_customer_phone UNIQUE,
    created_at  TIMESTAMP                    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cpf         VARCHAR(11)
        CONSTRAINT unique_customer_cpf UNIQUE
        CONSTRAINT valid_customer_cpf_len CHECK (cpf IS NULL OR char_length(cpf) = 11),
    cnpj        VARCHAR(14)
        CONSTRAINT unique_customer_cnpj UNIQUE
        CONSTRAINT valid_customer_cnpj_len CHECK (cnpj IS NULL OR char_length(cnpj) = 14),

    -- Strict document exclusivity by customer type
    CONSTRAINT valid_customer_document CHECK (
        (type = 'PERSON'   AND cpf IS NOT NULL AND cnpj IS NULL) OR
        (type = 'BUSINESS' AND cnpj IS NOT NULL AND cpf IS NULL)
        )
);

CREATE TABLE payment_system.customers_credentials
(
    customer_id       BIGINT      NOT NULL
        CONSTRAINT pk_cust_credentials PRIMARY KEY
        CONSTRAINT fk_cust_credentials REFERENCES payment_system.customers (customer_id),
    customer_password VARCHAR(60) NOT NULL
        CONSTRAINT valid_cust_password_len CHECK (char_length(customer_password) = 60),
    updated_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payment_system.merchants
(
    merchant_id    BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 1000)
        CONSTRAINT pk_merchant PRIMARY KEY,
    cnpj           VARCHAR(14)  NOT NULL
        CONSTRAINT unique_merchant_cnpj UNIQUE
        CONSTRAINT valid_merchant_cnpj_len CHECK (char_length(cnpj) = 14),
    name           VARCHAR(100) NOT NULL
        CONSTRAINT unique_merchant_name UNIQUE,
    email          VARCHAR(100) NOT NULL
        CONSTRAINT unique_merchant_email UNIQUE
        CONSTRAINT valid_merchant_email CHECK (email ~* '^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$'),
    phone          VARCHAR(11)  NOT NULL
        CONSTRAINT unique_merchant_phone UNIQUE,
    account_number BIGINT  NOT NULL
        CONSTRAINT unique_merchant_account_number UNIQUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payment_system.merchant_credentials
(
    merchant_id       BIGINT      NOT NULL
        CONSTRAINT pk_merch_credentials PRIMARY KEY
        CONSTRAINT fk_merch_credentials REFERENCES payment_system.merchants (merchant_id),
    merchant_password VARCHAR(60) NOT NULL
        CONSTRAINT valid_merch_password_len CHECK (char_length(merchant_password) = 60),
    updated_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payment_system.merchant_acc_balance
(
    merchant_id       BIGINT         NOT NULL
        CONSTRAINT pk_merchant_acc PRIMARY KEY
        CONSTRAINT fk_merchant_acc REFERENCES payment_system.merchants (merchant_id),
    available_balance NUMERIC(15, 2) NOT NULL DEFAULT 0.00
        CONSTRAINT valid_available_balance CHECK (available_balance >= 0),
    pending_balance   NUMERIC(15, 2) NOT NULL DEFAULT 0.00
        CONSTRAINT valid_pending_balance CHECK (pending_balance >= 0),
    blocked_balance   NUMERIC(15, 2) NOT NULL DEFAULT 0.00
        CONSTRAINT valid_blocked_balance CHECK (blocked_balance >= 0)
);

CREATE TABLE payment_system.payments
(
    payment_id   BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 500000)
        CONSTRAINT pk_payments PRIMARY KEY,
    customer_id  BIGINT                        NOT NULL
        CONSTRAINT fk_payment_customer REFERENCES payment_system.customers (customer_id),
    recipient_id BIGINT                        NOT NULL
        CONSTRAINT fk_payment_recipient REFERENCES payment_system.merchants (merchant_id),
    amount       NUMERIC(15, 2)                NOT NULL
        CONSTRAINT valid_payment_amount CHECK (amount > 0),
    status       payment_system.payment_status NOT NULL DEFAULT 'PENDING',
    created_at   TIMESTAMP                     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,

    -- PENDING must not have completed_at; final states (APPROVED/FAILED) must have it
    CONSTRAINT valid_payment_completion CHECK (
        (status = 'PENDING' AND completed_at IS NULL) OR
        (status IN ('APPROVED', 'FAILED') AND completed_at IS NOT NULL)
        )
);



CREATE TABLE payment_system.payment_requests
(
    pay_request_id  BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 1000000)
        CONSTRAINT pk_pay_request PRIMARY KEY,
    external_reference UUID not null
        CONSTRAINT unique_pr_external_reference UNIQUE,
    status          payment_system.pay_request_status NOT NULL DEFAULT 'PENDING',
    recipient_id    BIGINT                            NOT NULL
        CONSTRAINT fk_recipient_pay_request REFERENCES payment_system.merchants (merchant_id),
    sender_id       BIGINT                            NOT NULL
        CONSTRAINT fk_sender_pay_request REFERENCES payment_system.customers (customer_id),
    amount          NUMERIC(15, 2)                    NOT NULL
        CONSTRAINT valid_pay_request_amount CHECK (amount > 0),
    payment_method  payment_system.payment_method     NOT NULL,
    payment_code VARCHAR(255)
        CONSTRAINT unique_payment_code UNIQUE,
    created_at      TIMESTAMP                         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expiration_date TIMESTAMP GENERATED ALWAYS AS (created_at + INTERVAL '3 days') STORED,
    payment_id      BIGINT                            NOT NULL
        CONSTRAINT fk_pay_request_payment REFERENCES payment_system.payments (payment_id)
);

-- At most one PAID payment_request per payment
CREATE UNIQUE INDEX unique_paid_request_per_payment
    ON payment_system.payment_requests (payment_id)
    WHERE status = 'PAID';

CREATE TABLE payment_system.withdrawals
(
    withdraw_id       BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 200000)
        CONSTRAINT pk_withdraw PRIMARY KEY,
    externalReference UUID                           not null
        CONSTRAINT unique_withdraw_external_reference UNIQUE,
    status            payment_system.withdraw_status NOT NULL DEFAULT 'PROCESSING',
    merchant_id       BIGINT                         NOT NULL
        CONSTRAINT fk_merchant_withdraw REFERENCES payment_system.merchants (merchant_id),
    recipient_account BIGINT                    NOT NULL
        CONSTRAINT fk_withdraw_merchant_account REFERENCES payment_system.merchants (account_number),
    amount            NUMERIC(15, 2)                 NOT NULL
        CONSTRAINT valid_withdraw_amount CHECK (amount > 0),
    created_at        TIMESTAMP                      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at      TIMESTAMP,

    -- PROCESSING has no completed_at; APPROVED requires completed_at
    CONSTRAINT valid_withdraw_completion CHECK (
        (status = 'PROCESSING' AND completed_at IS NULL) OR
        (status = 'APPROVED'   AND completed_at IS NOT NULL) OR
        (status = 'FAILED')
        )
);

CREATE TABLE payment_system.financial_ledger
(
    transaction_id      BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 100000)
        CONSTRAINT pk_transaction PRIMARY KEY,
    bank_transaction_id BIGINT                     NOT NULL
        CONSTRAINT unique_bank_transaction_id UNIQUE,
    merchant_id         BIGINT                     NOT NULL
        CONSTRAINT fk_ledger_merchant REFERENCES payment_system.merchants (merchant_id),
    type                payment_system.ledger_type NOT NULL,
    amount              NUMERIC(15, 2)             NOT NULL
        CONSTRAINT valid_transaction_amount CHECK (amount > 0),
    payment_id          BIGINT
        CONSTRAINT unique_ledger_payment UNIQUE
        CONSTRAINT fk_ledger_payment REFERENCES payment_system.payments (payment_id),
    withdraw_id         BIGINT
        CONSTRAINT unique_ledger_withdraw UNIQUE
        CONSTRAINT fk_ledger_withdraw REFERENCES payment_system.withdrawals (withdraw_id),
    created_at          TIMESTAMP                  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- CREDIT must reference only a payment; DEBIT must reference only a withdrawal
    CONSTRAINT valid_transaction_source CHECK (
        (type = 'CREDIT' AND payment_id IS NOT NULL AND withdraw_id IS NULL) OR
        (type = 'DEBIT'  AND payment_id IS NULL     AND withdraw_id IS NOT NULL)
        )
);