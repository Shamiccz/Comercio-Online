CREATE TABLE direcciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id BIGINT NOT NULL,
    calle VARCHAR(150) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    comuna VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    region VARCHAR(100) NOT NULL,
    codigo_postal VARCHAR(20) NOT NULL,
    referencia VARCHAR(255) NOT NULL,
    principal BOOLEAN NOT NULL,
);

INSERT INTO direcciones
(cliente_id, calle, numero, comuna, ciudad, region, codigo_postal, referencia, principal)
VALUES
(1, 'Av. Concha y Toro', '123', 'Puente Alto', 'Santiago', 'Metropolitana', '8150000', 'Casa azul, porton negro', TRUE),
(1, 'Pasaje Los Aromos', '456', 'Puente Alto', 'Santiago', 'Metropolitana', '8150001', 'Frente a la plaza', FALSE),
(2, 'Las Torres', '742', 'Puente Alto', 'Santiago', 'Metropolitana', '8150002', 'Depto 12, block B', TRUE),
(3, 'Av. La Florida', '1500', 'La Florida', 'Santiago', 'Metropolitana', '8240000', 'Cerca del metro', TRUE),
(3, 'Calle Nueva Uno', '88', 'Macul', 'Santiago', 'Metropolitana', '7810000', 'Casa esquina', FALSE),
(4, 'Los Carrera', '321', 'Maipu', 'Santiago', 'Metropolitana', '9250000', 'Porton gris', TRUE),
(5, 'Gran Avenida', '654', 'San Miguel', 'Santiago', 'Metropolitana', '8900000', 'Timbre blanco', TRUE),
(6, 'Providencia', '777', 'Providencia', 'Santiago', 'Metropolitana', '7500000', 'Oficina 304', TRUE),
(6, 'Holanda', '245', 'Providencia', 'Santiago', 'Metropolitana', '7500001', 'Recepcion en conserjeria', FALSE),
(7, 'Vicuña Mackenna', '888', 'Nunoa', 'Santiago', 'Metropolitana', '7750000', 'Casa de dos pisos', TRUE),
(8, 'Independencia', '159', 'Independencia', 'Santiago', 'Metropolitana', '8380000', 'Entrada lateral', TRUE),
(9, 'Apoquindo', '951', 'Las Condes', 'Santiago', 'Metropolitana', '7550000', 'Torre norte, piso 8', TRUE),
(10, 'Recoleta', '753', 'Recoleta', 'Santiago', 'Metropolitana', '8420000', 'Frente a farmacia', TRUE);