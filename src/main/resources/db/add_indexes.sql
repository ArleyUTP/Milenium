-- =====================================================
-- Script de optimización: Agregar índices a Inventario
-- Fecha: 9 de diciembre de 2025
-- Propósito: Mejorar velocidad de consultas en /api/inventario
-- =====================================================

-- Índices para la tabla Inventario
-- Verifica si ya existen antes de crearlos

-- Índice para JOIN con Producto (FK)
CREATE INDEX IF NOT EXISTS idx_inventario_producto ON Inventario(idProducto);

-- Índice para consultas de stock agotado
CREATE INDEX IF NOT EXISTS idx_inventario_cantidad ON Inventario(cantidad);

-- Índice compuesto para consultas de low-stock (cantidad <= stockMinimo)
CREATE INDEX IF NOT EXISTS idx_inventario_low_stock ON Inventario(cantidad, stockMinimo);

-- Índice para ordenamiento por fecha de actualización
CREATE INDEX IF NOT EXISTS idx_inventario_fecha ON Inventario(fechaActualizacion);

-- Índices para la tabla Producto
-- Índice para búsquedas por código de barras (usado en ventas)
CREATE INDEX IF NOT EXISTS idx_producto_codigo_barra ON Producto(codigoBarra);

-- Índice para filtros por categoría
CREATE INDEX IF NOT EXISTS idx_producto_categoria ON Producto(categoria);

-- Índice para búsquedas por nombre
CREATE INDEX IF NOT EXISTS idx_producto_nombre ON Producto(nombre);

-- =====================================================
-- Información de los índices creados:
-- 
-- 1. idx_inventario_producto: Acelera JOINs con Producto
-- 2. idx_inventario_cantidad: Acelera búsquedas de stock = 0
-- 3. idx_inventario_low_stock: Acelera búsquedas WHERE cantidad <= stockMinimo
-- 4. idx_inventario_fecha: Acelera ordenamiento por fecha
-- 5. idx_producto_codigo_barra: Acelera búsquedas en ventas por código
-- 6. idx_producto_categoria: Acelera filtros por categoría
-- 7. idx_producto_nombre: Acelera búsquedas por nombre
-- =====================================================
