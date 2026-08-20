WHENEVER SQLERROR EXIT SQL.SQLCODE

CREATE OR REPLACE PROCEDURE sp_create_customer (
    p_first_name   IN customer.first_name%TYPE,
    p_last_name    IN customer.last_name%TYPE,
    p_email        IN customer.email%TYPE,
    p_phone        IN customer.phone%TYPE,
    p_address_line IN customer.address_line%TYPE,
    p_city         IN customer.city%TYPE,
    p_customer_id  OUT customer.customer_id%TYPE
) AS
BEGIN
    p_customer_id := seq_customer.NEXTVAL;
    INSERT INTO customer (
        customer_id, first_name, last_name, email, phone, address_line, city
    ) VALUES (
        p_customer_id, p_first_name, p_last_name, LOWER(p_email), p_phone, p_address_line, p_city
    );
END;
/

CREATE OR REPLACE PROCEDURE sp_update_booking_status (
    p_booking_id IN service_booking.booking_id%TYPE,
    p_status     IN service_booking.status%TYPE
) AS
BEGIN
    IF p_status NOT IN ('PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') THEN
        RAISE_APPLICATION_ERROR(-20001, 'Invalid booking status');
    END IF;

    UPDATE service_booking
       SET status = p_status,
           updated_at = SYSTIMESTAMP
     WHERE booking_id = p_booking_id;

    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'Booking not found');
    END IF;
END;
/

CREATE OR REPLACE PROCEDURE sp_recalculate_invoice (
    p_invoice_id IN invoice.invoice_id%TYPE
) AS
    v_subtotal invoice.subtotal%TYPE;
BEGIN
    SELECT NVL(SUM(line_total), 0)
      INTO v_subtotal
      FROM invoice_item
     WHERE invoice_id = p_invoice_id;

    UPDATE invoice
       SET subtotal = v_subtotal,
           total_amount = GREATEST(0, v_subtotal + tax_amount - discount_amount),
           updated_at = SYSTIMESTAMP
     WHERE invoice_id = p_invoice_id;
END;
/

CREATE OR REPLACE PROCEDURE sp_record_payment (
    p_invoice_id     IN payment.invoice_id%TYPE,
    p_amount         IN payment.amount%TYPE,
    p_payment_method IN payment.payment_method%TYPE,
    p_reference_no   IN payment.reference_no%TYPE,
    p_payment_id     OUT payment.payment_id%TYPE
) AS
BEGIN
    p_payment_id := seq_payment.NEXTVAL;
    INSERT INTO payment (
        payment_id, invoice_id, payment_date, amount,
        payment_method, reference_no, status
    ) VALUES (
        p_payment_id, p_invoice_id, SYSTIMESTAMP, p_amount,
        p_payment_method, p_reference_no, 'COMPLETED'
    );
END;
/

PROMPT PL/SQL procedures created.
