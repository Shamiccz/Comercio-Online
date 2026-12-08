CREATE TABLE clientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    telefono VARCHAR(30) NOT NULL UNIQUE,
    direccion VARCHAR(255) NOT NULL,

);

INSERT INTO clientes (nombre, apellido, correo, telefono, direccion) VALUES
('Agustin', 'Figueroa', 'agustin.figueroa@mail.com', '+56911111111', 'Av. Concha y Toro 123, Puente Alto'),
('Camila', 'Rojas', 'camila.rojas@mail.com', '+56911111112', 'Las Torres 456, Puente Alto'),
('Diego', 'Morales', 'diego.morales@mail.com', '+56911111113', 'Av. La Florida 789, La Florida'),
('Fernanda', 'Soto', 'fernanda.soto@mail.com', '+56911111114', 'Los Carrera 321, Maipu'),
('Javiera', 'Munoz', 'javiera.munoz@mail.com', '+56911111115', 'Gran Avenida 654, San Miguel'),
('Matias', 'Perez', 'matias.perez@mail.com', '+56911111116', 'Providencia 777, Providencia'),
('Valentina', 'Araya', 'valentina.araya@mail.com', '+56911111117', 'Vicuña Mackenna 888, Nunoa'),
('Benjamin', 'Contreras', 'benjamin.contreras@mail.com', '+56911111118', 'Independencia 159, Independencia'),
('Sofia', 'Henriquez', 'sofia.henriquez@mail.com', '+56911111119', 'Apoquindo 951, Las Condes'),
('Tomas', 'Castillo', 'tomas.castillo@mail.com', '+56911111120', 'Recoleta 753, Recoleta');
