package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.Categoria;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ProductoExento;
import hn.uth.poo.inventaplus.modelo.ProductoGravado;
import hn.uth.poo.inventaplus.modelo.ProductoPerecedero;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO implements Repositorio<Producto, Integer> {

    private static final String SELECT_BASE =
            "SELECT p.id, p.codigo_barra, p.nombre, p.marca, p.precio, p.existencia, p.tipo, "
            + "p.fecha_vencimiento, p.categoria_id, p.proveedor_id, "
            + "c.nombre AS categoria_nombre, c.descripcion AS categoria_descripcion, "
            + "pr.nombre AS proveedor_nombre, pr.telefono AS proveedor_telefono, "
            + "pr.correo AS proveedor_correo, pr.direccion AS proveedor_direccion "
            + "FROM producto p "
            + "JOIN categoria c ON c.id = p.categoria_id "
            + "LEFT JOIN proveedor pr ON pr.id = p.proveedor_id ";

    @Override
    public List<Producto> listar() {
        String sql = SELECT_BASE + "ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los productos.", e);
        }
    }

    @Override
    public Producto buscarPorId(Integer id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet rs = sentencia.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el producto.", e);
        }
    }

    public Producto buscarPorCodigo(String codigoBarra) {
        String sql = SELECT_BASE + "WHERE p.codigo_barra = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigoBarra);
            try (ResultSet rs = sentencia.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el codigo de barras.", e);
        }
    }

    @Override
    public void guardar(Producto producto) {
        String sql = "INSERT INTO producto (codigo_barra, nombre, marca, precio, existencia, tipo, "
                + "fecha_vencimiento, categoria_id, proveedor_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            llenarSentencia(sentencia, producto);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    producto.setId(llaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo guardar el producto.");
        }
    }

    @Override
    public void actualizar(Producto producto) {
        String sql = "UPDATE producto SET codigo_barra = ?, nombre = ?, marca = ?, precio = ?, "
                + "existencia = ?, tipo = ?, fecha_vencimiento = ?, categoria_id = ?, proveedor_id = ? "
                + "WHERE id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            llenarSentencia(sentencia, producto);
            sentencia.setInt(10, producto.getId());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo actualizar el producto.");
        }
    }

    private void llenarSentencia(PreparedStatement sentencia, Producto producto) throws SQLException {
        sentencia.setString(1, producto.getCodigoBarra());
        sentencia.setString(2, producto.getNombre());
        sentencia.setString(3, producto.getMarca());
        sentencia.setDouble(4, producto.getPrecio());
        sentencia.setInt(5, producto.getExistencia());
        sentencia.setString(6, producto.getTipo().name());
        if (producto.getFechaVencimiento() == null) {
            sentencia.setString(7, null);
        } else {
            sentencia.setString(7, producto.getFechaVencimiento().toString());
        }
        sentencia.setInt(8, producto.getCategoria().getId());
        if (producto.getProveedor() == null || producto.getProveedor().getId() <= 0) {
            sentencia.setNull(9, java.sql.Types.INTEGER);
        } else {
            sentencia.setInt(9, producto.getProveedor().getId());
        }
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM producto WHERE id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo eliminar el producto.");
        }
    }

    public boolean existeCodigo(String codigoBarra, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM producto WHERE codigo_barra = ? AND id <> ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigoBarra);
            sentencia.setInt(2, idExcluir);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo revisar el codigo de barras.", e);
        }
    }

    public int contarVentas(int productoId) {
        String sql = "SELECT COUNT(*) FROM detalle_venta WHERE producto_id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, productoId);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar las ventas del producto.", e);
        }
    }

    public int contarEntradas(int productoId) {
        String sql = "SELECT COUNT(*) FROM entrada_inventario WHERE producto_id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, productoId);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar las entradas del producto.", e);
        }
    }

    public List<Producto> listarBajaExistencia(int limite) {
        String sql = SELECT_BASE + "WHERE p.existencia <= ? ORDER BY p.existencia ASC, p.nombre ASC";
        List<Producto> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, limite);
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la baja existencia.", e);
        }
    }

    public List<Producto> listarProximosAVencer(int dias) {
        String sql = SELECT_BASE + "WHERE p.fecha_vencimiento IS NOT NULL "
                + "AND p.fecha_vencimiento >= ? AND p.fecha_vencimiento <= ? "
                + "ORDER BY p.fecha_vencimiento ASC, p.nombre ASC";
        LocalDate hoy = LocalDate.now();
        List<Producto> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, hoy.toString());
            sentencia.setString(2, hoy.plusDays(dias).toString());
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar los proximos vencimientos.", e);
        }
    }

    public List<Producto> listarVencidos() {
        String sql = SELECT_BASE + "WHERE p.fecha_vencimiento IS NOT NULL AND p.fecha_vencimiento < ? "
                + "ORDER BY p.fecha_vencimiento ASC, p.nombre ASC";
        List<Producto> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, LocalDate.now().toString());
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar los productos vencidos.", e);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        int categoriaId = rs.getInt("categoria_id");
        String categoriaNombre = rs.getString("categoria_nombre");
        String categoriaDescripcion = rs.getString("categoria_descripcion");
        Categoria categoria = new Categoria(categoriaId, categoriaNombre, categoriaDescripcion);

        int proveedorId = rs.getInt("proveedor_id");
        Proveedor proveedor = null;
        if (!rs.wasNull()) {
            proveedor = new Proveedor(proveedorId,
                    rs.getString("proveedor_nombre"),
                    rs.getString("proveedor_telefono"),
                    rs.getString("proveedor_correo"),
                    rs.getString("proveedor_direccion"));
        }

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo_barra");
        String nombre = rs.getString("nombre");
        String marca = rs.getString("marca");
        double precio = rs.getDouble("precio");
        int existencia = rs.getInt("existencia");
        String tipo = rs.getString("tipo");

        if ("PERECEDERO".equals(tipo)) {
            String fechaTexto = rs.getString("fecha_vencimiento");
            if (fechaTexto == null || fechaTexto.trim().isEmpty()) {
                throw new PersistenciaException("El producto perecedero " + nombre + " no tiene fecha de vencimiento.");
            }
            LocalDate fecha = LocalDate.parse(fechaTexto);
            return new ProductoPerecedero(id, codigo, nombre, marca, precio, existencia,
                    categoria, proveedor, fecha);
        }
        if ("EXENTO".equals(tipo)) {
            return new ProductoExento(id, codigo, nombre, marca, precio, existencia, categoria, proveedor);
        }
        return new ProductoGravado(id, codigo, nombre, marca, precio, existencia, categoria, proveedor);
    }

    private PersistenciaException traducir(SQLException e, String mensaje) {
        String detalle = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (detalle.contains("unique")) {
            return new PersistenciaException("Ya existe un producto con ese codigo de barras.", e);
        }
        if (detalle.contains("foreign key") || detalle.contains("constraint")) {
            return new PersistenciaException("No se puede eliminar el producto porque aparece en ventas o entradas.", e);
        }
        return new PersistenciaException(mensaje, e);
    }
}

