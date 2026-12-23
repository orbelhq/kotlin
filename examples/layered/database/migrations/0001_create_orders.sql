-- create_orders: applied once by orbel migrate, in a transaction.
CREATE TABLE orders (
    id VARCHAR(36) PRIMARY KEY,
    customer VARCHAR(80) NOT NULL,
    lines TEXT NOT NULL,
    status VARCHAR(9) NOT NULL,
    version BIGINT NOT NULL
);
