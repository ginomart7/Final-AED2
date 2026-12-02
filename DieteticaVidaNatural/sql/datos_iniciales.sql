-- ============================================================
-- Datos iniciales de prueba - Dietetica Vida Natural
-- Credenciales de acceso:
--   Administrativo -> usuario: admin   | clave: admin123
--   Gerente        -> usuario: gerente | clave: gerente123
-- ============================================================

USE `dietetica_vida_natural_bd`;

-- 1. Roles
INSERT IGNORE INTO `roles` (`idroles`, `nombre`) VALUES
(1, 'ADMINISTRATIVO'),
(2, 'GERENTE');

-- 2. Usuarios
INSERT IGNORE INTO `usuarios` (`idusuarios`, `nombre`, `username`, `password`, `activo`, `idroles`) VALUES
(1, 'Gino Martellini', 'admin', 'admin123', 1, 1),
(2, 'Angela Cesetti', 'gerente', 'gerente123', 1, 2);

-- 3. Categorias
INSERT IGNORE INTO `categorias` (`idcategorias`, `nombre`) VALUES
(1, 'Cereales'),
(2, 'Semillas'),
(3, 'Frutos Secos'),
(4, 'Legumbres'),
(5, 'Suplementos'),
(6, 'Harinas'),
(7, 'Infusiones'),
(8, 'Endulzantes');

-- 4. Proveedores (tabla preparada para futuras funcionalidades; inicia vacia)

-- 5. Clientes (tabla preparada para futuras funcionalidades / promociones; inicia vacia = Consumidor Final)

-- 6. Productos (incluye algunos con stock <= stock_minimo para probar reportes)
INSERT IGNORE INTO `productos` (`idproductos`, `codigo`, `descripcion`, `precio_unitario`, `stock_actual`, `stock_minimo`, `activo`, `idcategorias`, `idproveedores`) VALUES
(1, 'CER001', 'Avena Arrollada Tradicional x 500g', 2450.00, 35, 10, 1, 1, NULL),
(2, 'CER002', 'Granola Artesanal con Miel x 500g', 4800.00, 8, 10, 1, 1, NULL),
(3, 'SEM001', 'Semillas de Chia x 250g', 3200.00, 22, 8, 1, 2, NULL),
(4, 'SEM002', 'Semillas de Lino Dorado x 250g', 2100.00, 5, 10, 1, 2, NULL),
(5, 'FRU001', 'Almendras Non Pareil x 250g', 6900.00, 18, 6, 1, 3, NULL),
(6, 'FRU002', 'Nueces Mariposa Extra Light x 250g', 5400.00, 4, 5, 1, 3, NULL),
(7, 'LEG001', 'Lentejas Turcas x 500g', 2950.00, 28, 10, 1, 4, NULL),
(8, 'SUP001', 'Proteina Vegetal de Arveja x 500g', 18500.00, 6, 6, 1, 5, NULL),
(9, 'HAR001', 'Harina de Almendras x 250g', 5800.00, 14, 5, 1, 6, NULL),
(10, 'INF001', 'Te Verde Organico en Hebras x 100g', 3600.00, 20, 5, 1, 7, NULL);

-- 7. Ventas historicas de prueba (para probar reporte de recaudacion entre fechas)
INSERT IGNORE INTO `ventas` (`idventas`, `fecha_hora`, `total`, `idusuarios`, `idclientes`) VALUES
(1, DATE_SUB(NOW(), INTERVAL 5 DAY), 11750.00, 1, NULL),
(2, DATE_SUB(NOW(), INTERVAL 2 DAY), 23300.00, 1, NULL);

INSERT IGNORE INTO `detalle_ventas` (`iddetalle_ventas`, `cantidad`, `precio_unitario`, `subtotal`, `idventas`, `idproductos`) VALUES
(1, 2, 2450.00, 4900.00, 1, 1),
(2, 1, 6850.00, 6850.00, 1, 5),
(3, 1, 18500.00, 18500.00, 2, 8),
(4, 1, 4800.00, 4800.00, 2, 2);
