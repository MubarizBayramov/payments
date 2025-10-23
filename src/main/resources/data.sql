CREATE TABLE client (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

INSERT INTO client (name) VALUES ('LIBRARIAN');
INSERT INTO client (name) VALUES ('BuyerApp');
INSERT INTO client (name) VALUES ('PaymentService');
INSERT INTO client (name) VALUES ('SellerPortal');
INSERT INTO client (name) VALUES ('BookStore');
INSERT INTO client (name) VALUES ('LibraryAdmin');

CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DOUBLE NOT NULL,
    client_id BIGINT NOT NULL,
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    commission DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PAID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (client_id) REFERENCES client(id)
);


