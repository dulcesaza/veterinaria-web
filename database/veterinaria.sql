-- =========================================================
-- Base de datos: veterinaria_db
-- Ejecutar completo en MySQL Workbench o phpMyAdmin.
-- OJO: borra la base si ya existe y la crea de nuevo.
-- =========================================================

DROP DATABASE IF EXISTS veterinaria_db;
CREATE DATABASE veterinaria_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE veterinaria_db;

-- ---------------------------------------------------------
-- Usuarios del sistema (2 roles: admin y cliente)
-- ---------------------------------------------------------
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    contrasena CHAR(32) NOT NULL,              -- hash MD5 (32 caracteres)
    rol ENUM('admin', 'cliente') NOT NULL DEFAULT 'cliente'
);

-- ---------------------------------------------------------
-- Mascotas: cada cliente puede tener varias (uno a muchos)
-- ---------------------------------------------------------
CREATE TABLE mascotas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    especie VARCHAR(30) NOT NULL,
    raza VARCHAR(50),
    fecha_nacimiento DATE,
    foto VARCHAR(255),
    usuario_id INT NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- ---------------------------------------------------------
-- Servicios que ofrece la veterinaria
-- ---------------------------------------------------------
CREATE TABLE servicios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    foto VARCHAR(255)
);

-- ---------------------------------------------------------
-- Citas: una mascota recibe un servicio en una fecha y hora
-- ---------------------------------------------------------
CREATE TABLE citas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado ENUM('pendiente', 'confirmada', 'cancelada', 'atendida') NOT NULL DEFAULT 'pendiente',
    notas TEXT,
    mascota_id INT NOT NULL,
    servicio_id INT NOT NULL,
    FOREIGN KEY (mascota_id) REFERENCES mascotas(id) ON DELETE CASCADE,
    FOREIGN KEY (servicio_id) REFERENCES servicios(id)
);

-- =========================================================
-- Datos de prueba
-- =========================================================

-- Contraseñas: admin -> "admin"   |   clientes -> "1234"
INSERT INTO usuarios (nombre, correo, contrasena, rol) VALUES
('Admin',          'admin@veterinaria.com', MD5('admin'), 'admin'),
('Juan Pérez',     'juan@gmail.com',        MD5('1234'),  'cliente'),
('María López',    'maria@gmail.com',       MD5('1234'),  'cliente');

INSERT INTO mascotas (nombre, especie, raza, fecha_nacimiento, usuario_id) VALUES
('Firulais', 'Perro', 'Labrador', '2021-05-10', 2),
('Michi',    'Gato',  'Siamés',   '2022-08-15', 2),
('Rocky',    'Perro', 'Chihuahua','2020-01-20', 3);

INSERT INTO servicios (nombre, precio) VALUES
('Consulta general', 250.00),
('Vacunación',       180.00),
('Baño y corte',     300.00),
('Desparasitación',  150.00);

INSERT INTO citas (fecha, hora, estado, mascota_id, servicio_id) VALUES
('2026-12-10', '10:00', 'confirmada', 1, 1),
('2026-12-10', '12:30', 'pendiente',  2, 2),
('2026-12-12', '09:00', 'pendiente',  3, 3);
