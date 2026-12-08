CREATE DATABASE IF NOT EXISTS bicycle_rental CHARACTER SET utf8mb4;
USE bicycle_rental;

CREATE TABLE IF NOT EXISTS customers (
    login VARCHAR(100) PRIMARY KEY,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS bicycles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price_per_hour INT NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    gear_count INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS rentals (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_login VARCHAR(100) NOT NULL,
    bicycle_id INT NOT NULL,
    hours INT NOT NULL,
    cost INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (customer_login) REFERENCES customers(login),
    FOREIGN KEY (bicycle_id) REFERENCES bicycles(id)
);

INSERT INTO bicycles (id, name, price_per_hour, available, gear_count)
VALUES
(1, 'Городской велосипед', 500, TRUE, 0),
(2, 'Горный велосипед', 900, TRUE, 18),
(3, 'Дорожный велосипед', 650, TRUE, 0),
(4, 'Складной велосипед', 400, TRUE, 0),
(5, 'Спортивный велосипед', 800, TRUE, 0)
ON DUPLICATE KEY UPDATE id = id;
