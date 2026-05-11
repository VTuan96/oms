CREATE TABLE order_status_event (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    order_id    VARCHAR(36)  NOT NULL,
    from_status VARCHAR(20)  NULL,
    to_status   VARCHAR(20)  NOT NULL,
    reason      VARCHAR(500) NULL,
    occurred_at DATETIME     NOT NULL,
    INDEX idx_ose_order_id (order_id),
    INDEX idx_ose_occurred_at (occurred_at)
);
