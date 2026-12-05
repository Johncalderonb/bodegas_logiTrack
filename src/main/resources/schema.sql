-- =====================================================================
-- LogiTrack S.A. - Esquema de base de datos (MySQL 8)
-- Se ejecuta en cada arranque. CREATE TABLE IF NOT EXISTS: crea las tablas
-- solo la primera vez y nunca borra datos. Hibernate valida que las
-- entidades coincidan con este esquema (spring.jpa.hibernate.ddl-auto=validate).
-- =====================================================================

-- bodega y usuario se referencian entre si (encargado / bodega asignada):
-- se desactiva la verificacion de llaves foraneas mientras se crean las tablas
SET FOREIGN_KEY_CHECKS = 0;

-- Sedes: departamento -> ciudad
CREATE TABLE IF NOT EXISTS departamento (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(60) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_departamento_nombre UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS ciudad (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(60) NOT NULL,
    departamento_id BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_ciudad_nombre_departamento UNIQUE (nombre, departamento_id),
    CONSTRAINT fk_ciudad_departamento FOREIGN KEY (departamento_id) REFERENCES departamento (id)
);

CREATE TABLE IF NOT EXISTS categoria (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(200),
    PRIMARY KEY (id),
    CONSTRAINT uk_categoria_nombre UNIQUE (nombre)
);

-- Usuarios: la contrasena se guarda con BCrypt. Estado PENDIENTE hasta que el ADMIN lo acepte
CREATE TABLE IF NOT EXISTS usuario (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(50)  NOT NULL,
    apellido       VARCHAR(50)  NOT NULL,
    direccion      VARCHAR(100),
    rol            VARCHAR(20)  NOT NULL,
    correo         VARCHAR(100) NOT NULL,
    contrasena     VARCHAR(255) NOT NULL,
    estado         VARCHAR(20)  NOT NULL,
    bodega_id      BIGINT,
    fecha_registro DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMIN', 'EMPLEADO')),
    CONSTRAINT ck_usuario_estado CHECK (estado IN ('PENDIENTE', 'ACTIVO', 'INACTIVO')),
    CONSTRAINT fk_usuario_bodega FOREIGN KEY (bodega_id) REFERENCES bodega (id)
);

CREATE TABLE IF NOT EXISTS bodega (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(80)  NOT NULL,
    direccion    VARCHAR(120) NOT NULL,
    capacidad    INT          NOT NULL,
    ciudad_id    BIGINT       NOT NULL,
    encargado_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_bodega_nombre UNIQUE (nombre),
    CONSTRAINT ck_bodega_capacidad CHECK (capacidad > 0),
    CONSTRAINT fk_bodega_ciudad FOREIGN KEY (ciudad_id) REFERENCES ciudad (id),
    CONSTRAINT fk_bodega_encargado FOREIGN KEY (encargado_id) REFERENCES usuario (id)
);

-- Producto: se crea una sola vez (SKU unico). Su stock total se calcula sumando bodega_producto
CREATE TABLE IF NOT EXISTS producto (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    sku          VARCHAR(30)    NOT NULL,
    nombre       VARCHAR(100)   NOT NULL,
    descripcion  VARCHAR(250),
    plataforma   VARCHAR(20)    NOT NULL,
    precio       DECIMAL(12, 2) NOT NULL,
    categoria_id BIGINT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_producto_sku UNIQUE (sku),
    CONSTRAINT ck_producto_plataforma CHECK (plataforma IN ('PLAYSTATION', 'NINTENDO', 'XBOX', 'MULTIPLATAFORMA')),
    CONSTRAINT ck_producto_precio CHECK (precio > 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

-- Tabla intermedia: cuantas unidades de cada producto hay en cada bodega
CREATE TABLE IF NOT EXISTS bodega_producto (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    bodega_id   BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad    INT    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_bodega_producto UNIQUE (bodega_id, producto_id),
    CONSTRAINT ck_bodega_producto_cantidad CHECK (cantidad >= 0),
    CONSTRAINT fk_bodega_producto_bodega FOREIGN KEY (bodega_id) REFERENCES bodega (id),
    CONSTRAINT fk_bodega_producto_producto FOREIGN KEY (producto_id) REFERENCES producto (id)
);

-- Movimientos: ENTRADA (solo destino), SALIDA (solo origen), TRANSFERENCIA (origen y destino)
CREATE TABLE IF NOT EXISTS movimiento (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    fecha             DATETIME(6)  NOT NULL,
    tipo              VARCHAR(20)  NOT NULL,
    usuario_id        BIGINT       NOT NULL,
    bodega_origen_id  BIGINT,
    bodega_destino_id BIGINT,
    observacion       VARCHAR(250),
    PRIMARY KEY (id),
    INDEX idx_movimiento_fecha (fecha),
    CONSTRAINT ck_movimiento_tipo CHECK (tipo IN ('ENTRADA', 'SALIDA', 'TRANSFERENCIA')),
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_movimiento_origen FOREIGN KEY (bodega_origen_id) REFERENCES bodega (id),
    CONSTRAINT fk_movimiento_destino FOREIGN KEY (bodega_destino_id) REFERENCES bodega (id)
);

CREATE TABLE IF NOT EXISTS movimiento_detalle (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    movimiento_id BIGINT NOT NULL,
    producto_id   BIGINT NOT NULL,
    cantidad      INT    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_movimiento_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_detalle_movimiento FOREIGN KEY (movimiento_id) REFERENCES movimiento (id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto (id)
);

-- Auditoria: valores antes/despues en formato JSON (los arma Jackson)
CREATE TABLE IF NOT EXISTS auditoria (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    tipo_operacion     VARCHAR(10)  NOT NULL,
    fecha_hora         DATETIME(6)  NOT NULL,
    usuario            VARCHAR(100) NOT NULL,
    entidad            VARCHAR(50)  NOT NULL,
    entidad_id         BIGINT,
    valores_anteriores JSON,
    valores_nuevos     JSON,
    PRIMARY KEY (id),
    INDEX idx_auditoria_usuario (usuario),
    INDEX idx_auditoria_entidad (entidad, entidad_id),
    INDEX idx_auditoria_fecha (fecha_hora),
    CONSTRAINT ck_auditoria_tipo CHECK (tipo_operacion IN ('INSERT', 'UPDATE', 'DELETE'))
);

-- Control de la carga de data.sql (una sola fila cuando los datos iniciales ya se cargaron)
CREATE TABLE IF NOT EXISTS datos_semilla (
    id         INT         NOT NULL,
    cargado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
);

SET FOREIGN_KEY_CHECKS = 1;
