# Informe tecnico - InventaPlus

Proyecto: Sistema de inventario y ventas para Minisuper La Economica
Curso: Programacion Orientada a Objetos
Universidad: Universidad Tecnologica de Honduras (UTH)

## 1. Resumen

InventaPlus es un programa de escritorio hecho en Java. Sirve para controlar el inventario y las ventas de un minisuper. El usuario puede manejar categorias, proveedores y productos, registrar la mercaderia que llega, vender varios productos en una sola operacion y consultar las ventas del dia, la baja existencia y los vencimientos. Tambien puede usar dos servicios REST.

El programa usa Swing para las ventanas, SQLite para los datos, JDBC para hablar con la base, `HttpClient` para las llamadas HTTP y Jackson para leer y escribir JSON.

El proyecto aplica varios temas de programacion orientada a objetos en un caso real: herencia, clase abstracta, interfaz, polimorfismo, encapsulamiento, composicion, excepciones, genericos, colecciones y transacciones.

## 2. Objetivos

### Objetivo general

Hacer un sistema de inventario y ventas que funcione, que aplique la programacion orientada a objetos y que se conecte con servicios web.

### Objetivos especificos

- Modelar los productos con una jerarquia de clases y una interfaz comun.
- Calcular los precios de forma polimorfica segun el tipo de producto.
- Guardar la informacion en una base de datos SQLite.
- Proteger los datos con transacciones y llaves foraneas.
- Hacer una interfaz de escritorio clara y facil de usar.
- Usar una API de productos y mandar el cierre diario a otra API.
- Revisar el funcionamiento con pruebas automaticas.

## 3. Alcance

### Incluido

- Crear, editar, eliminar y buscar categorias.
- Crear, editar, eliminar y buscar proveedores.
- Crear, editar y eliminar productos gravados, exentos y perecederos.
- Registrar entradas de mercaderia y aumentar la existencia.
- Hacer ventas con varios productos y bajar la existencia.
- Consultar ventas del dia, baja existencia, proximos a vencer y vencidos.
- Buscar productos por codigo de barras en Open Food Facts.
- Mandar el cierre diario a JSONPlaceholder.
- Probar POST, PUT, DELETE y errores HTTP.
- Correr pruebas automaticas con JUnit 5.
- Entregar un script SQL con datos de ejemplo.

### No incluido

- Facturacion fiscal oficial.
- Control de usuarios y contrasenas.
- Devoluciones y notas de credito.
- Varias sucursales.
- Reportes en PDF o Excel.

Estas funciones se pueden agregar despues sin cambiar la estructura principal.

## 4. Tecnologias utilizadas

| Tecnologia | Version | Uso |
|---|---|---|
| Java | 11 o superior | Lenguaje y plataforma |
| Swing | Incluido en Java | Interfaz grafica |
| SQLite | 3.54.1.0 | Base de datos local |
| JDBC | Incluido en Java | Acceso a la base |
| HttpClient | Incluido en Java 11 | Llamadas HTTP |
| Jackson Databind | 2.23.0 | Lectura y escritura de JSON |
| JUnit Jupiter | 5.12.2 | Pruebas automaticas |
| Maven | Opcional | Configuracion del proyecto |
| javac / java | JDK | Compilacion y ejecucion directa |

El proyecto se puede compilar sin Maven con `build.bat`, `run.bat` y `test.bat`, porque las librerias estan en `lib`.

## 5. Diseno

### 5.1 Arquitectura por capas

```text
Vista (Swing)
    |
Controladores
    |
Servicios (reglas del negocio)
    |
DAO (JDBC)
    |
SQLite
```

La vista no tiene SQL. Los servicios no muestran ventanas. Los DAO no deciden las reglas del negocio. Esta separacion hace que el sistema sea mas facil de entender, probar y corregir.

### 5.2 Modelo de productos

`Producto` es una clase abstracta con los datos comunes:

- codigo de barras
- nombre
- marca
- precio base
- existencia
- categoria
- proveedor

De ella salen tres clases:

