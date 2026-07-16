CREATE TABLE IF NOT EXISTS category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(32) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS component (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(128) NOT NULL,
    brand VARCHAR(64) NOT NULL,
    specs TEXT,
    image_url VARCHAR(512),
    price_min DECIMAL(10,2) NOT NULL,
    price_max DECIMAL(10,2) NOT NULL,
    search_keyword VARCHAR(256) NOT NULL,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_component_category FOREIGN KEY (category_id) REFERENCES category(id),
    UNIQUE KEY uk_component_category_name (category_id, name),
    KEY idx_component_category_status_name (category_id, status, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
