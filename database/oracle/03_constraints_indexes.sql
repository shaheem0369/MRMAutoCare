WHENEVER SQLERROR EXIT SQL.SQLCODE

ALTER TABLE customer ADD CONSTRAINT uq_customer_email UNIQUE (email);
ALTER TABLE vehicle ADD CONSTRAINT uq_vehicle_registration UNIQUE (registration_no);
ALTER TABLE vehicle ADD CONSTRAINT uq_vehicle_vin UNIQUE (vin);
ALTER TABLE technician ADD CONSTRAINT uq_technician_employee UNIQUE (employee_no);
ALTER TABLE spare_part ADD CONSTRAINT uq_spare_part_code UNIQUE (part_code);
ALTER TABLE invoice ADD CONSTRAINT uq_invoice_no UNIQUE (invoice_no);
ALTER TABLE invoice ADD CONSTRAINT uq_invoice_booking UNIQUE (booking_id);
ALTER TABLE payment ADD CONSTRAINT uq_payment_reference UNIQUE (reference_no);

ALTER TABLE vehicle ADD CONSTRAINT fk_vehicle_customer
    FOREIGN KEY (customer_id) REFERENCES customer (customer_id);
ALTER TABLE service_booking ADD CONSTRAINT fk_booking_customer
    FOREIGN KEY (customer_id) REFERENCES customer (customer_id);
ALTER TABLE service_booking ADD CONSTRAINT fk_booking_vehicle
    FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id);
ALTER TABLE service_booking ADD CONSTRAINT fk_booking_technician
    FOREIGN KEY (technician_id) REFERENCES technician (technician_id);
ALTER TABLE invoice ADD CONSTRAINT fk_invoice_booking
    FOREIGN KEY (booking_id) REFERENCES service_booking (booking_id);
ALTER TABLE invoice ADD CONSTRAINT fk_invoice_customer
    FOREIGN KEY (customer_id) REFERENCES customer (customer_id);
ALTER TABLE invoice_item ADD CONSTRAINT fk_item_invoice
    FOREIGN KEY (invoice_id) REFERENCES invoice (invoice_id) ON DELETE CASCADE;
ALTER TABLE invoice_item ADD CONSTRAINT fk_item_part
    FOREIGN KEY (spare_part_id) REFERENCES spare_part (spare_part_id);
ALTER TABLE payment ADD CONSTRAINT fk_payment_invoice
    FOREIGN KEY (invoice_id) REFERENCES invoice (invoice_id);

ALTER TABLE vehicle ADD CONSTRAINT ck_vehicle_year CHECK (manufacture_year BETWEEN 1900 AND 2100);
ALTER TABLE vehicle ADD CONSTRAINT ck_vehicle_mileage CHECK (mileage >= 0);
ALTER TABLE technician ADD CONSTRAINT ck_technician_active CHECK (active IN (0, 1));
ALTER TABLE service_booking ADD CONSTRAINT ck_booking_status
    CHECK (status IN ('PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'));
ALTER TABLE service_booking ADD CONSTRAINT ck_booking_cost CHECK (estimated_cost >= 0);
ALTER TABLE spare_part ADD CONSTRAINT ck_part_price CHECK (unit_price >= 0);
ALTER TABLE spare_part ADD CONSTRAINT ck_part_stock CHECK (quantity_in_stock >= 0);
ALTER TABLE spare_part ADD CONSTRAINT ck_part_reorder CHECK (reorder_level >= 0);
ALTER TABLE invoice ADD CONSTRAINT ck_invoice_amounts
    CHECK (subtotal >= 0 AND tax_amount >= 0 AND discount_amount >= 0 AND total_amount >= 0);
ALTER TABLE invoice ADD CONSTRAINT ck_invoice_status
    CHECK (status IN ('DRAFT', 'UNPAID', 'PARTIALLY_PAID', 'PAID', 'VOID'));
ALTER TABLE invoice_item ADD CONSTRAINT ck_item_values
    CHECK (quantity > 0 AND unit_price >= 0 AND line_total >= 0);
ALTER TABLE payment ADD CONSTRAINT ck_payment_amount CHECK (amount > 0);
ALTER TABLE payment ADD CONSTRAINT ck_payment_method
    CHECK (payment_method IN ('CASH', 'CARD', 'BANK_TRANSFER', 'ONLINE'));
ALTER TABLE payment ADD CONSTRAINT ck_payment_status
    CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED'));

CREATE INDEX ix_vehicle_customer ON vehicle (customer_id);
CREATE INDEX ix_booking_customer ON service_booking (customer_id);
CREATE INDEX ix_booking_vehicle ON service_booking (vehicle_id);
CREATE INDEX ix_booking_technician ON service_booking (technician_id);
CREATE INDEX ix_booking_date_status ON service_booking (booking_date, status);
CREATE INDEX ix_invoice_customer ON invoice (customer_id);
CREATE INDEX ix_invoice_status ON invoice (status);
CREATE INDEX ix_item_invoice ON invoice_item (invoice_id);
CREATE INDEX ix_item_part ON invoice_item (spare_part_id);
CREATE INDEX ix_payment_invoice ON payment (invoice_id);
CREATE INDEX ix_part_stock ON spare_part (quantity_in_stock, reorder_level);

PROMPT Constraints and indexes created.
