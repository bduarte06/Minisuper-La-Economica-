package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO implements Repositorio<Categoria, Integer> {

    @Override
    public List<Categoria> listar() {
        String sql = "SELECT id, nombre, descripcion FROM categoria ORDER BY nombre";
        List<Categoria> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet rs = sentencia.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las categorias.", e);
        }
    }

    @Override
    public Categoria buscarPorId(Integer id) {
        String sql = "SELECT id, nombre, descripcion FROM categoria WHERE id = ?";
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
            throw new PersistenciaException("No se pudo buscar la categoria.", e);
        }
    }

    @Override
    public void guardar(Categoria categoria) {
        String sql = "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    categoria.setId(llaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traducir(e, "No se pudo guardar la categoria.");
        }
    }

    @Override
    public void actualizar(Categoria categoria) {
        String sql = "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion());
            sentencia.setInt(3, categoria.getId());
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo actualizar la categoria.");
        }
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM categoria WHERE id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw traducir(e, "No se pudo eliminar la categoria.");
        }
    }

    public int contarProductos(int categoriaId) {
        String sql = "SELECT COUNT(*) FROM producto WHERE categoria_id = ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, categoriaId);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar los productos de la categoria.", e);
        }
    }

    public boolean existeNombre(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM categoria WHERE nombre = ? AND id <> ?";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, nombre);
            sentencia.setInt(2, idExcluir);
            try (ResultSet rs = sentencia.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo revisar el nombre de la categoria.", e);
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"));
    }

    private PersistenciaException traducir(SQLException e, String mensaje) {
        String detalle = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (detalle.contains("unique")) {
            return new PersistenciaException("Ya existe una categoria con ese nombre.", e);
        }
        if (detalle.contains("foreign key") || detalle.contains("constraint")) {
            return new PersistenciaException("No se puede eliminar la categoria porque tiene productos asociados.", e);
        }
        return new PersistenciaException(mensaje, e);
    }
}

