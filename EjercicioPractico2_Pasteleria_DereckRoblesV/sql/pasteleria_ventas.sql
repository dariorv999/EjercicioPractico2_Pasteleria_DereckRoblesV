-- =====================================
-- 1) USUARIO Y BASE DE DATOS
-- =====================================
DROP USER IF EXISTS 'usuario_caso_practico_02'@'localhost';
CREATE USER 'usuario_caso_practico_02'@'localhost' IDENTIFIED BY '123456';
DROP DATABASE IF EXISTS pasteleria_ventas;
CREATE DATABASE pasteleria_ventas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON pasteleria_ventas.* TO 'usuario_caso_practico_02'@'localhost';
FLUSH PRIVILEGES;
USE pasteleria_ventas;

-- =====================================
-- 2) TABLAS
-- =====================================
CREATE TABLE categoria_postre (
  id_categoria INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL UNIQUE,
  descripcion VARCHAR(150),
  activo TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE postre (
  id_postre INT AUTO_INCREMENT PRIMARY KEY,
  id_categoria INT NOT NULL,
  nombre VARCHAR(60) NOT NULL,
  descripcion VARCHAR(200),
  precio DECIMAL(10,2) NOT NULL,
  existencias INT NOT NULL DEFAULT 0,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  FOREIGN KEY (id_categoria) REFERENCES categoria_postre(id_categoria)
);

CREATE TABLE rol (
  id_rol INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(25) NOT NULL UNIQUE
);

CREATE TABLE ruta (
  id_ruta INT AUTO_INCREMENT PRIMARY KEY,
  ruta VARCHAR(120) NOT NULL UNIQUE,
  requiere_rol TINYINT(1) NOT NULL DEFAULT 0,
  id_rol INT NULL,
  FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
);

CREATE TABLE usuario (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nombre VARCHAR(40) NOT NULL,
  apellidos VARCHAR(60) NOT NULL,
  correo VARCHAR(75) NOT NULL UNIQUE,
  activo TINYINT(1) NOT NULL DEFAULT 0,
  token_activacion VARCHAR(64)
);

CREATE TABLE usuario_rol (
  id_usuario INT NOT NULL,
  id_rol INT NOT NULL,
  PRIMARY KEY (id_usuario, id_rol),
  FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario),
  FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
);

CREATE TABLE pedido (
  id_pedido INT AUTO_INCREMENT PRIMARY KEY,
  id_usuario INT NOT NULL,
  fecha DATETIME NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL,
  impuesto DECIMAL(12,2) NOT NULL,
  envio DECIMAL(12,2) NOT NULL,
  total DECIMAL(12,2) NOT NULL,
  estado ENUM('Activo','Pagado','Anulado') NOT NULL DEFAULT 'Activo',
  FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE detalle_pedido (
  id_detalle INT AUTO_INCREMENT PRIMARY KEY,
  id_pedido INT NOT NULL,
  id_postre INT NOT NULL,
  precio_historico DECIMAL(10,2) NOT NULL,
  cantidad INT NOT NULL,
  FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido),
  FOREIGN KEY (id_postre) REFERENCES postre(id_postre)
);

CREATE TABLE parametro (
  id_parametro INT AUTO_INCREMENT PRIMARY KEY,
  clave VARCHAR(40) NOT NULL UNIQUE,
  valor VARCHAR(60) NOT NULL,
  descripcion VARCHAR(120)
);

-- =====================================
-- 3) DATOS DE PRUEBA
-- =====================================
INSERT INTO categoria_postre (nombre, descripcion) VALUES
 ('Tortas','Tortas para celebraciones'),
 ('Galletas','Galletas y brownies'),
 ('Tartas','Tartas y cheesecakes');

INSERT INTO postre (id_categoria, nombre, descripcion, precio, existencias) VALUES
 (1,'Torta de chocolate','Bizcocho húmedo con ganache',12500,6),
 (1,'Torta tres leches','Clásica con crema batida',11000,5),
 (1,'Torta de zanahoria','Con frosting de queso crema',10500,4),
 (2,'Caja de brownies','Caja de 6 unidades',6500,15),
 (2,'Galletas de avena','Docena',4200,20),
 (2,'Alfajores','Caja de 8 unidades',5200,12),
 (3,'Cheesecake de fresa','Porción familiar',9800,7),
 (3,'Tarta de limón','Con merengue',8900,8);

INSERT INTO rol (nombre) VALUES ('ADMIN'),('CLIENTE');

-- Rutas públicas (requiere_rol = 0, sin rol)
INSERT INTO ruta (ruta, requiere_rol, id_rol) VALUES
 ('/', 0, NULL),
 ('/index', 0, NULL),
 ('/error', 0, NULL),
 ('/css/**', 0, NULL),
 ('/js/**', 0, NULL),
 ('/img/**', 0, NULL),
 ('/webjars/**', 0, NULL),
 ('/login', 0, NULL),
 ('/acceso_denegado', 0, NULL),
 ('/registro/**', 0, NULL),
 ('/postres/catalogo', 0, NULL),
 ('/consultas/postres', 0, NULL);

-- Rutas que requieren rol (requiere_rol = 1)
INSERT INTO ruta (ruta, requiere_rol, id_rol) VALUES
 ('/carrito/**', 1, (SELECT id_rol FROM rol WHERE nombre = 'CLIENTE')),
 ('/pedidos/**', 1, (SELECT id_rol FROM rol WHERE nombre = 'CLIENTE')),
 ('/postres/**', 1, (SELECT id_rol FROM rol WHERE nombre = 'ADMIN')),
 ('/categorias/**', 1, (SELECT id_rol FROM rol WHERE nombre = 'ADMIN')),
 ('/usuarios/**', 1, (SELECT id_rol FROM rol WHERE nombre = 'ADMIN')),
 ('/parametros/**', 1, (SELECT id_rol FROM rol WHERE nombre = 'ADMIN')),
 ('/consultas/reporte', 1, (SELECT id_rol FROM rol WHERE nombre = 'ADMIN'));

INSERT INTO usuario (username, password, nombre, apellidos, correo, activo) VALUES
 ('admin','$2a$10$n8sjiMx4SRZUkcCWkrbhhegdzTNVeLbYWmAwcQ6n4Cz.9QoBdOdca','Ana','Administradora','admin@dulceantojo.test',1),
 ('cliente','$2a$10$eIuaRQXAEPZJZb/ceysr6Oi81uBTC8gkO.KHmo584b2yELcSffgtK','Carlos','Cliente','cliente@dulceantojo.test',1);

INSERT INTO usuario_rol (id_usuario, id_rol) VALUES (1,1),(2,2);

INSERT INTO parametro (clave, valor, descripcion) VALUES
 ('IVA_PORCENTAJE','13','Porcentaje de impuesto sobre ventas'),
 ('COSTO_ENVIO','1500','Costo fijo de envío en colones');

-- Fin del Script