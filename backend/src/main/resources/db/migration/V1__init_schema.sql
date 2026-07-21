-- ShopSphere initial schema (PostgreSQL)
-- Flyway V1: users, products, orders, order_items, reviews

CREATE TABLE users (
    id          UUID PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE products (
    id           UUID PRIMARY KEY,
    name         VARCHAR(255)  NOT NULL,
    description  TEXT          NOT NULL,
    price        NUMERIC(12,2) NOT NULL,
    category     VARCHAR(120)  NOT NULL,
    image        VARCHAR(1024),
    stock        INTEGER       NOT NULL DEFAULT 0,
    rating       DOUBLE PRECISION NOT NULL DEFAULT 0,
    num_reviews  INTEGER       NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_products_category ON products (category);
CREATE INDEX idx_products_name ON products (lower(name));

CREATE TABLE orders (
    id                UUID PRIMARY KEY,
    user_id           UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    total_amount      NUMERIC(12,2) NOT NULL,
    status            VARCHAR(40)   NOT NULL DEFAULT 'Processing',
    shipping_address  TEXT          NOT NULL,
    payment_method    VARCHAR(60)   NOT NULL,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE INDEX idx_orders_user ON orders (user_id);

CREATE TABLE order_items (
    id          UUID PRIMARY KEY,
    order_id    UUID NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id  UUID NOT NULL REFERENCES products (id),
    quantity    INTEGER       NOT NULL,
    price       NUMERIC(12,2) NOT NULL
);
CREATE INDEX idx_order_items_order ON order_items (order_id);

CREATE TABLE reviews (
    id          UUID PRIMARY KEY,
    user_id     UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    product_id  UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    rating      INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment     TEXT    NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_review_user_product UNIQUE (product_id, user_id)
);
CREATE INDEX idx_reviews_product ON reviews (product_id);
