-- =====================================================================
-- LogiTrack S.A. - Datos iniciales (almacén de consolas y videojuegos)
-- Se ejecuta en cada arranque (spring.sql.init.mode=always), pero cada INSERT
-- solo se aplica si la tabla datos_semilla esta vacia: los datos se cargan UNA vez
-- y no reaparecen si luego se eliminan desde la API.
--
-- Usuarios de prueba (contraseñas guardadas con BCrypt):
--   admin@logitrack.com            Admin2026*      ADMIN     ACTIVO
--   carlos.ramirez@logitrack.com   Empleado2026*   EMPLEADO  ACTIVO    Bodega Central Bucaramanga
--   daniela.perez@logitrack.com    Empleado2026*   EMPLEADO  ACTIVO    Bodega Floridablanca
--   valentina.rios@logitrack.com   Empleado2026*   EMPLEADO  ACTIVO    Bodega Medellín
--   andres.morales@logitrack.com   Empleado2026*   EMPLEADO  ACTIVO    Bodega Bogotá Norte
--   sofia.herrera@logitrack.com    Empleado2026*   EMPLEADO  PENDIENTE (login: en aprobación)
--   julian.castro@logitrack.com    Empleado2026*   EMPLEADO  INACTIVO  (login: desvinculado)
-- =====================================================================

