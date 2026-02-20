-- =============================================================
-- Database Initialization Script
-- Runs automatically when PostgreSQL container starts for the first time
-- =============================================================

-- Products table
CREATE TABLE IF NOT EXISTS product (
    id          BIGSERIAL    PRIMARY KEY,
    product_name VARCHAR(255) NOT NULL,
    created_by   VARCHAR(100) NOT NULL,
    created_on   TIMESTAMP    NOT NULL,
    modified_by  VARCHAR(100),
    modified_on  TIMESTAMP
);

-- Items table (linked to product via foreign key)
CREATE TABLE IF NOT EXISTS item (
    id         BIGSERIAL PRIMARY KEY,
    product_id BIGINT    NOT NULL,
    quantity   INT       NOT NULL,
    CONSTRAINT fk_item_product
        FOREIGN KEY (product_id) REFERENCES product(id)
        ON DELETE CASCADE  -- deleting a product removes all its items
);

-- Users table (for JWT auth)
CREATE TABLE IF NOT EXISTS app_user (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(100) UNIQUE NOT NULL,
    password      VARCHAR(255) NOT NULL,
    role          VARCHAR(50)  NOT NULL DEFAULT 'ROLE_USER',
    refresh_token TEXT
);

-- =============================================================
-- Indexes for Performance
-- =============================================================
CREATE INDEX IF NOT EXISTS idx_product_name       ON product(product_name);
CREATE INDEX IF NOT EXISTS idx_product_created_by ON product(created_by);
CREATE INDEX IF NOT EXISTS idx_item_product_id    ON item(product_id);
CREATE INDEX IF NOT EXISTS idx_user_username      ON app_user(username);
CREATE INDEX IF NOT EXISTS idx_user_refresh_token ON app_user(refresh_token);
