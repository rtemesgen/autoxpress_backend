-- Remaining stock per batch: expected sample quantities 18, 10, 7.
SELECT * FROM stock_available ORDER BY batch_id;

-- Credit sale: total 490000, paid 300000, outstanding 190000.
SELECT b.sale_id, c.name, b.total, b.paid, b.balance, b.due_date
FROM sale_balance b JOIN customer c ON c.customer_id = b.customer_id
WHERE b.balance > 0 ORDER BY b.due_date;

-- Revenue and money collected are different reports.
SELECT sale_date, SUM(total) AS invoiced_revenue
FROM sale_balance GROUP BY sale_date;
SELECT paid_date, SUM(amount) AS collections
FROM payment GROUP BY paid_date;

SELECT j.job_id, c.name, j.vehicle_registration, j.complaint,
       j.work_done, j.status, i.unit_price AS charge
FROM clinic_job j JOIN customer c ON c.customer_id = j.customer_id
LEFT JOIN sale_item i ON i.job_id = j.job_id;
