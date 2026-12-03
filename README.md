# Minisuper-La-Economica-
# InventaPlus

Programa de escritorio para llevar el inventario y las ventas de Minisuper La Economica.

Es un proyecto de Programacion Orientada a Objetos de la UTH. Esta hecho en Java, con Swing para las ventanas, SQLite para la base de datos, JDBC para guardar los datos, HttpClient para las APIs y Jackson para leer JSON.

El programa maneja categorias, proveedores, productos, entradas de mercaderia, ventas y consultas. Antes de guardar algo, revisa las reglas del negocio.

## 1. Lo que necesita

- Una computadora con Windows para usar los archivos `.bat`.
- JDK 11 o mas nuevo. Para revisar, escriba esto en una consola:

```bat
java -version
javac -version
```

- No hace falta instalar Maven ni SQLite. Las librerias estan en la carpeta `lib` y la base de datos se crea sola la primera vez.

## 2. Como abrir el programa

Haga doble clic en `run.bat`, o escriba esto en una consola:

```bat
run.bat
```

La primera vez, el programa crea `inventaplus.db` con datos de ejemplo:

- 4 categorias
- 4 proveedores
- 12 productos (gravados, exentos y perecederos)
- 3 entradas de mercaderia
- 2 ventas del dia con sus detalles

Tambien puede compilar y abrir por separado:

```bat
build.bat
run.bat
```

## 3. Como correr las pruebas

```bat
test.bat
```

El proyecto tiene 38 pruebas con JUnit 5. Revisan los precios, los DAO con una base temporal, las ventas, las entradas y la lectura de JSON sin usar Internet.

## 4. Que se puede hacer en el sistema

Cada modulo se abre en una ventana interna del sistema.

| Modulo | Que hace |
|---|---|
| Categorias | Crear, editar, eliminar y buscar categorias en una tabla. |
| Proveedores | Crear, editar, eliminar y buscar proveedores. |
| Productos | Crear, editar y eliminar productos gravados, exentos y perecederos. Muestra el precio final. |
| Entrada de mercaderia | Registra una compra y aumenta la existencia del producto. |
| Nueva venta | Agrega varios productos, calcula subtotal, descuento, ISV y total, y baja la existencia. |
| Consultas | Ventas del dia, productos con baja existencia, proximos a vencer y vencidos. |
| API REST | Busca productos en Open Food Facts y manda el cierre del dia a JSONPlaceholder con POST, PUT y DELETE. |

## 5. Reglas del negocio

### Tipos de producto

| Tipo | Como se calcula el precio |
|---|---|
| Gravado | Precio base mas 15 % de ISV. |
| Exento | Precio base, sin ISV. |
| Perecedero | Precio base mas 15 % de ISV. Si faltan 3 dias o menos para vencer, se aplica 20 % de descuento antes del ISV. |

Ejemplo de un perecedero que vence en 3 dias o menos:

```text
precio base        L 100.00
descuento 20 %     L  20.00
base con descuento L  80.00
ISV 15 %           L  12.00
precio final       L  92.00
```

### Otras reglas

- No se puede vender mas de lo que hay en existencia.
- No se puede vender un producto perecedero vencido.
- La existencia nunca queda negativa.
- No se puede eliminar un producto que aparece en una venta o en una entrada.
- No se puede eliminar un proveedor que tiene productos.
- No se puede eliminar una categoria que tiene productos.
- No se pueden repetir los nombres de categoria o proveedor.
- No se puede repetir el codigo de barras de un producto.

## 6. Integracion con APIs

### Open Food Facts (GET)

Busca un producto por su codigo de barras. Si lo encuentra, llena el nombre y la marca en el formulario de producto.

```text
https://world.openfoodfacts.org/api/v2/product/{codigo}.json?fields=product_name,product_name_es,brands,generic_name,quantity
```

Codigo de prueba que existe:

```text
737628064502
```

### JSONPlaceholder (POST, PUT, DELETE)

- El boton del cierre del dia manda un POST a `https://jsonplaceholder.typicode.com/posts`. La respuesta esperada es HTTP 201.
- El boton PUT de prueba manda un PUT a `/posts/1`.
- El boton DELETE de prueba manda un DELETE a `/posts/1`.
- Hay un boton para provocar un HTTP 404 con el id 999999.
- Hay un boton para probar campos faltantes. Ese caso no manda nada a la red.

JSONPlaceholder no guarda los datos. Solo contesta como si fuera un servidor de verdad.

### Errores que el programa controla

