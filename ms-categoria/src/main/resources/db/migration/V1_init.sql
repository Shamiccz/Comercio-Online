CREATE TABLE categorias (
    id integer not null AUTO_INCREMENT,
    nombre VARCHAR(50),
    descripcion VARCHAR(255),
    PRIMARY KEY (id)
);

INSERT INTO categorias (nombre, descripcion) VALUES
('Tecnologia', 'Productos tecnologicos y accesorios'),
('Hogar', 'Articulos para el hogar'),
('Deportes', 'Implementos y ropa deportiva'),
('Libros', 'Libros fisicos y material de lectura');