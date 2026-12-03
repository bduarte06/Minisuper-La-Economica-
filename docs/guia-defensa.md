# Guia de defensa - InventaPlus

Esta guia sirve para explicar el proyecto paso a paso frente al docente. Todo lo que se muestra aqui ya esta en el sistema.

## 1. Antes de empezar

1. Ejecute `run.bat`.
2. Revise que se abra la ventana InventaPlus - Minisuper La Economica.
3. Si es la primera vez, la base se crea con datos de ejemplo.
4. Si ya hizo cambios y quiere volver al inicio, cierre el programa, borre `inventaplus.db` y ejecute `run.bat` otra vez.

## 2. Recorrido recomendado (10 a 12 minutos)

### Paso 1: mostrar la ventana MDI

Explique:

- La ventana principal es un `JFrame`.
- El area de trabajo es un `JDesktopPane`.
- Los modulos se abren como `JInternalFrame`.
- El menu es un `JMenuBar`.

Abra dos modulos a la vez para que se vea que es MDI.

### Paso 2: crear una categoria

1. Menu Catalogos > Categorias.
2. Boton Nueva categoria.
3. Nombre: `Limpieza`.
4. Descripcion: `Jabon, detergente y cloro`.
5. Guardar.

Muestre que aparece en la tabla y que se puede buscar.

### Paso 3: crear un producto perecedero con descuento

1. Menu Catalogos > Productos.
2. Boton Nuevo producto.
3. Codigo: `8888888888888`.
4. Nombre: `Gelatina de fresa`.
5. Marca: `La Economica`.
6. Tipo: `Perecedero`.
7. Categoria: `Lacteos`.
8. Proveedor: `Lacteos del Valle`.
9. Precio base: `20.00`.
10. Existencia: `10`.
11. Fecha de vencimiento: la fecha de hoy mas 2 dias.
12. Muestre la vista previa del precio final.

Resultado esperado:

```text
Precio base        L 20.00
Descuento 20 %     L  4.00
Base con descuento L 16.00
ISV 15 %           L  2.40
Precio final       L 18.40
```

Explique que ese calculo lo hace `ProductoPerecedero` con `@Override`. La venta no pregunta el tipo. Solo llama a `calcularPrecioFinal()`.

### Paso 4: registrar una entrada de mercaderia

1. Menu Movimientos > Entrada de mercaderia.
2. Producto: `Frijol negro 1 kg`.
3. Proveedor: `Distribuidora La Central`.
4. Cantidad: `6`.
5. Costo unitario: `30.00`.
6. Registrar.

Resultado esperado:

- La existencia del frijol pasa de 4 a 10.
- La entrada aparece en la tabla de ultimas entradas.

Explique que el DAO hace dos cosas dentro de una transaccion: guarda la entrada y suma la existencia. Si algo falla, hace `rollback()`.

### Paso 5: hacer una venta

1. Menu Movimientos > Nueva venta.
2. Producto: `Arroz 1 kg`, cantidad `2`, boton Agregar al carrito.
3. Producto: `Agua purificada 1 L`, cantidad `1`, boton Agregar al carrito.
4. Muestre los totales:

```text
Subtotal  L 68.00
Descuento L  0.00
ISV       L  7.50
Total     L 75.50
```

5. Boton Registrar venta.

Explique:

- Se usa `DetalleVenta` por cada producto.
- `Venta` suma los totales.
- Al guardar, `VentaDAO` guarda la venta, guarda los detalles y baja la existencia. Todo va en una transaccion.
- Si no hay existencia, hace `rollback()` y no baja nada.

### Paso 6: demostrar que no se puede vender de mas

1. En Nueva venta, elija `Frijol negro 1 kg`.
2. Cantidad: `99`.
3. Trate de agregarlo al carrito o de registrar la venta.

Resultado esperado: sale un mensaje con la existencia disponible. No se baja nada.

### Paso 7: demostrar que no se vende un producto vencido

1. El producto `Yogurt griego 500 g` se creo con la fecha de ayer.
2. Elija ese producto y trate de agregarlo.

Resultado esperado: sale un mensaje que dice que el producto esta vencido y que no se puede vender.

### Paso 8: consultas

1. Menu Consultas.
2. Pestana Ventas del dia. Se ven las ventas y el resumen.
3. Pestana Baja existencia. Ponga el limite en `5`. Se ven los productos con existencia 5 o menos.
4. Pestana Proximos a vencer. Ponga `3` dias. Se ven los perecederos cercanos.
5. Pestana Vencidos. Se ve el yogurt vencido.

