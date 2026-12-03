# Checklist de requisitos

Aqui se ve donde esta cada requisito del trabajo.

| Requisito | Donde esta | Estado |
|---|---|---|
| Paquete raiz `hn.uth.poo.inventaplus` | `src/main/java/hn/uth/poo/inventaplus` | Cumplido |
| Subpaquetes `modelo`, `dao`, `servicio`, `controlador`, `vista`, `conexion`, `integracion`, `excepciones`, `app` | Carpetas del proyecto | Cumplido |
| `Producto` abstracta | `modelo/Producto.java` | Cumplido |
| `ProductoGravado`, `ProductoExento`, `ProductoPerecedero` | `modelo/` | Cumplido |
| Interfaz `Facturable` | `modelo/Facturable.java` | Cumplido |
| Calculo polimorfico sin `if` ni `instanceof` | `modelo/DetalleVenta.java`, `servicio/VentaServicio.java`, `vista/VentaPanel.java` | Cumplido |
| Producto gravado 15 % ISV | `ProductoGravado.TASA_ISV` | Cumplido |
| Producto exento 0 % ISV | `ProductoExento.calcularImpuesto()` | Cumplido |
| Perecedero 15 % ISV | `ProductoPerecedero.TASA_ISV` | Cumplido |
| Perecedero 20 % descuento con 3 dias o menos | `ProductoPerecedero.calcularDescuento()` | Cumplido |
| No vender mas que la existencia | `VentaServicio.registrarVenta()` y `VentaDAO` | Cumplido |
| No vender perecedero vencido | `VentaServicio.registrarVenta()` | Cumplido |
| Existencia nunca negativa | Validacion + `CHECK (existencia >= 0)` + `UPDATE ... WHERE existencia >= ?` | Cumplido |
| No eliminar producto con ventas | `ProductoServicio.eliminar()` + llave foranea | Cumplido |
| No eliminar proveedor con productos | `ProveedorServicio.eliminar()` + llave foranea | Cumplido |
| No eliminar categoria con productos | `CategoriaServicio.eliminar()` + llave foranea | Cumplido |
| Ventana MDI con `JFrame` | `vista/MainFrame.java` | Cumplido |
| `JDesktopPane` | `MainFrame.escritorio` | Cumplido |
| `JMenuBar` | `MainFrame.crearMenu()` | Cumplido |
| `JInternalFrame` | `MainFrame.abrirModulo()` | Cumplido |
| CRUD de categorias con `JTable` | `vista/CategoriaPanel.java`, `CategoriaDialog.java` | Cumplido |
| CRUD de proveedores con `JTable` | `vista/ProveedorPanel.java`, `ProveedorDialog.java` | Cumplido |
| CRUD de productos por tipo con `JTable` | `vista/ProductoPanel.java`, `ProductoDialog.java` | Cumplido |
| Entrada de mercaderia aumenta existencia | `EntradaPanel`, `EntradaServicio`, `EntradaInventarioDAO` | Cumplido |
| Venta con varios productos | `VentaPanel`, `Venta`, `DetalleVenta` | Cumplido |
| Subtotal, impuesto y total | `Venta.recalcularTotales()`, `DetalleVenta` | Cumplido |
| Descuento de existencia al vender | `VentaDAO.guardar()` | Cumplido |
| Consulta de ventas del dia | `ConsultaPanel`, `VentaDAO.listarDelDia()` | Cumplido |
| Consulta de baja existencia | `ProductoDAO.listarBajaExistencia()` | Cumplido |
| Consulta de proximos a vencer | `ProductoDAO.listarProximosAVencer()` | Cumplido |
| Consulta de vencidos | `ProductoDAO.listarVencidos()` | Cumplido |
| GET a Open Food Facts por codigo | `OpenFoodFactsCliente` | Cumplido |
| Llenar nombre y marca desde la API | `ProductoDialog.buscarEnOpenFoodFacts()` | Cumplido |
| POST del cierre diario | `JsonPlaceholderCliente.publicarCierre()` | Cumplido |
| Demostracion de PUT | `JsonPlaceholderCliente.putPrueba()` | Cumplido |
| Demostracion de DELETE | `JsonPlaceholderCliente.deletePrueba()` | Cumplido |
| Error de codigo HTTP | `ClienteHttp.validarCodigo()`, boton de HTTP 404 | Cumplido |
| Error sin Internet | `ClienteHttp.enviar()` con `ConnectException` e `IOException` | Cumplido |
| Error de tiempo de espera | `ClienteHttp` con `HttpTimeoutException` | Cumplido |
| Error de JSON invalido | `ClienteHttp.parsear()` | Cumplido |
| Error de campos faltantes | `JsonPlaceholderCliente.validarCampos()` | Cumplido |
| `PreparedStatement` | Todos los DAO | Cumplido |
| `try-with-resources` | Todos los DAO y la conexion | Cumplido |
| Transaccion con `commit` y `rollback` | `VentaDAO`, `EntradaInventarioDAO` | Cumplido |
| `PRAGMA foreign_keys` | `ConexionSQLite.conectar()` | Cumplido |
| `Repositorio<T, ID>` generico | `dao/Repositorio.java` | Cumplido |
| `List` y `Map` genericos | `VentaServicio`, `EntradaInventarioDAO`, vistas | Cumplido |
| Lambda o `stream` | `ProductoDAOTest`, `ConsultaPanel`, listeners de Swing | Cumplido |
| Excepciones personalizadas | Paquete `excepciones` | Cumplido |
| `HttpClient` | `integracion/ClienteHttp.java` | Cumplido |
| Jackson Databind | `ClienteHttp`, `OpenFoodFactsCliente`, `JsonPlaceholderCliente` | Cumplido |
| SQLite JDBC | `lib/sqlite-jdbc-3.54.1.0.jar`, `ConexionSQLite` | Cumplido |
| 10 pruebas JUnit como minimo | 38 pruebas en `src/test/java` | Cumplido |
| Pruebas de DAO con SQLite temporal | `CategoriaDAOTest`, `ProductoDAOTest`, `VentaServicioTest`, `EntradaServicioTest` | Cumplido |
| Pruebas de JSON sin Internet | `OpenFoodFactsTest`, `JsonPlaceholderTest` | Cumplido |
| Proyecto Maven | `pom.xml` | Cumplido |
| Script SQL con 20 registros o mas | `sql/inventaplus.sql` (28 registros) | Cumplido |
| README | `README.md` | Cumplido |

## Datos de ejemplo del script

| Tabla | Registros |
|---|---|
| categoria | 4 |
| proveedor | 4 |
| producto | 12 |
| entrada_inventario | 3 |
| venta | 2 |
| detalle_venta | 3 |
| **Total** | **28** |

## Comandos para entregar

```bat
build.bat
run.bat
test.bat
```
