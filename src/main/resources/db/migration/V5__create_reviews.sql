CREATE TABLE reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NULL,
    buyer_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    rating INT NOT NULL,
    tags VARCHAR(255) NULL,
    comment VARCHAR(1000) NULL,
    seller_reply VARCHAR(1000) NULL,
    seller_replied_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_reviews_order UNIQUE (order_id),
    CONSTRAINT fk_reviews_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_reviews_buyer FOREIGN KEY (buyer_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_store FOREIGN KEY (store_id) REFERENCES stores (id),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    INDEX idx_reviews_store (store_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;