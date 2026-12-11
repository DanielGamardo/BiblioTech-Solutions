DROP DATABASE IF EXISTS bibliotech;
CREATE DATABASE bibliotech;
USE bibliotech;

-- 1. Tabla de autores
CREATE TABLE autores (
    id_autor INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    nacionalidad VARCHAR(60) DEFAULT 'Desconocida'
);

-- 2. Tabla de libros
CREATE TABLE libros (
    id_libro INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    anio_publicacion SMALLINT NOT NULL CHECK (anio_publicacion > 0),
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    id_autor INT NOT NULL,
    FOREIGN KEY (id_autor) REFERENCES autores(id_autor)
);

-- 3. Tabla de usuarios
CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    fecha_registro DATE DEFAULT (CURRENT_DATE),
    fecha_nacimiento DATE NOT NULL
);

-- 4. Tabla de préstamos
CREATE TABLE prestamos (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    fecha_prestamo DATE DEFAULT (CURRENT_DATE),
    estado ENUM('Activo', 'Retornado', 'Retardado') DEFAULT 'Activo',
    id_usuario INT NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- 5. Tabla de detalles del préstamo
CREATE TABLE detalles_prestamo (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NOT NULL,
    id_libro INT NOT NULL,
    fecha_devolucion_prevista DATE NOT NULL,
    fecha_devolucion_real DATE,
    FOREIGN KEY (id_prestamo) REFERENCES prestamos(id_prestamo),
    FOREIGN KEY (id_libro) REFERENCES libros(id_libro),
    UNIQUE (id_prestamo, id_libro)
);

-- 6. Tabla de histórico de movimientos
CREATE TABLE historico_movimientos (
    id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_libro INT NOT NULL,
    tipo_movimiento ENUM('PRESTAMO', 'DEVOLUCION') NOT NULL,
    fecha_movimiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_libro) REFERENCES libros(id_libro)
);

-- ==========================================
-- TRIGGERS DE REGLAS DE NEGOCIO
-- ==========================================

DELIMITER //

CREATE TRIGGER comprobar_edad_usuario
BEFORE INSERT ON usuarios
FOR EACH ROW
BEGIN
    IF NEW.fecha_nacimiento > DATE_SUB(CURDATE(), INTERVAL 18 YEAR) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'El usuario debe tener al menos 18 años';
    END IF;
END //

CREATE TRIGGER comprobar_edad_usuario_update
BEFORE UPDATE ON usuarios
FOR EACH ROW
BEGIN
    IF NEW.fecha_nacimiento > DATE_SUB(CURDATE(), INTERVAL 18 YEAR) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'El usuario debe tener al menos 18 años';
    END IF;
END //

CREATE TRIGGER comprobar_fecha_devolucion_insert
BEFORE INSERT ON detalles_prestamo
FOR EACH ROW
BEGIN
    DECLARE fecha_inicio DATE;
    SELECT fecha_prestamo INTO fecha_inicio FROM prestamos WHERE id_prestamo = NEW.id_prestamo;
    IF NEW.fecha_devolucion_real IS NOT NULL AND NEW.fecha_devolucion_real < fecha_inicio THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'La fecha de devolucion no puede ser anterior al prestamo';
    END IF;
END //

CREATE TRIGGER comprobar_fecha_devolucion_update
BEFORE UPDATE ON detalles_prestamo
FOR EACH ROW
BEGIN
    DECLARE fecha_inicio DATE;
    SELECT fecha_prestamo INTO fecha_inicio FROM prestamos WHERE id_prestamo = NEW.id_prestamo;
    IF NEW.fecha_devolucion_real IS NOT NULL AND NEW.fecha_devolucion_real < fecha_inicio THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'La fecha de devolucion no puede ser anterior al prestamo';
    END IF;
END //

CREATE TRIGGER impedir_modificar_historico
BEFORE UPDATE ON historico_movimientos
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'No se permite modificar el historico de movimientos';
END //

CREATE TRIGGER impedir_eliminar_historico
BEFORE DELETE ON historico_movimientos
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'No se permite eliminar el historico de movimientos';
END //

CREATE TRIGGER comprobar_anio_libro_insert
BEFORE INSERT ON libros
FOR EACH ROW
BEGIN
    IF NEW.anio_publicacion > YEAR(CURDATE()) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'El año de publicación no puede ser futuro';
    END IF;
END //

CREATE TRIGGER comprobar_anio_libro_update
BEFORE UPDATE ON libros
FOR EACH ROW
BEGIN
    IF NEW.anio_publicacion > YEAR(CURDATE()) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'El año de publicación no puede ser futuro';
    END IF;
END //

-- ==========================================
-- PROCEDIMIENTO ALMACENADO
-- ==========================================

CREATE PROCEDURE obtener_libros_por_autor(IN p_nombre_autor VARCHAR(100))
BEGIN
    SELECT l.id_libro, l.titulo, l.isbn, l.anio_publicacion, l.disponible, a.nombre AS autor
    FROM libros l
    INNER JOIN autores a ON l.id_autor = a.id_autor
    WHERE a.nombre LIKE CONCAT('%', p_nombre_autor, '%');
END //

DELIMITER ;

-- ==========================================
-- DATOS INICIALES DE PRUEBA
-- ==========================================

INSERT INTO autores (nombre, nacionalidad) VALUES
('Gabriel García Márquez', 'Colombiana'),
('J. K. Rowling', 'Británica'),
('Miguel de Cervantes', 'Española');

INSERT INTO libros (titulo, isbn, anio_publicacion, id_autor) VALUES
('Cien años de soledad', '9780307474728', 1967, 1),
('Harry Potter y la piedra filosofal', '9788478884452', 1997, 2),
('Don Quijote de la Mancha', '9788420412146', 1605, 3);

INSERT INTO usuarios (nombre, email, fecha_nacimiento) VALUES
('Carlos Pérez', 'carlos@gmail.com', '2000-05-12'),
('Laura Gómez', 'laura@gmail.com', '1998-09-20'),
('David Sánchez', 'david@gmail.com', '2002-03-15');