- `ProductoGravado`: suma 15 % de ISV.
- `ProductoExento`: no cobra ISV.
- `ProductoPerecedero`: suma 15 % de ISV y aplica 20 % de descuento cuando faltan 3 dias o menos para vencer.

La interfaz `Facturable` tiene estos metodos:

```java
double calcularPrecioFinal();
double calcularDescuento();
double calcularImpuesto();
```

La venta usa la interfaz y no pregunta el tipo. Eso es el polimorfismo.

### 5.3 Como se forma una venta

Una `Venta` tiene una lista de `DetalleVenta`. Cada detalle sabe que producto se vendio, cuanta cantidad y cuanto salio. La venta suma los detalles y saca el subtotal, el descuento, el impuesto y el total.

### 5.4 Base de datos

Se usan seis tablas:

- `categoria`
- `proveedor`
- `producto`
- `entrada_inventario`
- `venta`
- `detalle_venta`

La tabla `producto` guarda el tipo como texto (`GRAVADO`, `EXENTO`, `PERECEDERO`) y la fecha de vencimiento solo para los perecederos.

Las llaves foraneas usan `ON DELETE RESTRICT` para cuidar los datos que ya aparecen en ventas o entradas. La tabla `detalle_venta` usa `ON DELETE CASCADE` con `venta`, porque un detalle no existe sin su venta.

### 5.5 Persistencia generica

La interfaz `Repositorio<T, ID>` tiene las operaciones comunes:

```java
List<T> listar();
T buscarPorId(ID id);
void guardar(T entidad);
void actualizar(T entidad);
void eliminar(ID id);
```

`CategoriaDAO`, `ProveedorDAO` y `ProductoDAO` la usan. Asi no se repite el mismo contrato tres veces.

### 5.6 Transacciones

Para guardar una venta se hacen varias operaciones:

1. Guardar la venta.
2. Guardar cada detalle.
3. Bajar la existencia de cada producto.

Si una operacion falla, no debe quedar nada a medias. Por eso `VentaDAO` apaga el autocommit, hace las operaciones y al final llama a `commit()`. Si hay un error, llama a `rollback()`.

Pasa lo mismo al registrar una entrada de mercaderia. Se guarda la entrada y se suma la existencia en una sola transaccion.

### 5.7 Como se cuida la existencia

La existencia se cuida en tres partes:

1. El servicio revisa que haya suficiente antes de vender.
2. La base tiene `CHECK (existencia >= 0)`.
3. La actualizacion usa `WHERE id = ? AND existencia >= ?`. Si no se actualiza ninguna fila, se lanza un error y se hace `rollback()`.

Esto evita que dos operaciones al mismo tiempo dejen la existencia negativa.

## 6. Como funcionan los modulos

### 6.1 Categorias

La pantalla muestra una tabla con el id, el nombre y la descripcion. Se puede crear, editar y eliminar. Antes de eliminar, el servicio revisa si la categoria tiene productos.

### 6.2 Proveedores

Funciona igual que categorias. Antes de eliminar, revisa si el proveedor tiene productos.

### 6.3 Productos

El formulario deja escoger el tipo. Si es perecedero, se activa la fecha de vencimiento. Mientras se escribe el precio, el sistema muestra el precio final, el ISV y el descuento.

Tambien tiene el boton Buscar en Open Food Facts. Ese boton busca por codigo de barras y llena el nombre y la marca.

### 6.4 Entrada de mercaderia

Se escoge el producto, el proveedor, la cantidad, el costo y la fecha. Al guardar, se guarda la entrada y se suma la cantidad a la existencia.

### 6.5 Nueva venta

Se agregan productos al carrito. El sistema revisa que haya existencia y que el producto no este vencido. Al confirmar, se guarda la venta y se baja la existencia.

### 6.6 Consultas

Tiene cuatro pestanas:

- Ventas del dia, con el resumen del dia.
- Baja existencia, con un limite que se puede cambiar.
- Proximos a vencer, con una cantidad de dias que se puede cambiar.
- Vencidos.

### 6.7 API REST

- Open Food Facts: GET por codigo de barras.
- JSONPlaceholder: POST del cierre diario, PUT y DELETE de prueba.
- Errores: botones para provocar un HTTP 404 y campos faltantes.

