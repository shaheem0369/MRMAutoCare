WHENEVER SQLERROR EXIT SQL.SQLCODE

CREATE OR REPLACE TRIGGER trg_customer_timestamps
BEFORE INSERT OR UPDATE ON customer
FOR EACH ROW
BEGIN
    IF INSERTING THEN
        :NEW.created_at := NVL(:NEW.created_at, SYSTIMESTAMP);
    END IF;
    :NEW.updated_at := SYSTIMESTAMP;
    :NEW.email := LOWER(:NEW.email);
END;
/

CREATE OR REPLACE TRIGGER trg_vehicle_timestamps
BEFORE INSERT OR UPDATE ON vehicle
FOR EACH ROW
BEGIN
    IF INSERTING THEN :NEW.created_at := NVL(:NEW.created_at, SYSTIMESTAMP); END IF;
    :NEW.updated_at := SYSTIMESTAMP;
    :NEW.registration_no := UPPER(:NEW.registration_no);
END;
/

CREATE OR REPLACE TRIGGER trg_booking_timestamps
BEFORE INSERT OR UPDATE ON service_booking
FOR EACH ROW
BEGIN
    IF INSERTING THEN :NEW.created_at := NVL(:NEW.created_at, SYSTIMESTAMP); END IF;
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

CREATE OR REPLACE TRIGGER trg_invoice_item_total
BEFORE INSERT OR UPDATE OF quantity, unit_price ON invoice_item
FOR EACH ROW
BEGIN
    :NEW.line_total := :NEW.quantity * :NEW.unit_price;
    IF INSERTING THEN :NEW.created_at := NVL(:NEW.created_at, SYSTIMESTAMP); END IF;
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

CREATE OR REPLACE TRIGGER trg_payment_invoice_status
AFTER INSERT OR UPDATE OR DELETE ON payment
BEGIN
    UPDATE invoice i
       SET status = CASE
           WHEN (SELECT NVL(SUM(p.amount), 0) FROM payment p
                  WHERE p.invoice_id = i.invoice_id AND p.status = 'COMPLETED') = 0
               THEN 'UNPAID'
           WHEN (SELECT NVL(SUM(p.amount), 0) FROM payment p
                  WHERE p.invoice_id = i.invoice_id AND p.status = 'COMPLETED') < i.total_amount
               THEN 'PARTIALLY_PAID'
           ELSE 'PAID'
       END,
       updated_at = SYSTIMESTAMP
     WHERE i.status <> 'VOID';
END;
/

PROMPT Business and audit triggers created.