### Paso 9: Open Food Facts (GET)

1. Menu Servicios > API REST.
2. En el campo de codigo escriba `737628064502`.
3. Boton Buscar.

Resultado esperado: se muestra el nombre y la marca que devuelve Open Food Facts. Si no hay Internet, sale un mensaje claro y el sistema sigue funcionando.

Explique que se usa `java.net.http.HttpClient` y que el JSON se lee con Jackson (`ObjectMapper`, `JsonNode`).

### Paso 10: JSONPlaceholder (POST, PUT, DELETE)

1. En la misma pantalla, boton Enviar cierre del dia.
2. Muestre en la bitacora el JSON enviado y la respuesta HTTP 201.
3. Boton POST de prueba. Respuesta HTTP 201.
4. Boton PUT de prueba. Respuesta HTTP 200.
5. Boton DELETE de prueba. Respuesta HTTP 200.
6. Boton Probar error HTTP. Sale un HTTP 404 controlado.
7. Boton Probar campos faltantes. El sistema no manda nada y dice que falta el campo `title` o `body`.

### Paso 11: mostrar las pruebas

1. Abra una consola en la carpeta del proyecto.
2. Ejecute `test.bat`.

Resultado esperado: 38 pruebas aprobadas y 0 fallidas.

## 3. Preguntas probables y respuestas cortas

### Por que `Producto` es abstracta

Porque un producto siempre tiene un tipo. No se debe crear un producto vacio o sin tipo. Los datos comunes estan en `Producto` y cada subclase calcula su precio.

### Por que `Facturable` es una interfaz

Porque dice que algo se puede cobrar, sin importar el tipo. La venta trabaja con la interfaz y no con las clases concretas.

### Donde esta el polimorfismo

En `DetalleVenta` y en la venta se llaman `calcularPrecioFinal()`, `calcularDescuento()` y `calcularImpuesto()` a traves de `Facturable`. Cada subclase responde distinto y no hace falta usar `if` ni `instanceof`.

### Donde estan las transacciones

En `VentaDAO.guardar()` y en `EntradaInventarioDAO.registrar()`. Se usa `setAutoCommit(false)`, `commit()` y `rollback()`.

### Por que usa `PreparedStatement`

Para pasar los datos de forma segura y evitar inyeccion SQL. Todas las consultas con datos del usuario lo usan.

### Para que sirve `try-with-resources`

Para cerrar solo `Connection`, `PreparedStatement` y `ResultSet` aunque ocurra un error.

### Como se respetan las llaves foraneas en SQLite

Cada conexion ejecuta `PRAGMA foreign_keys = ON` en `ConexionSQLite.conectar()`.

### Que pasa si se elimina un producto que tiene ventas

El servicio lo revisa antes y muestra un mensaje. Ademas la base tiene `ON DELETE RESTRICT`, asi que la operacion se rechaza.

### Como se probo sin Internet

Las pruebas de JSON usan textos de ejemplo y llaman a `convertir(...)`. No hacen peticiones reales. Las pruebas de DAO usan una base temporal creada con `@TempDir`.

### Por que hay una interfaz `Repositorio<T, ID>`

Para tener un contrato generico de persistencia y no repetir la misma idea en categoria, proveedor y producto.

### Donde se usa `Map` y `stream`

- `VentaServicio` usa un `Map<Integer, Integer>` para juntar las cantidades del mismo producto.
- `EntradaInventarioDAO` usa `Map` para buscar productos y proveedores.
- Las pruebas y algunas pantallas usan `stream` y expresiones lambda.

### Por que Jackson y no Gson

Porque el enunciado pide Jackson Databind y `HttpClient` de Java.

### Que codigos HTTP se manejan

- 200 y 201: salio bien.
- 404: no se encontro.
- Otros errores: se muestra el codigo y el detalle.
- Sin conexion y tiempo agotado tienen su propio mensaje.

## 4. Frase para cerrar la defensa

"InventaPlus usa programacion orientada a objetos para separar los datos, las reglas del negocio y las pantallas. La venta no conoce los tipos de producto. Solo usa la interfaz Facturable. La base de datos se protege con transacciones y llaves foraneas. Las APIs usan HttpClient y Jackson, con mensajes claros cuando algo falla."
