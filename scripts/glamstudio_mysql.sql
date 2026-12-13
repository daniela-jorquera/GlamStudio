
DROP DATABASE IF EXISTS glamstudio;
CREATE DATABASE glamstudio CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE glamstudio;

-- Catálogo de tipos de maquillaje
CREATE TABLE tipo_maquillaje (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_maquillaje PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_maquillaje_descripcion UNIQUE (descripcion)
);

-- Clientes (código correlativo generado por la base de datos)
CREATE TABLE cliente (
    codigo_cliente   INT           NOT NULL AUTO_INCREMENT,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    correo           VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (codigo_cliente),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Tabla de control: último número de código de servicio asignado (MS-0001 a MS-9999)
CREATE TABLE control_codigo (
    id             INT  NOT NULL,
    ultimo_numero  INT  NOT NULL,
    CONSTRAINT pk_control_codigo PRIMARY KEY (id),
    CONSTRAINT ck_control_ultimo_numero CHECK (ultimo_numero BETWEEN 0 AND 9999)
);

-- Servicios de maquillaje.
-- tipo_evento y pestanas_postizas: Social | pestanas_postizas y prueba_maquillaje: Novia
-- nivel_complejidad y accesorios_especiales: Artístico
CREATE TABLE servicio (
    codigo                 CHAR(7)       NOT NULL,
    id_tipo                INT           NOT NULL,
    codigo_cliente         INT           NOT NULL,
    fecha_hora             DATETIME      NOT NULL,
    lugar                  VARCHAR(25)   NOT NULL,
    direccion              VARCHAR(100)  NULL,
    estado                 VARCHAR(15)   NOT NULL DEFAULT 'Solicitado',
    tipo_evento            VARCHAR(15)   NULL,
    pestanas_postizas      BOOLEAN       NULL,
    prueba_maquillaje      BOOLEAN       NULL,
    nivel_complejidad      INT           NULL,
    accesorios_especiales  BOOLEAN       NULL,
    CONSTRAINT pk_servicio PRIMARY KEY (codigo),
    CONSTRAINT fk_servicio_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_maquillaje (id_tipo),
    CONSTRAINT fk_servicio_cliente FOREIGN KEY (codigo_cliente) REFERENCES cliente (codigo_cliente),
    CONSTRAINT ck_servicio_codigo CHECK (codigo REGEXP '^MS-[0-9]{4}$' AND codigo <> 'MS-0000'),
    CONSTRAINT ck_servicio_lugar CHECK (lugar IN ('En Glam Studio', 'Domicilio del cliente')),
    CONSTRAINT ck_servicio_direccion CHECK (
        (lugar = 'Domicilio del cliente' AND direccion IS NOT NULL AND CHAR_LENGTH(direccion) BETWEEN 5 AND 100)
        OR (lugar = 'En Glam Studio' AND direccion IS NULL)),
    CONSTRAINT ck_servicio_estado CHECK (estado IN ('Solicitado', 'Confirmado', 'Agendado', 'Realizado', 'Finalizado')),
    CONSTRAINT ck_servicio_evento CHECK (tipo_evento IS NULL OR tipo_evento IN ('Cumpleaños', 'Graduación', 'Fiesta')),
    CONSTRAINT ck_servicio_nivel CHECK (nivel_complejidad IS NULL OR nivel_complejidad BETWEEN 1 AND 3)
);

-- Datos iniciales
INSERT INTO tipo_maquillaje (id_tipo, descripcion) VALUES (1, 'Social');
INSERT INTO tipo_maquillaje (id_tipo, descripcion) VALUES (2, 'Novia');
INSERT INTO tipo_maquillaje (id_tipo, descripcion) VALUES (3, 'Artístico');
INSERT INTO control_codigo (id, ultimo_numero) VALUES (1, 0);
