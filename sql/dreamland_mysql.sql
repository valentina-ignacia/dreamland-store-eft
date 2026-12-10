-- DREAMLAND STORE

-- Creación de la base de datos

CREATE DATABASE IF NOT EXISTS dreamland_store
    CHARACTER SET utf8mb4; -- Para almacenar carácteres especiales y tildes

USE dreamland_store;

-- TABLA PROVEEDOR
CREATE TABLE proveedor (

                           id_proveedor        INT AUTO_INCREMENT PRIMARY KEY,
                           nombre_empresa      VARCHAR(150) NOT NULL,
                           telefono            VARCHAR(9) NOT NULL,
                           correo_electronico  VARCHAR(254) NOT NULL,

                           CONSTRAINT chk_telefono CHECK (CHAR_LENGTH(telefono) = 9) -- comprueba la longitud del teléfono
);

-- TABLA PRODUCTO

CREATE TABLE producto (

    id_producto         INT AUTO_INCREMENT PRIMARY KEY,
    codigo              VARCHAR(8) NOT NULL,
    nombre              VARCHAR(150) NOT NULL,
    marca               VARCHAR(100) NOT NULL,
    costo_compra        DOUBLE NOT NULL,
    stock               INT NOT NULL,

    estado ENUM(
        'DISPONIBLE',
        'SIN_STOCK',
        'DESCONTINUADO'
    )   NOT NULL DEFAULT 'DISPONIBLE',

    tipo_producto ENUM( -- Se agrega tipo producto para el DAO y así saber el tipo de objeto que se debe construir
        'VIDEOJUEGO',
        'CONSOLA'
    ) NOT NULL,

    id_proveedor        INT NOT NULL,

    CONSTRAINT uq_producto_codigo UNIQUE (codigo), -- Impide códigos duplicados
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor), -- Exige que el proveedor exista
    CONSTRAINT chk_costo_compra CHECK (costo_compra > 0), -- Impide que el costo sea negativo o igual a cero
    CONSTRAINT chk_stock CHECK (stock >= 0), -- Impide cantidades negativas
    CONSTRAINT chk_estado_stock CHECK ((estado = 'DISPONIBLE' AND stock > 0) OR (estado = 'SIN_STOCK' AND stock = 0) OR estado = 'DESCONTINUADO') -- Garantiza que el estado sea coherente con el stock

);

-- TABLA VIDEOJUEGO

CREATE TABLE videojuego (

    id_producto         INT PRIMARY KEY,
    plataforma          VARCHAR(100) NOT NULL,
    genero              VARCHAR(100) NOT NULL,

    CONSTRAINT fk_videojuego_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto) ON DELETE CASCADE -- elimina automat. el registro del subtipo al eliminar el producto

);

-- TABLA CONSOLA

CREATE TABLE consola (

    id_producto     INT PRIMARY KEY,
    tipo_consola ENUM(
        'SOBREMESA',
        'PORTATIL',
        'HIBRIDA'
    ) NOT NULL,
    almacenamiento  INT NOT NULL,

    CONSTRAINT fk_consola_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto) ON DELETE CASCADE,
    CONSTRAINT chk_almacenamiento CHECK (almacenamiento > 0) -- Impide almacenar una capacidad menor o igual a cero
);