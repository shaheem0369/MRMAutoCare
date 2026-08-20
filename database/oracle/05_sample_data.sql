WHENEVER SQLERROR EXIT SQL.SQLCODE

INSERT INTO customer VALUES (1001, 'Nimal', 'Perera', 'nimal.perera@example.com', '+94 77 123 4567', '12 Galle Road', 'Colombo', SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO customer VALUES (1002, 'Ayesha', 'Fernando', 'ayesha.fernando@example.com', '+94 71 222 3344', '84 Temple Lane', 'Kandy', SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO customer VALUES (1003, 'Kasun', 'Silva', 'kasun.silva@example.com', '+94 76 908 1122', '25 Station Road', 'Gampaha', SYSTIMESTAMP, SYSTIMESTAMP);

INSERT INTO vehicle VALUES (1001, 1001, 'CAA-4521', 'JH4KA8260MC001001', 'Toyota', 'Prius', 2018, 'HYBRID', 68420, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO vehicle VALUES (1002, 1002, 'WP-KY-7788', 'KMHCT4AE1HU001002', 'Hyundai', 'Grand i10', 2019, 'PETROL', 42110, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO vehicle VALUES (1003, 1003, 'CAB-9901', 'MALBB51BLJM001003', 'Honda', 'Vezel', 2020, 'HYBRID', 35900, SYSTIMESTAMP, SYSTIMESTAMP);

INSERT INTO technician VALUES (1001, 'TECH-001', 'Ruwan Jayasinghe', '+94 77 555 1200', 'ruwan@mrmautocare.lk', 'Engine and Hybrid Systems', 1, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO technician VALUES (1002, 'TECH-002', 'Imesha Rodrigo', '+94 71 555 1300', 'imesha@mrmautocare.lk', 'Electrical Diagnostics', 1, SYSTIMESTAMP, SYSTIMESTAMP);

INSERT INTO spare_part VALUES (1001, 'OIL-5W30-4L', 'Synthetic Engine Oil 5W-30', 'Four litre fully synthetic engine oil', 18500, 24, 8, 'Lanka Lubricants', SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO spare_part VALUES (1002, 'FLT-OIL-TOY', 'Toyota Oil Filter', 'OEM-compatible oil filter', 4200, 35, 10, 'Auto Parts Lanka', SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO spare_part VALUES (1003, 'PAD-FR-HON', 'Honda Front Brake Pads', 'Ceramic front brake pad set', 28500, 6, 5, 'Metro Spares', SYSTIMESTAMP, SYSTIMESTAMP);

INSERT INTO service_booking VALUES (1001, 1001, 1001, 1001, SYSTIMESTAMP + INTERVAL '1' DAY, 'Full Service', 'Check hybrid battery health', 'CONFIRMED', 32000, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO service_booking VALUES (1002, 1002, 1002, 1002, SYSTIMESTAMP + INTERVAL '2' DAY, 'Electrical Diagnosis', 'Intermittent dashboard warning', 'PENDING', 12000, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO service_booking VALUES (1003, 1003, 1003, 1001, SYSTIMESTAMP - INTERVAL '10' DAY, 'Brake Service', 'Front brake vibration', 'COMPLETED', 46000, SYSTIMESTAMP, SYSTIMESTAMP);

INSERT INTO invoice VALUES (1001, 'INV-2026-1001', 1003, 1003, SYSDATE - 9, 42000, 7560, 3560, 46000, 'PAID', SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO invoice_item VALUES (1001, 1001, 1003, 'Honda front brake pad set', 1, 28500, 28500, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO invoice_item VALUES (1002, 1001, NULL, 'Brake inspection and labour', 1, 13500, 13500, SYSTIMESTAMP, SYSTIMESTAMP);
INSERT INTO payment VALUES (1001, 1001, SYSTIMESTAMP - INTERVAL '9' DAY, 46000, 'CARD', 'CARD-2026-1001', 'COMPLETED', SYSTIMESTAMP, SYSTIMESTAMP);

COMMIT;
PROMPT Realistic Oracle sample data inserted.
