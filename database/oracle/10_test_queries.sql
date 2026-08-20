SET SERVEROUTPUT ON
SET LINESIZE 180
SET PAGESIZE 100

PROMPT === Customers and registered vehicles ===
SELECT c.customer_id,
       c.first_name || ' ' || c.last_name AS customer_name,
       v.registration_no,
       v.make,
       v.model_name
  FROM customer c
  LEFT JOIN vehicle v ON v.customer_id = c.customer_id
 ORDER BY c.customer_id;

PROMPT === Booking workload ===
SELECT status, COUNT(*) AS booking_count, SUM(estimated_cost) AS estimated_value
  FROM service_booking
 GROUP BY status
 ORDER BY status;

PROMPT === Invoice and payment reconciliation ===
SELECT i.invoice_no,
       i.total_amount,
       NVL(SUM(CASE WHEN p.status = 'COMPLETED' THEN p.amount END), 0) AS paid_amount,
       i.status
  FROM invoice i
  LEFT JOIN payment p ON p.invoice_id = i.invoice_id
 GROUP BY i.invoice_no, i.total_amount, i.status;

PROMPT === Function checks ===
SELECT fn_customer_total_spend(1003) AS customer_1003_spend,
       fn_vehicle_service_count(1003) AS vehicle_1003_services,
       fn_part_needs_reorder(1003) AS part_1003_reorder
  FROM dual;

PROMPT === Integrity checks ===
SELECT 'CUSTOMER' AS entity, COUNT(*) AS row_count FROM customer
UNION ALL SELECT 'VEHICLE', COUNT(*) FROM vehicle
UNION ALL SELECT 'SERVICE_BOOKING', COUNT(*) FROM service_booking
UNION ALL SELECT 'TECHNICIAN', COUNT(*) FROM technician
UNION ALL SELECT 'SPARE_PART', COUNT(*) FROM spare_part
UNION ALL SELECT 'INVOICE', COUNT(*) FROM invoice
UNION ALL SELECT 'INVOICE_ITEM', COUNT(*) FROM invoice_item
UNION ALL SELECT 'PAYMENT', COUNT(*) FROM payment;
