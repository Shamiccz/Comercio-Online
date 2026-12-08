CREATE TABLE inventario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    producto_id BIGINT NOT NULL,
    stock_actual INT NOT NULL,
    stock_minimo INT NOT NULL,
    activo BOOLEAN NOT NULL,
    PRIMARY KEY (id)
);

INSERT INTO inventario (producto_id, stock_actual, stock_minimo) VALUES
(1, 50, 10),
(2, 30, 5),
(3, 100, 20),
(4, 15, 5),
(5, 8, 10),
(6, 60, 15),
(7, 22, 5),
(8, 0, 5),
(9, 12, 3),
(10, 75, 20);