WHENEVER SQLERROR EXIT SQL.SQLCODE

CREATE OR REPLACE PROCEDURE sp_open_upcoming_bookings (
    p_days   IN NUMBER DEFAULT 7,
    p_result OUT SYS_REFCURSOR
) AS
BEGIN
    OPEN p_result FOR
        SELECT b.booking_id,
               c.first_name || ' ' || c.last_name AS customer_name,
               v.registration_no,
               b.booking_date,
               b.service_type,
               b.status
          FROM service_booking b
          JOIN customer c ON c.customer_id = b.customer_id
          JOIN vehicle v ON v.vehicle_id = b.vehicle_id
         WHERE b.booking_date BETWEEN SYSTIMESTAMP AND SYSTIMESTAMP + NUMTODSINTERVAL(p_days, 'DAY')
           AND b.status IN ('PENDING', 'CONFIRMED')
         ORDER BY b.booking_date;
END;
/

-- Explicit cursor example suitable for SQL*Plus coursework demonstration.
DECLARE
    CURSOR c_low_stock IS
        SELECT part_code, part_name, quantity_in_stock, reorder_level
          FROM spare_part
         WHERE quantity_in_stock <= reorder_level
         ORDER BY quantity_in_stock;
BEGIN
    DBMS_OUTPUT.PUT_LINE('LOW STOCK PARTS');
    FOR part_record IN c_low_stock LOOP
        DBMS_OUTPUT.PUT_LINE(
            part_record.part_code || ' - ' || part_record.part_name ||
            ': ' || part_record.quantity_in_stock || '/' || part_record.reorder_level
        );
    END LOOP;
END;
/

PROMPT Cursor examples created and executed.
