package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.EntradaInventario;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntradaInventarioDAO {

    public int registrar(EntradaInventario entrada) {
        String insertar = "INSERT INTO entrada_inventario "
                + "(producto_id, proveedor_id, cantidad, costo_unitario, fecha) VALUES (?, ?, ?, ?, ?)";
        String actualizar = "UPDATE producto SET existencia = existencia + ? WHERE id = ?";
        String consultar = "SELECT existencia FROM producto WHERE id = ?";

        try (Connection conexion = ConexionSQLite.conectar()) {
            conexion.setAutoCommit(false);
            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(insertar, Statement.RETURN_GENERATED_KEYS)) {
                    sentencia.setInt(1, entrada.getProducto().getId());
                    sentencia.setInt(2, entrada.getProveedor().getId());
                    sentencia.setInt(3, entrada.getCantidad());
                    sentencia.setDouble(4, entrada.getCostoUnitario());
                    sentencia.setString(5, entrada.getFecha().toString());
                    sentencia.executeUpdate();
                    try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                        if (llaves.next()) {
                            entrada.setId(llaves.getInt(1));
                        }
                    }
                }

                try (PreparedStatement sentencia = conexion.prepareStatement(actualizar)) {
                    sentencia.setInt(1, entrada.getCantidad());
                    sentencia.setInt(2, entrada.getProducto().getId());
                    if (sentencia.executeUpdate() == 0) {
                        throw new SQLException("No existe el producto.");
                    }
                }

                int nuevaExistencia = 0;
                try (PreparedStatement sentencia = conexion.prepareStatement(consultar)) {
                    sentencia.setInt(1, entrada.getProducto().getId());
                    try (ResultSet rs = sentencia.executeQuery()) {
                        if (rs.next()) {
                            nuevaExistencia = rs.getInt(1);
                        }
                    }
                }
                conexion.commit();
                return nuevaExistencia;
            } catch (SQLException e) {
                conexion.rollback();
                throw new PersistenciaException("No se pudo registrar la entrada. No se cambio la existencia.", e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar la entrada de mercaderia.", e);
        }
    }

    public List<EntradaInventario> listarRecientes(int limite) {
        String sql = "SELECT id, producto_id, proveedor_id, cantidad, costo_unitario, fecha "
                + "FROM entrada_inventario ORDER BY fecha DESC, id DESC LIMIT ?";
        List<EntradaInventario> lista = new ArrayList<>();

        Map<Integer, Producto> productos = new HashMap<>();
        for (Producto producto : new ProductoDAO().listar()) {
            productos.put(producto.getId(), producto);
        }
        Map<Integer, Proveedor> proveedores = new HashMap<>();
        for (Proveedor proveedor : new ProveedorDAO().listar()) {
            proveedores.put(proveedor.getId(), proveedor);
        }

        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, limite);
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    Producto producto = productos.get(rs.getInt("producto_id"));
                    Proveedor proveedor = proveedores.get(rs.getInt("proveedor_id"));
                    if (producto != null && proveedor != null) {
                        lista.add(new EntradaInventario(
                                rs.getInt("id"),
                                producto,
                                proveedor,
                                rs.getInt("cantidad"),
                                rs.getDouble("costo_unitario"),
                                LocalDate.parse(rs.getString("fecha"))));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer el historial de entradas.", e);
        }
    }
}

