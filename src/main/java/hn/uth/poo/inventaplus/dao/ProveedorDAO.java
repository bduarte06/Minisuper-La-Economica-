package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO implements Repositorio<Proveedor, Integer> {

    @Override
    public List<Proveedor> listar() {
        String sql = "SELECT id, nombre, telefono, correo, direccion FROM proveedor ORDER BY nombre";
        List<Proveedor> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer los proveedores.", e);
        }
    }

    @Override
    public Proveedor buscarPorId(Integer id) {
        String sql = "SELECT id, nombre, telefono, correo, direccion FROM proveedor WHERE id = ?";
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
            throw new PersistenciaException("No se pudo buscar el proveedor.", e);
        }
    }

    @Override
    public void guardar(Proveedor proveedor) {
        String sql = "INSERT INTO proveedor (nombre, telefono, correo, direccion) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, proveedor.getNombre());
            sentencia.setString(2, proveedor.getTelefono());
            sentencia.setString(3, proveedor.getCorreo());
            sentencia.setString(4, proveedor.getDireccion());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    proveedor.setId(llaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo guardar el proveedor.");
        }
    }

    @Override
    public void actualizar(Proveedor proveedor) {
        String sql = "UPDATE proveedor SET nombre = ?, telefono = ?, correo = ?, direccion = ? WHERE id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, proveedor.getNombre());
            sentencia.setString(2, proveedor.getTelefono());
            sentencia.setString(3, proveedor.getCorreo());
            sentencia.setString(4, proveedor.getDireccion());
            sentencia.setInt(5, proveedor.getId());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo actualizar el proveedor.");
        }
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM proveedor WHERE id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo eliminar el proveedor.");
        }
    }

    public int contarProductos(int proveedorId) {
        String sql = "SELECT COUNT(*) FROM producto WHERE proveedor_id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, proveedorId);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar los productos del proveedor.", e);
        }
    }

    public boolean existeNombre(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM proveedor WHERE nombre = ? AND id <> ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nombre);
            sentencia.setInt(2, idExcluir);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo revisar el nombre del proveedor.", e);
        }
    }

    private Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(rs.getInt("id"), rs.getString("nombre"),
                rs.getString("telefono"), rs.getString("correo"), rs.getString("direccion"));
    }

    private PersistenciaException traducir(SQLException e, String mensaje) {
        String detalle = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (detalle.contains("unique")) {
            return new PersistenciaException("Ya existe un proveedor con ese nombre.", e);
        }
        if (detalle.contains("foreign key") || detalle.contains("constraint")) {
            return new PersistenciaException("No se puede eliminar el proveedor porque tiene productos asociados.", e);
        }
        return new PersistenciaException(mensaje, e);
    }
}

