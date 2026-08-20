-- Connect as AUTOCARE before running this script.
-- This is a non-destructive first-install script and intentionally fails if the
-- target tables already exist. It never drops existing coursework data.
WHENEVER SQLERROR EXIT SQL.SQLCODE

CREATE TABLE customer (
    customer_id      NUMBER(19)      NOT NULL,
    first_name       VARCHAR2(60)    NOT NULL,
    last_name        VARCHAR2(60)    NOT NULL,
    email            VARCHAR2(150)   NOT NULL,
    phone            VARCHAR2(30)    NOT NULL,
    address_line     VARCHAR2(250),
    city             VARCHAR2(80),
    created_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_customer PRIMARY KEY (customer_id)
);

CREATE TABLE vehicle (
    vehicle_id       NUMBER(19)      NOT NULL,
    customer_id      NUMBER(19)      NOT NULL,
    registration_no  VARCHAR2(30)    NOT NULL,
    vin              VARCHAR2(40),
    make              VARCHAR2(60)    NOT NULL,
    model_name        VARCHAR2(80)    NOT NULL,
    manufacture_year NUMBER(4)       NOT NULL,
    fuel_type         VARCHAR2(20)    NOT NULL,
    mileage           NUMBER(12)      DEFAULT 0 NOT NULL,
    created_at        TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at        TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_vehicle PRIMARY KEY (vehicle_id)
);

CREATE TABLE technician (
    technician_id    NUMBER(19)      NOT NULL,
    employee_no      VARCHAR2(30)    NOT NULL,
    full_name        VARCHAR2(120)   NOT NULL,
    phone            VARCHAR2(30)    NOT NULL,
    email            VARCHAR2(150),
    specialization   VARCHAR2(100)   NOT NULL,
    active            NUMBER(1)      DEFAULT 1 NOT NULL,
    created_at        TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at        TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_technician PRIMARY KEY (technician_id)
);

CREATE TABLE service_booking (
    booking_id       NUMBER(19)      NOT NULL,
    customer_id      NUMBER(19)      NOT NULL,
    vehicle_id       NUMBER(19)      NOT NULL,
    technician_id    NUMBER(19),
    booking_date     TIMESTAMP       NOT NULL,
    service_type     VARCHAR2(80)    NOT NULL,
    customer_notes   VARCHAR2(500),
    status           VARCHAR2(20)    DEFAULT 'PENDING' NOT NULL,
    estimated_cost   NUMBER(12,2)    DEFAULT 0 NOT NULL,
    created_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_service_booking PRIMARY KEY (booking_id)
);

CREATE TABLE spare_part (
    spare_part_id    NUMBER(19)      NOT NULL,
    part_code        VARCHAR2(40)    NOT NULL,
    part_name        VARCHAR2(120)   NOT NULL,
    description      VARCHAR2(300),
    unit_price       NUMBER(12,2)    NOT NULL,
    quantity_in_stock NUMBER(10)     DEFAULT 0 NOT NULL,
    reorder_level    NUMBER(10)      DEFAULT 5 NOT NULL,
    supplier_name    VARCHAR2(120),
    created_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_spare_part PRIMARY KEY (spare_part_id)
);

CREATE TABLE invoice (
    invoice_id       NUMBER(19)      NOT NULL,
    invoice_no       VARCHAR2(40)    NOT NULL,
    booking_id       NUMBER(19)      NOT NULL,
    customer_id      NUMBER(19)      NOT NULL,
    invoice_date     DATE            DEFAULT SYSDATE NOT NULL,
    subtotal         NUMBER(12,2)    DEFAULT 0 NOT NULL,
    tax_amount       NUMBER(12,2)    DEFAULT 0 NOT NULL,
    discount_amount  NUMBER(12,2)    DEFAULT 0 NOT NULL,
    total_amount     NUMBER(12,2)    DEFAULT 0 NOT NULL,
    status           VARCHAR2(20)    DEFAULT 'UNPAID' NOT NULL,
    created_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_invoice PRIMARY KEY (invoice_id)
);

CREATE TABLE invoice_item (
    invoice_item_id  NUMBER(19)      NOT NULL,
    invoice_id       NUMBER(19)      NOT NULL,
    spare_part_id    NUMBER(19),
    description      VARCHAR2(200)   NOT NULL,
    quantity         NUMBER(10)      DEFAULT 1 NOT NULL,
    unit_price       NUMBER(12,2)    NOT NULL,
    line_total       NUMBER(12,2)    NOT NULL,
    created_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_invoice_item PRIMARY KEY (invoice_item_id)
);

CREATE TABLE payment (
    payment_id       NUMBER(19)      NOT NULL,
    invoice_id       NUMBER(19)      NOT NULL,
    payment_date     TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    amount           NUMBER(12,2)    NOT NULL,
    payment_method   VARCHAR2(20)    NOT NULL,
    reference_no     VARCHAR2(80),
    status           VARCHAR2(20)    DEFAULT 'COMPLETED' NOT NULL,
    created_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at       TIMESTAMP       DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_payment PRIMARY KEY (payment_id)
);

PROMPT Oracle tables created.
