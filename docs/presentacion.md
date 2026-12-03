# Presentacion - InventaPlus

Guion para 10 a 12 diapositivas. Cada diapositiva tiene el texto que se pone en pantalla y lo que se dice.

## Diapositiva 1: Portada

Texto:

- InventaPlus
- Sistema de inventario y ventas
- Minisuper La Economica
- Proyecto de Programacion Orientada a Objetos - UTH
- Nombre del estudiante
- Fecha

Se dice:

"Buenos dias. Voy a presentar InventaPlus, un programa de escritorio para controlar el inventario y las ventas de Minisuper La Economica."

## Diapositiva 2: Problema y solucion

Texto:

- El minisuper lleva el inventario en cuadernos.
- Es dificil saber que falta y que esta por vencer.
- Las cuentas del ISV y los descuentos se hacen a mano.

Solucion:

- Un programa que registra productos, entradas y ventas.
- Calcula los precios automaticamente.
- Avisa la baja existencia y los vencimientos.

Se dice:

"El control manual se presta a errores. InventaPlus guarda todo en una base de datos y calcula los precios solo."

## Diapositiva 3: Objetivos

Texto:

- Aplicar POO en un caso real.
- Controlar el inventario y las ventas.
- Calcular el ISV y los descuentos con polimorfismo.
- Guardar los datos en SQLite.
- Usar APIs con HttpClient y Jackson.
- Probar el sistema con JUnit.

Se dice:

"El objetivo es que el programa funcione y que se vean la herencia, las interfaces, el polimorfismo, las excepciones, los genericos y las transacciones."

## Diapositiva 4: Tecnologias

Texto:

- Java 11 o superior
- Swing (JFrame, JDesktopPane, JInternalFrame, JTable)
- SQLite + JDBC
- HttpClient
- Jackson Databind
- JUnit 5
- Maven opcional

Se dice:

"Todo esta en Java. La base es SQLite porque no hay que instalar un servidor. Las librerias van en la carpeta lib, asi que el proyecto corre sin Maven."

## Diapositiva 5: Arquitectura

Texto:

```text
Vista Swing
    -> Controladores
        -> Servicios
            -> DAO
                -> SQLite

Controladores -> Integracion REST -> Open Food Facts / JSONPlaceholder
```

Se dice:

"Cada capa tiene su trabajo. La vista no escribe SQL, el DAO no muestra mensajes y los servicios tienen las reglas del negocio."

## Diapositiva 6: Modelo de productos

Texto:

```text
        Facturable (interfaz)
               |
           Producto (abstracta)
          /       |        \
   Gravado     Exento    Perecedero
   15 % ISV    0 % ISV   15 % ISV
                         20 % descuento
                         si faltan 3 dias o menos
```

Se dice:

"Producto es abstracta porque no existe un producto sin tipo. Cada subclase decide como calcular su precio. La venta solo usa la interfaz Facturable."

## Diapositiva 7: Reglas del negocio

Texto:

- No vender mas de la existencia.
- No vender perecederos vencidos.
- La existencia nunca queda negativa.
- No borrar productos que ya tienen ventas.
- No borrar proveedores con productos.
- No borrar categorias con productos.

Se dice:

"Estas reglas se revisan en el servicio. Tambien se protegen en la base con llaves foraneas y restricciones."

## Diapositiva 8: Base de datos

Texto:

- 6 tablas: categoria, proveedor, producto, entrada_inventario, venta y detalle_venta.
- Llaves foraneas activas con `PRAGMA foreign_keys = ON`.
- 28 registros de ejemplo.
- Transacciones al vender y al registrar entradas.

Se dice:

"Al guardar una venta se guarda la venta, se guardan los detalles y se baja la existencia. Si algo falla, se hace rollback y no queda nada a medias."

## Diapositiva 9: Demostracion en vivo

Texto:

1. Crear una categoria.
2. Crear un producto perecedero que vence en 2 dias.
3. Mostrar el descuento del 20 %.
4. Registrar una entrada de mercaderia.
5. Hacer una venta con dos productos.
6. Tratar de vender de mas y mostrar el error.
7. Tratar de vender el producto vencido.

Se dice:

"Ahora muestro el flujo completo. Primero el catalogo, despues la entrada de mercaderia y al final la venta."

## Diapositiva 10: Consultas

Texto:

- Ventas del dia y resumen.
- Baja existencia.
- Proximos a vencer.
- Productos vencidos.

Se dice:

"Estas consultas ayudan a decidir que pedir al proveedor y que productos hay que sacar."

## Diapositiva 11: Integracion REST

Texto:

- GET a Open Food Facts por codigo de barras.
- POST del cierre del dia a JSONPlaceholder.
- PUT y DELETE de prueba.
- Errores controlados: HTTP, sin Internet, tiempo de espera, JSON invalido y campos faltantes.

Codigo de prueba: `737628064502`

Se dice:

"Con HttpClient se hace el GET y con Jackson se lee el JSON. Si no hay Internet, el sistema avisa y el resto sigue funcionando."

## Diapositiva 12: Pruebas y cierre

Texto:

- 38 pruebas JUnit 5.
- Pruebas de DAO con base temporal.
- Pruebas de JSON sin Internet.
- Resultado: 38 aprobadas, 0 fallidas.

Cierre:

- POO aplicada en un caso real.
- Sistema funcionando y documentado.
- Base para nuevas funciones.

Se dice:

"Para terminar, las 38 pruebas pasan. El sistema cumple los requisitos y esta listo para seguir creciendo. Gracias, quedan las preguntas."

## Consejos para la presentacion

- Practique la demostracion al menos dos veces.
- Si no hay Internet durante la defensa, muestre primero las pruebas y los botones de error. El sistema no deja de funcionar.
- No lea las diapositivas. Use el texto como guia.
- Tenga a mano el README y la guia de defensa.
- Si el docente pide cambiar el precio de un producto, hagalo en vivo y muestre como cambia el precio final.
- Si pide ver el codigo, abra primero `Producto`, luego `ProductoPerecedero`, `Facturable`, `DetalleVenta` y `VentaDAO`.