Las llamadas se hacen en segundo plano con `SwingWorker` para que la ventana no se congele mientras espera la respuesta.

## 7. Manejo de errores

### Errores del negocio

Se usan excepciones propias:

- `ValidacionException`: los datos estan mal o no se cumple una regla.
- `PersistenciaException`: hay un error al leer o escribir la base.
- `ApiException`: hay un error en una llamada REST.

La vista atrapa estas excepciones y muestra un mensaje que se entiende. Al usuario no se le muestra la traza tecnica.

### Errores de la API

`ClienteHttp` controla estos casos:

| Situacion | Como se detecta | Mensaje |
|---|---|---|
| Sin Internet | `ConnectException` o `IOException` | No hay conexion a Internet |
| Tiempo agotado | `HttpTimeoutException` | El servidor tardo demasiado |
| Codigo HTTP de error | Codigo fuera de 200 a 299 | El servidor respondio HTTP X |
| JSON invalido | `JsonProcessingException` | La respuesta no es un JSON valido |
| Campos faltantes | Validacion antes de enviar | Falta el campo X |
| Producto no encontrado | `status = 0` o HTTP 404 | No se encontro el codigo |

## 8. Pruebas

Se hicieron 38 pruebas con JUnit 5. Se corren con `test.bat`.

### Grupos de pruebas

| Archivo | Que revisa | Cantidad |
|---|---|---|
| `ProductoTest` | ISV, descuento y vencimiento | 5 |
| `CategoriaDAOTest` | Crear, buscar, editar, borrar y nombres repetidos | 3 |
| `ProductoDAOTest` | Productos, busquedas y borrado restringido | 8 |
| `VentaServicioTest` | Existencia, vencidos, descuento y totales | 6 |
| `EntradaServicioTest` | Aumento de existencia y validaciones | 5 |
| `OpenFoodFactsTest` | Lectura de JSON y errores | 6 |
| `JsonPlaceholderTest` | JSON del cierre y campos obligatorios | 5 |
| Total | | 38 |

### Como se probo

- Las pruebas de DAO usan una base SQLite temporal con `@TempDir`. No tocan la base real del sistema.
- Las pruebas de JSON usan textos de ejemplo. No necesitan Internet.
- Las pruebas de venta revisan que la existencia cambie y que las reglas rechacen lo que esta mal.

### Resultado

```text
38 tests found
38 tests successful
0 tests failed
```

## 9. Datos de ejemplo

El script crea 28 registros:

- 4 categorias.
- 4 proveedores.
- 12 productos.
- 3 entradas de mercaderia.
- 2 ventas.
- 3 detalles de venta.

Los datos tienen casos utiles para la defensa:

- Un producto con existencia baja: frijol con 4 unidades.
- Un producto que vence en 2 dias: yogurt natural.
- Un producto que vence en 1 dia: pan.
- Un producto vencido: yogurt griego.
- Productos gravados, exentos y perecederos.

## 10. Limitaciones y trabajo futuro

### Limitaciones

- No hay control de usuarios.
- No hay devoluciones.
- No hay factura impresa.
- Internet solo hace falta para las funciones REST.
- SQLite es una base local. No esta pensada para muchos usuarios al mismo tiempo.

### Trabajo futuro

- Agregar usuarios con roles de administrador y cajero.
- Generar facturas en PDF.
- Registrar devoluciones y ajustes de inventario.
- Agregar reportes por rango de fechas.
- Pasar a una base cliente-servidor si el negocio crece.
- Agregar lector fisico de codigo de barras.

## 11. Conclusiones

InventaPlus cumple con lo que pide el proyecto y muestra la programacion orientada a objetos en un caso real. La jerarquia de productos y la interfaz `Facturable` dejan calcular los precios sin preguntar el tipo. Eso hace el codigo mas limpio y facil de ampliar. La separacion por capas ayuda a mantener el sistema. Las transacciones y las llaves foraneas cuidan la informacion. Las pruebas automaticas revisan las reglas principales.

Las 38 pruebas pasan y el sistema se puede usar en la defensa.
