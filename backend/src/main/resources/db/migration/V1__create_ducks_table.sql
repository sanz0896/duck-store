CREATE TABLE ducks (
    id INT AUTO_INCREMENT PRIMARY KEY,

    color VARCHAR(20) NOT NULL,
    size VARCHAR(20) NOT NULL,

    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,

    deleted BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT uk_duck_color_size_price
        UNIQUE (color, size, price),

    CONSTRAINT chk_duck_price
        CHECK (price >= 0),

    CONSTRAINT chk_duck_quantity
        CHECK (quantity >= 0)
);
