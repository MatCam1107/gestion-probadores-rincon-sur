-- =========================================================================
-- Datos Iniciales de Prueba - Tienda Departamental Rincón Sur
-- Ejecutado automáticamente por Spring Boot al arrancar
-- =========================================================================

-- Cuentas de prueba (clave: 12345678)
INSERT IGNORE INTO usuarios (id, nombre, email, contrasena, rol, sucursales, activo) VALUES
(1, 'Admin Rincón Sur', 'admin@rinconsur.cl', '12345678', 'ADMINISTRADOR', 'Plaza Norte|Mall Vespucio|Mall Tobalaba|Costanera Center', true),
(2, 'Ana Rojas', 'ana.rojas@rinconsur.cl', '12345678', 'COLABORADOR', 'Plaza Norte', true),
(3, 'Carlos Pérez', 'carlos.perez@rinconsur.cl', '12345678', 'COLABORADOR', 'Plaza Norte|Mall Vespucio|Mall Tobalaba', true);

-- Probadores de Plaza Norte (6 probadores)
INSERT IGNORE INTO probadores (id, sucursal, numero, estado, hora_inicio, cantidad_prendas, motivo_clausura, rut_cliente) VALUES
(1, 'Plaza Norte', 1, 'LIBRE', NULL, 0, NULL, NULL),
(2, 'Plaza Norte', 2, 'LIBRE', NULL, 0, NULL, NULL),
(3, 'Plaza Norte', 3, 'LIBRE', NULL, 0, NULL, NULL),
(4, 'Plaza Norte', 4, 'LIBRE', NULL, 0, NULL, NULL),
(5, 'Plaza Norte', 5, 'LIBRE', NULL, 0, NULL, NULL),
(6, 'Plaza Norte', 6, 'LIBRE', NULL, 0, NULL, NULL);

-- Probadores de Mall Vespucio (5 probadores)
INSERT IGNORE INTO probadores (id, sucursal, numero, estado, hora_inicio, cantidad_prendas, motivo_clausura, rut_cliente) VALUES
(7, 'Mall Vespucio', 1, 'LIBRE', NULL, 0, NULL, NULL),
(8, 'Mall Vespucio', 2, 'LIBRE', NULL, 0, NULL, NULL),
(9, 'Mall Vespucio', 3, 'LIBRE', NULL, 0, NULL, NULL),
(10, 'Mall Vespucio', 4, 'LIBRE', NULL, 0, NULL, NULL),
(11, 'Mall Vespucio', 5, 'LIBRE', NULL, 0, NULL, NULL);

-- Probadores de Mall Tobalaba (4 probadores)
INSERT IGNORE INTO probadores (id, sucursal, numero, estado, hora_inicio, cantidad_prendas, motivo_clausura, rut_cliente) VALUES
(12, 'Mall Tobalaba', 1, 'LIBRE', NULL, 0, NULL, NULL),
(13, 'Mall Tobalaba', 2, 'LIBRE', NULL, 0, NULL, NULL),
(14, 'Mall Tobalaba', 3, 'LIBRE', NULL, 0, NULL, NULL),
(15, 'Mall Tobalaba', 4, 'LIBRE', NULL, 0, NULL, NULL);

-- Probadores de Costanera Center (6 probadores)
INSERT IGNORE INTO probadores (id, sucursal, numero, estado, hora_inicio, cantidad_prendas, motivo_clausura, rut_cliente) VALUES
(16, 'Costanera Center', 1, 'LIBRE', NULL, 0, NULL, NULL),
(17, 'Costanera Center', 2, 'LIBRE', NULL, 0, NULL, NULL),
(18, 'Costanera Center', 3, 'LIBRE', NULL, 0, NULL, NULL),
(19, 'Costanera Center', 4, 'LIBRE', NULL, 0, NULL, NULL),
(20, 'Costanera Center', 5, 'LIBRE', NULL, 0, NULL, NULL),
(21, 'Costanera Center', 6, 'LIBRE', NULL, 0, NULL, NULL);
