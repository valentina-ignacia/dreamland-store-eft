CREATE DATABASE IF NOT EXISTS dreamland_store;
USE dreamland_store;

-- TABLA PROVEEDOR
CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor INT AUTO_INCREMENT PRIMARY KEY,
    nombre_empresa VARCHAR(150) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo_electronico VARCHAR(254) NOT NULL,

    CONSTRAINT chk_telefono CHECK (CHAR_LENGTH(telefono) = 9)
);

-- TABLA PRODUCTO
CREATE TABLE IF NOT EXISTS producto (

    -- ATRIBUTOS COMUNES
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    marca VARCHAR(100) NOT NULL,
    costo_compra DOUBLE NOT NULL,
    stock INT NOT NULL,
    estado ENUM('DISPONIBLE','SIN_STOCK','DESCONTINUADO') NOT NULL DEFAULT 'DISPONIBLE',
    tipo_producto ENUM('VIDEOJUEGO','CONSOLA') NOT NULL,
    id_proveedor INT NOT NULL,

    -- ATRIBUTOS VIDEOJUEGO
    plataforma VARCHAR(100),
    genero VARCHAR(100),

    -- ATRIBUTOS CONSOLA
    tipo_consola ENUM('SOBREMESA','PORTATIL','HIBRIDA'),
    almacenamiento INT,

    -- RESTRICCIONES
    CONSTRAINT uq_producto_codigo UNIQUE (codigo),

    CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedor(id_proveedor),

    CONSTRAINT chk_costo_compra CHECK (costo_compra > 0),

    CONSTRAINT chk_stock CHECK (stock >= 0),

    CONSTRAINT chk_almacenamiento CHECK (almacenamiento > 0),

    CONSTRAINT chk_estado_stock CHECK (
        (estado = 'DISPONIBLE' AND stock > 0)
        OR (estado = 'SIN_STOCK' AND stock = 0)
        OR estado = 'DESCONTINUADO'
    ),

    CONSTRAINT chk_tipo_producto CHECK (
        (tipo_producto = 'VIDEOJUEGO'
            AND plataforma IS NOT NULL
            AND genero IS NOT NULL
            AND tipo_consola IS NULL
            AND almacenamiento IS NULL)
        OR
        (tipo_producto = 'CONSOLA'
            AND plataforma IS NULL
            AND genero IS NULL
            AND tipo_consola IS NOT NULL
            AND almacenamiento IS NOT NULL)
    )
);