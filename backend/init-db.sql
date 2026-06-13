-- Script SQL para crear la tabla de Productos manualmente
-- Ejecutar este script en PostgreSQL si es necesario

CREATE TABLE IF NOT EXISTS productos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio NUMERIC(19, 2) NOT NULL,
    stock INTEGER NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crear índices para mejorar performance
CREATE INDEX IF NOT EXISTS idx_productos_nombre ON productos(LOWER(nombre));
CREATE INDEX IF NOT EXISTS idx_productos_precio ON productos(precio);
CREATE INDEX IF NOT EXISTS idx_productos_stock ON productos(stock);

-- Comentarios sobre las columnas
COMMENT ON TABLE productos IS 'Tabla que almacena los productos del sistema';
COMMENT ON COLUMN productos.id IS 'Identificador único del producto';
COMMENT ON COLUMN productos.nombre IS 'Nombre del producto';
COMMENT ON COLUMN productos.descripcion IS 'Descripción detallada del producto';
COMMENT ON COLUMN productos.precio IS 'Precio unitario del producto';
COMMENT ON COLUMN productos.stock IS 'Cantidad disponible en stock';
COMMENT ON COLUMN productos.fecha_creacion IS 'Fecha de creación del registro';
COMMENT ON COLUMN productos.fecha_actualizacion IS 'Fecha de última actualización del registro';

-- Datos de ejemplo para pruebas
INSERT INTO productos (nombre, descripcion, precio, stock) VALUES
('Laptop Dell Inspiron 15', 'Laptop Dell Inspiron 15 con procesador Intel i7', 899.99, 50),
('Monitor LG 27" 4K', 'Monitor LG UltraWide 27 pulgadas 4K', 299.99, 25),
('Teclado Mecánico RGB', 'Teclado mecánico con switches Cherry MX', 149.99, 100),
('Mouse Logitech MX Master', 'Mouse ergonómico inalámbrico', 99.99, 75),
('Auriculares Sony WH-1000XM5', 'Auriculares con cancelación de ruido', 399.99, 30);

-- Verificar los datos insertados
SELECT * FROM productos;
