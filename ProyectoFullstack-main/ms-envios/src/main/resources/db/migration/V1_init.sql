CREATE TABLE envios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    orden_id BIGINT NOT NULL,
    direccion_id BIGINT NOT NULL,
    transportista VARCHAR(100) NOT NULL,
    numero_seguimiento VARCHAR(100) NOT NULL UNIQUE,
    estado VARCHAR(50) NOT NULL,
    fecha_envio DATETIME NOT NULL,
    activo BOOLEAN NOT NULL
);

INSERT INTO envios
(orden_id, direccion_id, transportista, numero_seguimiento, estado, fecha_envio)
VALUES
(1, 1, 'Chilexpress', 'TRK-ENV-001', 'PREPARANDO', '2026-05-10 11:00:00'),
(2, 3, 'Bluexpress',  'TRK-ENV-002', 'EN_CAMINO',  '2026-05-11 13:15:00'),
(3, 4, 'Starken',     'TRK-ENV-003', 'ENTREGADO',  '2026-05-12 16:30:00'),
(4, 6, 'Chilexpress', 'TRK-ENV-004', 'ENTREGADO',  '2026-05-13 10:05:00'),
(5, 7, 'Bluexpress',  'TRK-ENV-005', 'CANCELADO',  '2026-05-14 19:00:00');