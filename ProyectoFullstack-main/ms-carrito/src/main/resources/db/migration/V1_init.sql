CREATE TABLE carritos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id BIGINT NOT NULL UNIQUE,
    activo BOOLEAN NOT NULL
);

CREATE TABLE items_carrito (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    carrito_id BIGINT NOT NULL,
    CONSTRAINT fk_item_carrito FOREIGN KEY (carrito_id) REFERENCES carritos(id) ON DELETE CASCADE
);

INSERT INTO carritos (cliente_id) VALUES
(1),
(2),
(3),
(4),
(5),
(6);


INSERT INTO items_carrito (producto_id, cantidad, carrito_id) VALUES
(1, 2, 1),
(3, 1, 1),
(5, 4, 1),

(2, 1, 2),
(4, 2, 2),

(6, 3, 3),
(7, 1, 3),
(8, 2, 3),

(9, 1, 4),

(10, 5, 5),
(1, 1, 5),

(3, 2, 6);
