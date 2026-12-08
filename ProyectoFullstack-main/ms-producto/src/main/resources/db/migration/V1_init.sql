CREATE TABLE producto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    sku VARCHAR(30) NOT NULL,
    categoria_id BIGINT NOT NULL,
    PRIMARY KEY (id),
);

INSERT INTO producto (nombre, descripcion, precio, sku) VALUES
('Mouse Gamer', 'Mouse RGB con 6 botones programables', 24990.00, 'MOUSE-001'),
('Teclado Mecanico', 'Teclado mecanico switch blue', 45990.00, 'KEYB-001'),
('Pelota Futbol', 'Pelota profesional tamano 5', 19990.00, 'BALL-001'),
('Lampara LED', 'Lampara LED para escritorio', 15990.00, 'LAMP-001');