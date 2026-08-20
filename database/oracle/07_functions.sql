WHENEVER SQLERROR EXIT SQL.SQLCODE

CREATE OR REPLACE FUNCTION fn_customer_total_spend (
    p_customer_id IN customer.customer_id%TYPE
) RETURN NUMBER AS
    v_total NUMBER(14,2);
BEGIN
    SELECT NVL(SUM(p.amount), 0)
      INTO v_total
      FROM payment p
      JOIN invoice i ON i.invoice_id = p.invoice_id
     WHERE i.customer_id = p_customer_id
       AND p.status = 'COMPLETED';
    RETURN v_total;
END;
/

CREATE OR REPLACE FUNCTION fn_vehicle_service_count (
    p_vehicle_id IN vehicle.vehicle_id%TYPE
) RETURN NUMBER AS
    v_count NUMBER;
BEGIN
    SELECT COUNT(*)
      INTO v_count
      FROM service_booking
     WHERE vehicle_id = p_vehicle_id
       AND status = 'COMPLETED';
    RETURN v_count;
END;
/

CREATE OR REPLACE FUNCTION fn_part_needs_reorder (
    p_spare_part_id IN spare_part.spare_part_id%TYPE
) RETURN VARCHAR2 AS
    v_stock spare_part.quantity_in_stock%TYPE;
    v_level spare_part.reorder_level%TYPE;
BEGIN
    SELECT quantity_in_stock, reorder_level
      INTO v_stock, v_level
      FROM spare_part
     WHERE spare_part_id = p_spare_part_id;
    RETURN CASE WHEN v_stock <= v_level THEN 'YES' ELSE 'NO' END;
EXCEPTION
    WHEN NO_DATA_FOUND THEN RETURN 'NOT_FOUND';
END;
/

PROMPT PL/SQL functions created.
