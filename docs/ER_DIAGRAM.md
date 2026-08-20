# M.R.M AutoCare Oracle ER Diagram

The relational model stores strongly structured, transactional data. MongoDB
documents reference the numeric Oracle primary keys but are not part of the Oracle
foreign-key graph.

```mermaid
erDiagram
    CUSTOMER ||--o{ VEHICLE : owns
    CUSTOMER ||--o{ SERVICE_BOOKING : makes
    VEHICLE ||--o{ SERVICE_BOOKING : receives
    TECHNICIAN o|--o{ SERVICE_BOOKING : assigned_to
    SERVICE_BOOKING ||--o| INVOICE : billed_by
    CUSTOMER ||--o{ INVOICE : billed_to
    INVOICE ||--o{ INVOICE_ITEM : contains
    SPARE_PART o|--o{ INVOICE_ITEM : references
    INVOICE ||--o{ PAYMENT : settles

    CUSTOMER {
        NUMBER customer_id PK
        VARCHAR2 first_name
        VARCHAR2 last_name
        VARCHAR2 email UK
        VARCHAR2 phone
        VARCHAR2 address_line
        VARCHAR2 city
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }
    VEHICLE {
        NUMBER vehicle_id PK
        NUMBER customer_id FK
        VARCHAR2 registration_no UK
        VARCHAR2 vin UK
        VARCHAR2 make
        VARCHAR2 model_name
        NUMBER manufacture_year
        VARCHAR2 fuel_type
        NUMBER mileage
    }
    TECHNICIAN {
        NUMBER technician_id PK
        VARCHAR2 employee_no UK
        VARCHAR2 full_name
        VARCHAR2 specialization
        NUMBER active
    }
    SERVICE_BOOKING {
        NUMBER booking_id PK
        NUMBER customer_id FK
        NUMBER vehicle_id FK
        NUMBER technician_id FK
        TIMESTAMP booking_date
        VARCHAR2 service_type
        VARCHAR2 status
        NUMBER estimated_cost
    }
    SPARE_PART {
        NUMBER spare_part_id PK
        VARCHAR2 part_code UK
        VARCHAR2 part_name
        NUMBER unit_price
        NUMBER quantity_in_stock
        NUMBER reorder_level
    }
    INVOICE {
        NUMBER invoice_id PK
        VARCHAR2 invoice_no UK
        NUMBER booking_id FK_UK
        NUMBER customer_id FK
        DATE invoice_date
        NUMBER subtotal
        NUMBER tax_amount
        NUMBER discount_amount
        NUMBER total_amount
        VARCHAR2 status
    }
    INVOICE_ITEM {
        NUMBER invoice_item_id PK
        NUMBER invoice_id FK
        NUMBER spare_part_id FK
        VARCHAR2 description
        NUMBER quantity
        NUMBER unit_price
        NUMBER line_total
    }
    PAYMENT {
        NUMBER payment_id PK
        NUMBER invoice_id FK
        TIMESTAMP payment_date
        NUMBER amount
        VARCHAR2 payment_method
        VARCHAR2 reference_no UK
        VARCHAR2 status
    }
```

## Cardinality decisions

- A customer may own multiple vehicles and place multiple bookings.
- Each booking is for exactly one customer and vehicle; a technician is optional
  until the work is assigned.
- A booking can produce at most one invoice.
- An invoice can contain many labour/part lines and accept multiple payments.
- An invoice line can be labour-only, so its spare-part reference is optional.

The implementation adds unique keys, check constraints, foreign keys, lookup and
reporting indexes, eight sequences, audit timestamps, and business triggers.
