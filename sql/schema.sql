-- tables and  contents
CREATE TABLE supplier (
    supplier_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    country VARCHAR(60) NOT NULL,
    phone VARCHAR(30)
) ENGINE=InnoDB;

CREATE TABLE product (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    sku VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    category ENUM('TIRE', 'SPARE_PART') NOT NULL,
    item_condition ENUM('NEW', 'USED') NOT NULL,
    specifications VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE stock_batch (
    batch_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    supplier_id INT NOT NULL,
    import_reference VARCHAR(80) NOT NULL,
    source_country VARCHAR(60) NOT NULL,
    received_date DATE NOT NULL,
    quantity_received INT NOT NULL CHECK (quantity_received > 0),
    unit_cost DECIMAL(14,2) NOT NULL CHECK (unit_cost >= 0),
    resale_price DECIMAL(14,2) NOT NULL CHECK (resale_price >= 0),
    FOREIGN KEY (product_id) REFERENCES product(product_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
) ENGINE=InnoDB;

CREATE TABLE customer (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    customer_type ENUM('INDIVIDUAL', 'ORGANIZATION') NOT NULL,
    phone VARCHAR(30),
    address VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE clinic_job (
    job_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    vehicle_registration VARCHAR(30) NOT NULL,
    complaint VARCHAR(255) NOT NULL,
    work_done VARCHAR(255),
    status ENUM('OPEN', 'COMPLETED') NOT NULL DEFAULT 'OPEN',
    opened_date DATE NOT NULL,
    completed_date DATE,
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CHECK ((status = 'OPEN' AND completed_date IS NULL)
        OR (status = 'COMPLETED' AND completed_date IS NOT NULL)),
    CHECK (completed_date IS NULL OR completed_date >= opened_date)
) ENGINE=InnoDB;

CREATE TABLE sale (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT,
    sale_date DATE NOT NULL,
    payment_terms ENUM('CASH', 'CREDIT') NOT NULL,
    due_date DATE,
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CHECK ((payment_terms = 'CASH' AND due_date IS NULL)
        OR (payment_terms = 'CREDIT' AND customer_id IS NOT NULL AND due_date IS NOT NULL)),
    CHECK (due_date IS NULL OR due_date >= sale_date)
) ENGINE=InnoDB;

CREATE TABLE sale_item (
    sale_item_id INT PRIMARY KEY AUTO_INCREMENT,
    sale_id INT NOT NULL,
    batch_id INT,
    job_id INT UNIQUE,
    description VARCHAR(255) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(14,2) NOT NULL CHECK (unit_price >= 0),
    FOREIGN KEY (sale_id) REFERENCES sale(sale_id),
    FOREIGN KEY (batch_id) REFERENCES stock_batch(batch_id),
    FOREIGN KEY (job_id) REFERENCES clinic_job(job_id),
    CHECK ((batch_id IS NOT NULL AND job_id IS NULL)
        OR (batch_id IS NULL AND job_id IS NOT NULL AND quantity = 1))
) ENGINE=InnoDB;

CREATE TABLE payment (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    sale_id INT NOT NULL,
    paid_date DATE NOT NULL,
    amount DECIMAL(14,2) NOT NULL CHECK (amount > 0),
    method ENUM('CASH', 'MOBILE_MONEY', 'BANK') NOT NULL,
    reference VARCHAR(100),
    FOREIGN KEY (sale_id) REFERENCES sale(sale_id)
) ENGINE=InnoDB;

-- Derive stock and debt instead of storing a second editable total.
CREATE VIEW stock_available AS
SELECT b.batch_id, p.sku, p.name, b.unit_cost, b.resale_price,
       b.quantity_received - COALESCE(SUM(i.quantity), 0) AS quantity_available
FROM stock_batch b
JOIN product p ON p.product_id = b.product_id
LEFT JOIN sale_item i ON i.batch_id = b.batch_id
GROUP BY b.batch_id, p.sku, p.name, b.unit_cost, b.resale_price, b.quantity_received;

-- Aggregate lines and payments separately to avoid multiplying totals.
CREATE VIEW sale_balance AS
SELECT s.sale_id, s.customer_id, s.sale_date, s.payment_terms, s.due_date,
       COALESCE(items.total, 0) AS total,
       COALESCE(payments.paid, 0) AS paid,
       COALESCE(items.total, 0) - COALESCE(payments.paid, 0) AS balance
FROM sale s
LEFT JOIN (SELECT sale_id, SUM(quantity * unit_price) AS total
           FROM sale_item GROUP BY sale_id) items ON items.sale_id = s.sale_id
LEFT JOIN (SELECT sale_id, SUM(amount) AS paid
           FROM payment GROUP BY sale_id) payments ON payments.sale_id = s.sale_id;