-- Departamentos (sedes)
INSERT INTO departamento (id, nombre) SELECT 1, 'Santander' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO departamento (id, nombre) SELECT 2, 'Antioquia' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO departamento (id, nombre) SELECT 3, 'Cundinamarca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO departamento (id, nombre) SELECT 4, 'Valle del Cauca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Ciudades
INSERT INTO ciudad (id, nombre, departamento_id) SELECT 1, 'Bucaramanga', 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO ciudad (id, nombre, departamento_id) SELECT 2, 'Floridablanca', 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO ciudad (id, nombre, departamento_id) SELECT 3, 'Medellín', 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO ciudad (id, nombre, departamento_id) SELECT 4, 'Bogotá', 3 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO ciudad (id, nombre, departamento_id) SELECT 5, 'Cali', 4 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Categorías
INSERT INTO categoria (id, nombre, descripcion) SELECT 1, 'Consolas', 'Consolas de sobremesa y portátiles' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO categoria (id, nombre, descripcion) SELECT 2, 'Videojuegos', 'Juegos físicos para cada plataforma' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO categoria (id, nombre, descripcion) SELECT 3, 'Controles', 'Controles y mandos originales' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO categoria (id, nombre, descripcion) SELECT 4, 'Accesorios', 'Audífonos, bases de carga y otros accesorios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Bodegas (el encargado se asigna después de crear los usuarios)
INSERT INTO bodega (id, nombre, direccion, capacidad, ciudad_id, encargado_id) SELECT 1, 'Bodega Central Bucaramanga', 'Calle 45 # 27-30, Centro', 3000, 1, NULL FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega (id, nombre, direccion, capacidad, ciudad_id, encargado_id) SELECT 2, 'Bodega Floridablanca', 'Carrera 8 # 4-15, Cañaveral', 1500, 2, NULL FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega (id, nombre, direccion, capacidad, ciudad_id, encargado_id) SELECT 3, 'Bodega Medellín', 'Carrera 43A # 1-50, El Poblado', 2500, 3, NULL FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega (id, nombre, direccion, capacidad, ciudad_id, encargado_id) SELECT 4, 'Bodega Bogotá Norte', 'Autopista Norte # 127-40', 4000, 4, NULL FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega (id, nombre, direccion, capacidad, ciudad_id, encargado_id) SELECT 5, 'Bodega Cali', 'Avenida 6N # 23-10, Granada', 1200, 5, NULL FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Usuarios
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 1, 'Administrador', 'LogiTrack', 'Sede principal Bucaramanga', 'ADMIN', 'admin@logitrack.com', '$2a$10$sg99p1ug73QoknM9/.2/aejZC0Wlc4rgjFBcij7G0AX5yun4Gn9AS', 'ACTIVO', NULL, '2026-06-01 08:00:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 2, 'Carlos', 'Ramírez', 'Calle 36 # 22-10, Bucaramanga', 'EMPLEADO', 'carlos.ramirez@logitrack.com', '$2a$10$hQjk3Ec0Fpv0qOj9ak6cW.Se8mxyCIi4vKJ/hKqTzkN3XT3iJw8Ny', 'ACTIVO', 1, '2026-06-15 09:30:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 3, 'Valentina', 'Ríos', 'Calle 10 # 40-20, Medellín', 'EMPLEADO', 'valentina.rios@logitrack.com', '$2a$10$hQjk3Ec0Fpv0qOj9ak6cW.Se8mxyCIi4vKJ/hKqTzkN3XT3iJw8Ny', 'ACTIVO', 3, '2026-06-20 10:00:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 4, 'Andrés', 'Morales', 'Calle 140 # 15-30, Bogotá', 'EMPLEADO', 'andres.morales@logitrack.com', '$2a$10$hQjk3Ec0Fpv0qOj9ak6cW.Se8mxyCIi4vKJ/hKqTzkN3XT3iJw8Ny', 'ACTIVO', 4, '2026-07-01 08:45:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 5, 'Sofía', 'Herrera', 'Carrera 27 # 48-12, Bucaramanga', 'EMPLEADO', 'sofia.herrera@logitrack.com', '$2a$10$hQjk3Ec0Fpv0qOj9ak6cW.Se8mxyCIi4vKJ/hKqTzkN3XT3iJw8Ny', 'PENDIENTE', NULL, '2026-12-02 16:20:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 6, 'Julián', 'Castro', 'Calle 5 # 9-30, Floridablanca', 'EMPLEADO', 'julian.castro@logitrack.com', '$2a$10$hQjk3Ec0Fpv0qOj9ak6cW.Se8mxyCIi4vKJ/hKqTzkN3XT3iJw8Ny', 'INACTIVO', 2, '2026-06-18 11:00:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO usuario (id, nombre, apellido, direccion, rol, correo, contrasena, estado, bodega_id, fecha_registro) SELECT 7, 'Daniela', 'Pérez', 'Carrera 12 # 6-44, Floridablanca', 'EMPLEADO', 'daniela.perez@logitrack.com', '$2a$10$hQjk3Ec0Fpv0qOj9ak6cW.Se8mxyCIi4vKJ/hKqTzkN3XT3iJw8Ny', 'ACTIVO', 2, '2026-09-05 08:15:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Encargado de cada bodega
UPDATE bodega SET encargado_id = 2 WHERE id = 1 AND NOT EXISTS (SELECT 1 FROM datos_semilla);
UPDATE bodega SET encargado_id = 7 WHERE id = 2 AND NOT EXISTS (SELECT 1 FROM datos_semilla);
UPDATE bodega SET encargado_id = 3 WHERE id = 3 AND NOT EXISTS (SELECT 1 FROM datos_semilla);
UPDATE bodega SET encargado_id = 4 WHERE id = 4 AND NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Productos (cada producto existe una sola vez)
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 1, 'PS5-SLIM-1TB', 'PlayStation 5 Slim 1TB', 'Consola Sony edición Slim con lector de discos', 'PLAYSTATION', 2899000, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 2, 'PS5-PRO-2TB', 'PlayStation 5 Pro 2TB', 'Consola Sony de alto rendimiento', 'PLAYSTATION', 3999000, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 3, 'SWITCH-OLED', 'Nintendo Switch OLED', 'Consola híbrida con pantalla OLED de 7 pulgadas', 'NINTENDO', 1599000, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 4, 'SWITCH-2', 'Nintendo Switch 2', 'Nueva generación de la consola híbrida de Nintendo', 'NINTENDO', 2499000, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 5, 'XBOX-SERIES-X', 'Xbox Series X 1TB', 'Consola Microsoft 4K con lector de discos', 'XBOX', 2799000, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 6, 'XBOX-SERIES-S', 'Xbox Series S 512GB', 'Consola Microsoft digital compacta', 'XBOX', 1699000, 1 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 7, 'JUEGO-SPIDERMAN2', 'Marvel''s Spider-Man 2', 'Videojuego de acción para PS5', 'PLAYSTATION', 289000, 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 8, 'JUEGO-ZELDA-TOTK', 'Zelda: Tears of the Kingdom', 'Aventura para Nintendo Switch', 'NINTENDO', 299000, 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 9, 'JUEGO-MARIOKART-W', 'Mario Kart World', 'Carreras para Nintendo Switch 2', 'NINTENDO', 349000, 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 10, 'JUEGO-HALO-INF', 'Halo Infinite', 'Disparos en primera persona para Xbox', 'XBOX', 199000, 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 11, 'JUEGO-FC26', 'EA Sports FC 26', 'Fútbol para todas las plataformas', 'MULTIPLATAFORMA', 279000, 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 12, 'CTRL-DUALSENSE', 'Control DualSense', 'Control inalámbrico oficial de PS5', 'PLAYSTATION', 349000, 3 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 13, 'CTRL-PRO-SWITCH', 'Control Pro Nintendo Switch', 'Control profesional inalámbrico', 'NINTENDO', 299000, 3 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 14, 'CTRL-XBOX', 'Control inalámbrico Xbox', 'Control oficial Xbox Series', 'XBOX', 289000, 3 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 15, 'ACC-PULSE3D', 'Audífonos Pulse 3D', 'Audífonos inalámbricos con audio 3D', 'PLAYSTATION', 459000, 4 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO producto (id, sku, nombre, descripcion, plataforma, precio, categoria_id) SELECT 16, 'ACC-BASE-CARGA', 'Base de carga doble', 'Carga dos controles al mismo tiempo', 'MULTIPLATAFORMA', 129000, 4 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Movimientos (historial de julio a diciembre de 2026)
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 1, '2026-07-03 09:00:00', 'ENTRADA', 1, NULL, 1, 'Compra inicial proveedor Sony y Nintendo' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 2, '2026-07-03 11:30:00', 'ENTRADA', 1, NULL, 1, 'Compra inicial proveedor Microsoft y accesorios' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 3, '2026-07-08 10:15:00', 'ENTRADA', 1, NULL, 4, 'Apertura Bodega Bogotá Norte' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 4, '2026-07-15 14:00:00', 'ENTRADA', 1, NULL, 3, 'Apertura Bodega Medellín' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 5, '2026-08-02 09:40:00', 'ENTRADA', 1, NULL, 2, 'Apertura Bodega Floridablanca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 6, '2026-08-10 16:20:00', 'ENTRADA', 1, NULL, 5, 'Apertura Bodega Cali' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 7, '2026-08-20 15:10:00', 'SALIDA', 2, 1, NULL, 'Ventas tienda Cabecera' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 8, '2026-08-28 12:00:00', 'SALIDA', 4, 4, NULL, 'Ventas tienda Unicentro Bogotá' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 9, '2026-09-05 10:30:00', 'TRANSFERENCIA', 4, 4, 3, 'Reabastecer Medellín con PS5 Pro' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 10, '2026-09-12 17:45:00', 'SALIDA', 3, 3, NULL, 'Ventas tienda El Tesoro' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 11, '2026-09-19 11:00:00', 'SALIDA', 7, 2, NULL, 'Ventas tienda Floridablanca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 12, '2026-09-25 09:20:00', 'TRANSFERENCIA', 2, 1, 2, 'Reabastecer Floridablanca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 13, '2026-10-03 14:35:00', 'SALIDA', 2, 1, NULL, 'Ventas tienda Cabecera' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 14, '2026-10-11 16:50:00', 'SALIDA', 4, 4, NULL, 'Ventas temporada Halloween' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 15, '2026-10-18 10:05:00', 'TRANSFERENCIA', 4, 4, 5, 'Envío a Cali' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 16, '2026-10-24 13:15:00', 'SALIDA', 3, 3, NULL, 'Ventas tienda Santafé Medellín' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 17, '2026-10-30 18:00:00', 'SALIDA', 1, 5, NULL, 'Ventas tienda Chipichape' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 18, '2026-11-06 09:45:00', 'SALIDA', 2, 1, NULL, 'Ventas Black Friday anticipado' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 19, '2026-11-14 15:30:00', 'SALIDA', 4, 4, NULL, 'Ventas Black Friday' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 20, '2026-11-20 11:20:00', 'TRANSFERENCIA', 2, 1, 3, 'Apoyo a Medellín por alta demanda' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 21, '2026-11-27 17:10:00', 'SALIDA', 3, 3, NULL, 'Ventas Black Friday Medellín' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 22, '2026-11-28 12:40:00', 'SALIDA', 7, 2, NULL, 'Ventas Black Friday Floridablanca' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 23, '2026-12-01 10:00:00', 'SALIDA', 2, 1, NULL, 'Ventas temporada navideña' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 24, '2026-12-02 16:25:00', 'TRANSFERENCIA', 4, 4, 1, 'Reabastecer Bucaramanga para Navidad' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 25, '2026-12-03 14:50:00', 'SALIDA', 4, 4, NULL, 'Ventas temporada navideña Bogotá' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) SELECT 26, '2026-12-04 08:30:00', 'ENTRADA', 1, NULL, 1, 'Compra para temporada navideña' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Detalle de cada movimiento
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 1, 1, 1, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 2, 1, 2, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 3, 1, 3, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 4, 1, 4, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 5, 1, 7, 120 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 6, 1, 8, 90 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 7, 1, 12, 80 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 8, 2, 5, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 9, 2, 6, 55 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 10, 2, 10, 70 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 11, 2, 11, 150 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 12, 2, 14, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 13, 2, 15, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 14, 2, 16, 90 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 15, 2, 9, 80 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 16, 2, 13, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 17, 3, 1, 90 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 18, 3, 2, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 19, 3, 3, 70 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 20, 3, 4, 55 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 21, 3, 5, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 22, 3, 6, 70 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 23, 3, 7, 140 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 24, 3, 8, 110 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 25, 3, 9, 100 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 26, 3, 11, 200 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 27, 3, 12, 120 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 28, 3, 14, 80 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 29, 3, 15, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 30, 4, 1, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 31, 4, 3, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 32, 4, 4, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 33, 4, 5, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 34, 4, 6, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 35, 4, 7, 80 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 36, 4, 8, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 37, 4, 11, 120 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 38, 4, 12, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 39, 4, 13, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 40, 4, 16, 70 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 41, 5, 1, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 42, 5, 3, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 43, 5, 6, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 44, 5, 7, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 45, 5, 9, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 46, 5, 11, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 47, 5, 12, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 48, 5, 16, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 49, 6, 1, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 50, 6, 3, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 51, 6, 11, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 52, 6, 12, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 53, 6, 16, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 54, 7, 1, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 55, 7, 7, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 56, 7, 11, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 57, 7, 12, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 58, 8, 1, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 59, 8, 5, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 60, 8, 11, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 61, 8, 7, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 62, 9, 2, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 63, 9, 9, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 64, 9, 14, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 65, 10, 1, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 66, 10, 3, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 67, 10, 8, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 68, 10, 11, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 69, 11, 7, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 70, 11, 11, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 71, 11, 16, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 72, 12, 10, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 73, 12, 14, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 74, 12, 15, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 75, 13, 3, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 76, 13, 4, 14 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 77, 13, 9, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 78, 13, 13, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 79, 14, 4, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 80, 14, 6, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 81, 14, 8, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 82, 14, 12, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 83, 14, 15, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 84, 15, 5, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 85, 15, 7, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 86, 15, 8, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 87, 16, 4, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 88, 16, 6, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 89, 16, 12, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 90, 16, 16, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 91, 17, 1, 9 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 92, 17, 11, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 93, 17, 7, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 94, 18, 1, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 95, 18, 2, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 96, 18, 5, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 97, 18, 6, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 98, 18, 7, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 99, 18, 11, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 100, 19, 1, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 101, 19, 2, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 102, 19, 3, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 103, 19, 5, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 104, 19, 9, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 105, 19, 11, 80 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 106, 19, 14, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 107, 20, 10, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 108, 20, 15, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 109, 20, 13, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 110, 21, 1, 28 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 111, 21, 2, 8 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 112, 21, 3, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 113, 21, 5, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 114, 21, 7, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 115, 21, 11, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 116, 22, 1, 14 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 117, 22, 3, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 118, 22, 6, 16 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 119, 22, 9, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 120, 22, 12, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 121, 23, 3, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 122, 23, 4, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 123, 23, 8, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 124, 23, 12, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 125, 23, 16, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 126, 24, 1, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 127, 24, 11, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 128, 24, 12, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 129, 25, 4, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 130, 25, 6, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 131, 25, 7, 60 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 132, 25, 8, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 133, 25, 12, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 134, 26, 2, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 135, 26, 4, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO movimiento_detalle (id, movimiento_id, producto_id, cantidad) SELECT 136, 26, 9, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Inventario por bodega: es el resultado exacto de aplicar todos los movimientos anteriores
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 1, 43 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 2, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 3, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 4, 38 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 5, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 6, 33 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 7, 55 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 8, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 9, 90 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 10, 35 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 11, 110 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 12, 55 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 13, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 14, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 15, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 1, 16, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 1, 6 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 3, 7 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 6, 4 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 7, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 9, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 10, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 11, 38 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 12, 8 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 14, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 15, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 2, 16, 28 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 1, 7 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 2, 2 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 3, 8 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 4, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 5, 13 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 6, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 7, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 8, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 9, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 10, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 11, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 12, 38 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 13, 50 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 14, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 15, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 3, 16, 45 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 1, 22 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 2, 8 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 3, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 4, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 5, 18 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 6, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 7, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 8, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 9, 30 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 11, 40 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 12, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 14, 25 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 4, 15, 32 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 1, 6 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 3, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 5, 12 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 7, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 8, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 11, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 12, 15 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
INSERT INTO bodega_producto (bodega_id, producto_id, cantidad) SELECT 5, 16, 20 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);

-- Marca: los datos iniciales ya se cargaron
INSERT INTO datos_semilla (id, cargado_en) SELECT 1, NOW() FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM datos_semilla);
