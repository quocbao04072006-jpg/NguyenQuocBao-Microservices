CREATE TABLE IF NOT EXISTS sales_orders (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    shipping_address VARCHAR(500),
    created_at DATETIME2 NOT NULL
);
