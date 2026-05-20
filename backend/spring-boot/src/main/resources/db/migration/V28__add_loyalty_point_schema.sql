-- Migration: Add loyalty point schema
-- Requirements: FR55, FR56, FR57, FR58, FR59, FR60, FR61
-- Adds point tracking fields to customer and order tables
-- Creates point_transaction audit table

ALTER TABLE customer
    ADD COLUMN current_point  INT NOT NULL DEFAULT 0,
    ADD COLUMN lifetime_point INT NOT NULL DEFAULT 0;

ALTER TABLE `order`
    ADD COLUMN order_point_status VARCHAR(20) NULL;

CREATE TABLE point_transaction (
    id            VARCHAR(36)  NOT NULL,
    customer_id   VARCHAR(36)  NOT NULL,
    order_id      VARCHAR(36)  NULL,
    type          VARCHAR(20)  NOT NULL,
    point_change  INT          NOT NULL,
    balance_after INT          NOT NULL,
    description   VARCHAR(500) NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS',
    created_at    TIMESTAMP    NOT NULL,
    created_by    VARCHAR(100) NULL,
    PRIMARY KEY (id)
);
