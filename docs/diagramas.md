# Diagramas de InventaPlus

Los diagramas estan hechos con Mermaid. Se pueden ver en GitHub, en Visual Studio Code con la extension de Mermaid, o pegarlos en <https://mermaid.live>.

## 1. Diagrama de clases del modelo

```mermaid
classDiagram
    class Facturable {
        <<interface>>
        +calcularPrecioFinal() double
        +calcularDescuento() double
        +calcularImpuesto() double
    }

    class Producto {
        <<abstract>>
        -int id
        -String codigoBarra
        -String nombre
        -String marca
        -double precio
        -int existencia
        -Categoria categoria
        -Proveedor proveedor
        +getTipo() TipoProducto
        +getFechaVencimiento() LocalDate
        +getDiasParaVencer() Long
        +estaVencido() boolean
    }

    class ProductoGravado {
        +TASA_ISV = 0.15
        +calcularPrecioFinal() double
    }

    class ProductoExento {
        +calcularPrecioFinal() double
    }

    class ProductoPerecedero {
        -LocalDate fechaVencimiento
        +DESCUENTO_PRONTO_VENCIMIENTO = 0.20
        +calcularPrecioFinal() double
        +getDiasParaVencer() Long
        +estaVencido() boolean
    }

    class Categoria {
        -int id
        -String nombre
        -String descripcion
        -List~Producto~ productos
    }

    class Proveedor {
        -int id
        -String nombre
        -String telefono
        -String correo
        -String direccion
        -List~Producto~ productos
    }

    class DetalleVenta {
        -Producto producto
        -int cantidad
        -double subtotal
        -double descuento
        -double impuesto
        -double total
    }

    class Venta {
        -int numero
        -LocalDateTime fecha
        -List~DetalleVenta~ detalles
        -double subtotal
        -double descuento
        -double impuesto
        -double total
        +agregarDetalle(DetalleVenta) void
    }

    Facturable <|.. Producto
    Producto <|-- ProductoGravado
    Producto <|-- ProductoExento
    Producto <|-- ProductoPerecedero
    Categoria "1" o-- "0..*" Producto
    Proveedor "1" o-- "0..*" Producto
    Venta "1" *-- "1..*" DetalleVenta
    DetalleVenta "1" --> "1" Producto
```

En el codigo, `DetalleVenta` guarda el producto en una variable `Facturable` y llama a los metodos de la interfaz. Para calcular el precio no usa `if` ni `instanceof`.

## 2. Diagrama de capas

```mermaid
flowchart TD
    A[Vista Swing<br>JFrame, JDesktopPane, JInternalFrame, JTable] --> B[Controladores<br>ControladorInventario, ControladorVentas, ControladorRest]
    B --> C[Servicios<br>Reglas del negocio]
    C --> D[DAO<br>Repositorio genérico y JDBC]
    D --> E[(SQLite<br>inventaplus.db)]
    B --> F[Integración REST<br>ClienteHttp + Jackson]
    F --> G[Open Food Facts<br>GET]
    F --> H[JSONPlaceholder<br>POST, PUT, DELETE]
```

Cada capa habla con la que sigue. La vista no escribe SQL y el DAO no muestra mensajes en pantalla.

## 3. Modelo de la base de datos

```mermaid
erDiagram
    CATEGORIA ||--o{ PRODUCTO : tiene
    PROVEEDOR ||--o{ PRODUCTO : surte
    PRODUCTO ||--o{ ENTRADA_INVENTARIO : recibe
    PROVEEDOR ||--o{ ENTRADA_INVENTARIO : entrega
    VENTA ||--|{ DETALLE_VENTA : contiene
    PRODUCTO ||--o{ DETALLE_VENTA : aparece

    CATEGORIA {
        INTEGER id PK
        TEXT nombre UK
        TEXT descripcion
    }

    PROVEEDOR {
        INTEGER id PK
        TEXT nombre UK
        TEXT telefono
        TEXT correo
        TEXT direccion
    }

    PRODUCTO {
        INTEGER id PK
        TEXT codigo_barra UK
        TEXT nombre
        TEXT marca
        REAL precio
        INTEGER existencia
        TEXT tipo
        TEXT fecha_vencimiento
        INTEGER categoria_id FK
        INTEGER proveedor_id FK
    }

    ENTRADA_INVENTARIO {
        INTEGER id PK
        INTEGER producto_id FK
        INTEGER proveedor_id FK
        INTEGER cantidad
        REAL costo_unitario
        TEXT fecha
    }

    VENTA {
        INTEGER id PK
        TEXT fecha
        REAL subtotal
        REAL descuento
        REAL impuesto
        REAL total
    }

    DETALLE_VENTA {
        INTEGER id PK
        INTEGER venta_id FK
        INTEGER producto_id FK
        INTEGER cantidad
        REAL precio_unitario
        REAL subtotal
        REAL descuento
        REAL impuesto
        REAL total
    }
```

