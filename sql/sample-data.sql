-- Fictional demonstration records. Run once, immediately after schema.sql.
START TRANSACTION;
INSERT INTO supplier (name, country, phone) VALUES
('Demo Japan Supplier', 'Japan', NULL),
('Demo Germany Supplier', 'Germany', NULL);
INSERT INTO product (sku, name, category, item_condition, specifications) VALUES
('TYRE-001', 'Passenger tire', 'TIRE', 'NEW', '205/55 R16'),
('PART-001', 'Brake pad set', 'SPARE_PART', 'NEW', 'Demo vehicle fitment');
INSERT INTO stock_batch
(product_id, supplier_id, import_reference, source_country, received_date, quantity_received, unit_cost, resale_price) VALUES
(1, 1, 'DEMO-IMPORT-01', 'Japan', '2026-12-01', 20, 150000, 190000),
(1, 1, 'DEMO-IMPORT-02', 'Japan', '2026-12-05', 10, 165000, 205000),
(2, 2, 'DEMO-IMPORT-03', 'Germany', '2026-12-05', 8, 80000, 110000);
INSERT INTO customer (name, customer_type, phone) VALUES
('Demo Motorist', 'INDIVIDUAL', NULL),
('Demo Transport Company', 'ORGANIZATION', NULL);
INSERT INTO clinic_job
(customer_id, vehicle_registration, complaint, work_done, status, opened_date, completed_date) VALUES
(1, 'DEMO-001', 'Punctured tire', 'Puncture repaired', 'COMPLETED', '2026-12-06', '2026-12-06');
INSERT INTO sale (customer_id, sale_date, payment_terms, due_date) VALUES
(2, '2026-12-06', 'CREDIT', '2026-12-20'),
(1, '2026-12-06', 'CASH', NULL);
INSERT INTO sale_item (sale_id, batch_id, job_id, description, quantity, unit_price) VALUES
(1, 1, NULL, 'Passenger tire 205/55 R16', 2, 190000),
(1, 3, NULL, 'Brake pad set', 1, 110000),
(2, NULL, 1, 'Puncture repair', 1, 15000);
INSERT INTO payment (sale_id, paid_date, amount, method) VALUES
(1, '2026-12-06', 200000, 'BANK'),
(1, '2026-12-08', 100000, 'MOBILE_MONEY'),
(2, '2026-12-06', 15000, 'CASH');
COMMIT;
