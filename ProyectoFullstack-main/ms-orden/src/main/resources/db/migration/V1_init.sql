CREATE TABLE ordenes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id BIGINT NOT NULL,
    direccion_id BIGINT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(50) NOT NULL,
    fecha DATETIME NOT NULL
);

CREATE TABLE detalle_orden (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    orden_id BIGINT NOT NULL,
    CONSTRAINT fk_detalle_orden FOREIGN KEY (orden_id) REFERENCES ordenes(id) ON DELETE CASCADE
);

-- Poblar ordenes --
INSERT INTO ordenes (cliente_id, direccion_id, total, estado, fecha) VALUES
(1, 1, 50000.00, 'PENDIENTE', '2026-05-10 10:15:00'),
(2, 3, 30000.00, 'PAGADA', '2026-05-11 12:30:00'),
(3, 4, 70000.00, 'ENVIADA', '2026-05-12 15:45:00'),
(4, 6, 20000.00, 'ENTREGADA', '2026-05-13 09:20:00'),
(5, 7, 40000.00, 'CANCELADA', '2026-05-14 18:10:00');

-- Poblar detalle_orden --
INSERT INTO detalle_orden (producto_id, cantidad, precio_unitario, subtotal, orden_id) VALUES
(1, 2, 10000.00, 20000.00, 1),
(3, 3, 10000.00, 30000.00, 1),

(2, 1, 10000.00, 10000.00, 2),
(4, 2, 10000.00, 20000.00, 2),

(5, 4, 10000.00, 40000.00, 3),
(6, 3, 10000.00, 30000.00, 3),

(7, 2, 10000.00, 20000.00, 4),

(8, 1, 10000.00, 10000.00, 5),
(9, 3, 10000.00, 30000.00, 5);