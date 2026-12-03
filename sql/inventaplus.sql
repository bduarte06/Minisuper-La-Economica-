PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS categoria (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL COLLATE NOCASE UNIQUE,
    descripcion TEXT
);

CREATE TABLE IF NOT EXISTS proveedor (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL COLLATE NOCASE UNIQUE,
    telefono TEXT,
    correo TEXT,
    direccion TEXT
);

CREATE TABLE IF NOT EXISTS producto (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_barra TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    marca TEXT,
    precio REAL NOT NULL CHECK (precio >= 0),
    existencia INTEGER NOT NULL DEFAULT 0 CHECK (existencia >= 0),
    tipo TEXT NOT NULL CHECK (tipo IN ('GRAVADO', 'EXENTO', 'PERECEDERO')),
    fecha_vencimiento TEXT,
    categoria_id INTEGER NOT NULL,
    proveedor_id INTEGER,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (proveedor_id) REFERENCES proveedor(id) ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS entrada_inventario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    producto_id INTEGER NOT NULL,
    proveedor_id INTEGER NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    costo_unitario REAL NOT NULL CHECK (costo_unitario >= 0),
    fecha TEXT NOT NULL,
    FOREIGN KEY (producto_id) REFERENCES producto(id) ON DELETE RESTRICT,
    FOREIGN KEY (proveedor_id) REFERENCES proveedor(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS venta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha TEXT NOT NULL,
    subtotal REAL NOT NULL,
    descuento REAL NOT NULL DEFAULT 0,
    impuesto REAL NOT NULL,
    total REAL NOT NULL
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    venta_id INTEGER NOT NULL,
    producto_id INTEGER NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unitario REAL NOT NULL,
    subtotal REAL NOT NULL,
    descuento REAL NOT NULL DEFAULT 0,
    impuesto REAL NOT NULL,
    total REAL NOT NULL,
    FOREIGN KEY (venta_id) REFERENCES venta(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES producto(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_producto_nombre ON producto(nombre);
CREATE INDEX IF NOT EXISTS idx_producto_tipo ON producto(tipo);
CREATE INDEX IF NOT EXISTS idx_producto_vencimiento ON producto(fecha_vencimiento);
CREATE INDEX IF NOT EXISTS idx_detalle_venta_venta ON detalle_venta(venta_id);
CREATE INDEX IF NOT EXISTS idx_venta_fecha ON venta(fecha);

INSERT OR IGNORE INTO categoria (id, nombre, descripcion) VALUES
(1, 'Abarrotes', 'Arroz, frijol, azucar, cafe y otros productos de la canasta basica'),
(2, 'Bebidas', 'Agua, refrescos y jugos'),
(3, 'Lacteos', 'Leche, queso y yogurt'),
(4, 'Frutas y verduras', 'Productos frescos del dia');

INSERT OR IGNORE INTO proveedor (id, nombre, telefono, correo, direccion) VALUES
(1, 'Distribuidora La Central', '9988-1100', 'ventas@lacentral.hn', 'Choloma, Cortes'),
(2, 'Lacteos del Valle', '9977-2200', 'pedidos@lacteosdelvalle.hn', 'San Pedro Sula, Cortes'),
(3, 'Bebidas Tropicales', '9966-3300', 'entregas@tropicales.hn', 'La Lima, Cortes'),
(4, 'Proveedor Local', '9955-4400', 'contacto@proveedorlocal.hn', 'Choloma, Cortes');

INSERT OR IGNORE INTO producto
(id, codigo_barra, nombre, marca, precio, existencia, tipo, fecha_vencimiento, categoria_id, proveedor_id) VALUES
(1, '7501000111111', 'Arroz 1 kg', 'Del Valle', 25.00, 28, 'GRAVADO', NULL, 1, 1),
(2, '7501000111128', 'Frijol negro 1 kg', 'La Central', 32.00, 4, 'GRAVADO', NULL, 1, 1),
(3, '7501000111135', 'Azucar 1 kg', 'Dulce Hogar', 28.00, 20, 'GRAVADO', NULL, 1, 1),
(4, '7501000222214', 'Agua purificada 1 L', 'Agua Clara', 18.00, 39, 'EXENTO', NULL, 2, 3),
(5, '7501000222221', 'Refresco de cola 2 L', 'Tropical', 35.00, 24, 'GRAVADO', NULL, 2, 3),
(6, '7501000333310', 'Leche entera 1 L', 'El Valle', 26.00, 18, 'EXENTO', NULL, 3, 2),
(7, '7501000333327', 'Yogurt natural 1 L', 'El Valle', 32.00, 12, 'PERECEDERO', date('now','localtime','+2 day'), 3, 2),
(8, '7501000333334', 'Queso fresco 500 g', 'El Valle', 55.00, 8, 'PERECEDERO', date('now','localtime','+5 day'), 3, 2),
(9, '7501000444413', 'Pan cuadrado', 'Pan del Dia', 30.00, 6, 'PERECEDERO', date('now','localtime','+1 day'), 1, 4),
(10, '7501000555512', 'Banano por kg', 'Finca Local', 15.00, 15, 'EXENTO', NULL, 4, 4),
(11, '7501000111142', 'Cafe molido 500 g', 'Cafe de Altura', 95.00, 9, 'GRAVADO', NULL, 1, 1),
(12, '7501000333341', 'Yogurt griego 500 g', 'El Valle', 40.00, 5, 'PERECEDERO', date('now','localtime','-1 day'), 3, 2);

INSERT OR IGNORE INTO entrada_inventario
(id, producto_id, proveedor_id, cantidad, costo_unitario, fecha) VALUES
(1, 1, 1, 20, 22.00, date('now','localtime','-2 day')),
(2, 7, 2, 12, 28.00, date('now','localtime','-1 day')),
(3, 4, 3, 40, 12.00, date('now','localtime','-1 day'));

INSERT OR IGNORE INTO venta (id, fecha, subtotal, descuento, impuesto, total) VALUES
(1, datetime('now','localtime','-2 hours'), 68.00, 0.00, 7.50, 75.50);

INSERT OR IGNORE INTO detalle_venta
(id, venta_id, producto_id, cantidad, precio_unitario, subtotal, descuento, impuesto, total) VALUES
(1, 1, 1, 2, 28.75, 50.00, 0.00, 7.50, 57.50),
(2, 1, 4, 1, 18.00, 18.00, 0.00, 0.00, 18.00);

INSERT OR IGNORE INTO venta (id, fecha, subtotal, descuento, impuesto, total) VALUES
(2, datetime('now','localtime','-30 minutes'), 95.00, 0.00, 14.25, 109.25);

INSERT OR IGNORE INTO detalle_venta
(id, venta_id, producto_id, cantidad, precio_unitario, subtotal, descuento, impuesto, total) VALUES
(3, 2, 11, 1, 109.25, 95.00, 0.00, 14.25, 109.25);