Reglas para borrar:

- `producto.categoria_id` usa `ON DELETE RESTRICT`.
- `producto.proveedor_id` usa `ON DELETE RESTRICT`.
- `detalle_venta.venta_id` usa `ON DELETE CASCADE`.
- `detalle_venta.producto_id` usa `ON DELETE RESTRICT`.

## 4. Secuencia de una venta

```mermaid
sequenceDiagram
    actor Usuario
    participant Vista as VentaPanel
    participant Control as ControladorVentas
    participant Servicio as VentaServicio
    participant ProdDAO as ProductoDAO
    participant VentaDAO as VentaDAO
    participant BD as SQLite

    Usuario->>Vista: Agrega productos al carrito
    Usuario->>Vista: Presiona Registrar venta
    Vista->>Control: registrarVenta(detalles)
    Control->>Servicio: registrarVenta(carrito)
    Servicio->>Servicio: Junta cantidades en un Map
    loop Por cada producto
        Servicio->>ProdDAO: buscarPorId(id)
        ProdDAO->>BD: SELECT con PreparedStatement
        BD-->>ProdDAO: Datos del producto
        ProdDAO-->>Servicio: Producto
        Servicio->>Servicio: Valida vencido y existencia
        Servicio->>Servicio: new DetalleVenta (polimorfismo)
    end
    Servicio->>VentaDAO: guardar(venta)
    VentaDAO->>BD: BEGIN (autoCommit false)
    VentaDAO->>BD: INSERT venta
    loop Por cada detalle
        VentaDAO->>BD: INSERT detalle_venta
        VentaDAO->>BD: UPDATE producto SET existencia = existencia - ?
    end
    alt Todo correcto
        VentaDAO->>BD: COMMIT
        VentaDAO-->>Servicio: Venta guardada
        Servicio-->>Control: Venta
        Control-->>Vista: Venta
        Vista-->>Usuario: Mensaje con el total
    else Falta existencia o error
        VentaDAO->>BD: ROLLBACK
        VentaDAO-->>Servicio: PersistenciaException
        Servicio-->>Vista: Mensaje de error
        Vista-->>Usuario: No se desconto nada
    end
```

## 5. Secuencia de la integracion REST

```mermaid
sequenceDiagram
    actor Usuario
    participant Vista as RestPanel
    participant Control as ControladorRest
    participant Api as OpenFoodFactsCliente
    participant Http as ClienteHttp
    participant Servidor as Open Food Facts

    Usuario->>Vista: Escribe 737628064502 y presiona Buscar
    Vista->>Control: buscarEnOpenFoodFacts(codigo)
    Control->>Api: buscarPorCodigo(codigo)
    Api->>Api: Valida que sean 8 a 14 digitos
    Api->>Http: obtenerJson(url)
    Http->>Servidor: GET con HttpClient
    alt Respuesta 200 con JSON
        Servidor-->>Http: JSON
        Http->>Http: ObjetoMapper.readTree
        Http-->>Api: JsonNode
        Api->>Api: convertir y sacar nombre y marca
        Api-->>Control: ProductoExterno
        Control-->>Vista: ProductoExterno
        Vista-->>Usuario: Llena nombre y marca
    else Sin Internet o tiempo agotado
        Http-->>Api: ApiException
        Api-->>Vista: Mensaje claro
        Vista-->>Usuario: Puede escribir los datos a mano
    end
```

## 6. Flujo de estados de un producto perecedero

```mermaid
stateDiagram-v2
    [*] --> Normal: Faltan mas de 3 dias
    Normal --> ProntoAVencer: Faltan 3 dias o menos
    ProntoAVencer --> Vencido: Pasa la fecha
    Normal --> Vencido: Pasa la fecha
    ProntoAVencer --> Normal: Se corrige la fecha
    Normal: Precio + 15 % ISV
    ProntoAVencer: 20 % descuento + 15 % ISV
    Vencido: No se puede vender
```

## 7. Estructura de paquetes

```mermaid
flowchart LR
    app --> vista
    app --> servicio
    app --> dao
    app --> integracion
    vista --> controlador
    controlador --> servicio
    controlador --> integracion
    servicio --> dao
    servicio --> modelo
    dao --> conexion
    dao --> modelo
    dao --> excepciones
    integracion --> excepciones
    vista --> modelo
    vista --> excepciones
```