El sistema muestra un mensaje claro en estos casos:

- No hay conexion a Internet.
- El servidor tarda demasiado.
- El servidor responde con un codigo HTTP de error.
- La respuesta no es un JSON valido.
- Faltan campos obligatorios antes de enviar.
- El codigo de barras no existe o no tiene nombre.

## 7. Estructura del proyecto

```text
proyecto final mini super la economica/
├── build.bat                  Compila con javac
├── run.bat                    Ejecuta la aplicacion
├── test.bat                   Compila y corre las pruebas
├── pom.xml                    Configuracion Maven para NetBeans
├── README.md
├── sql/
│   └── inventaplus.sql        Script de base de datos y datos de ejemplo
├── lib/                       Librerias .jar
└── src/
    ├── main/
    │   ├── java/hn/uth/poo/inventaplus/
    │   │   ├── app/           Main
    │   │   ├── modelo/        Producto, Facturable, Venta, etc.
    │   │   ├── dao/           Repositorio y DAO con JDBC
    │   │   ├── servicio/      Reglas del negocio
    │   │   ├── controlador/   Unen vista con servicios
    │   │   ├── vista/         Ventanas Swing
    │   │   ├── conexion/      ConexionSQLite
    │   │   ├── integracion/   HttpClient y Jackson
    │   │   └── excepciones/   Errores propios
    │   └── resources/sql/     Copia del script SQL
    └── test/java/             Pruebas JUnit 5
```

## 8. Base de datos

La primera vez, el programa crea `inventaplus.db` en la carpeta del proyecto. El script `sql/inventaplus.sql` crea estas tablas:

- `categoria`
- `proveedor`
- `producto`
- `entrada_inventario`
- `venta`
- `detalle_venta`

El programa tambien activa `PRAGMA foreign_keys = ON` para respetar las llaves foraneas.

### Volver a los datos de ejemplo

1. Cierre el programa.
2. Borre el archivo `inventaplus.db`.
3. Ejecute `run.bat` otra vez.

## 9. Como esta hecho el programa

- `Producto` es una clase abstracta. De ella salen `ProductoGravado`, `ProductoExento` y `ProductoPerecedero`.
- `Facturable` es una interfaz con `calcularPrecioFinal()`, `calcularDescuento()` y `calcularImpuesto()`.
- La venta llama a esos metodos sin preguntar el tipo de producto. Para calcular el precio no usa `if` ni `instanceof`. A eso se le llama polimorfismo.
- `Repositorio<T, ID>` es una interfaz generica para guardar datos.
- Los DAO usan `PreparedStatement` y `try-with-resources`. Las ventas y las entradas usan transacciones con `commit()` y `rollback()`.
- El codigo usa `List`, `Map`, lambda y `stream`.
- Los errores propios son `InventaPlusException`, `ValidacionException`, `PersistenciaException` y `ApiException`.

## 10. Guion corto para la defensa

1. Abrir el sistema y mostrar la ventana MDI.
2. Crear una categoria nueva.
3. Crear un producto perecedero que vence en 2 dias y mostrar el descuento.
4. Registrar una entrada de mercaderia y mostrar como sube la existencia.
5. Hacer una venta con varios productos y mostrar el total.
6. Intentar vender mas de la existencia y mostrar el error.
7. Intentar vender el producto vencido y mostrar el error.
8. Consultar ventas del dia, baja existencia y proximos a vencer.
9. Buscar el codigo `737628064502` en Open Food Facts.
10. Mandar el cierre del dia y mostrar el HTTP 201.
11. Mostrar el error HTTP 404 y el error de campos faltantes.
12. Ejecutar `test.bat` y mostrar las 38 pruebas aprobadas.

## 11. Problemas comunes

| Problema | Solucion |
|---|---|
| `javac no se reconoce` | Instalar JDK 11 o mas nuevo y revisar la variable `PATH`. |
| No aparece la ventana | Ejecutar `run.bat` desde una consola para ver el error. |
| No conecta con las APIs | Revisar Internet. El resto del sistema funciona sin conexion. |
| La base tiene datos raros | Borrar `inventaplus.db` y volver a ejecutar. |
| NetBeans no reconoce el proyecto | Abrir `pom.xml` como proyecto Maven. |

## 12. Creditos

Estudiante: Brayan Ariel Duarte Rodriguez
Numero de cuenta: 202010030283

Proyecto academico de Programacion Orientada a Objetos.
Universidad Tecnologica de Honduras (UTH).
Minisuper La Economica.
