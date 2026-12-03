package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.Categoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoriaDAOTest {

    @TempDir
    Path carpeta;

    private CategoriaDAO dao;

    @BeforeEach
    void prepararBase() {
        ConexionSQLite.configurarRuta(carpeta.resolve("categorias.db").toString());
        ConexionSQLite.inicializar();
        dao = new CategoriaDAO();
    }

    @Test
    void guardarBuscarActualizarYEliminar() {
        Categoria nueva = new Categoria(0, "Limpieza", "Jabon y detergente");
        dao.guardar(nueva);
        assertTrue(nueva.getId() > 0);

        Categoria encontrada = dao.buscarPorId(nueva.getId());
        assertNotNull(encontrada);
        assertEquals("Limpieza", encontrada.getNombre());

        encontrada.setDescripcion("Productos de limpieza");
        dao.actualizar(encontrada);
        assertEquals("Productos de limpieza", dao.buscarPorId(nueva.getId()).getDescripcion());

        dao.eliminar(nueva.getId());
        assertNull(dao.buscarPorId(nueva.getId()));
    }

    @Test
    void listaIncluyeLasCategoriasDeEjemplo() {
        List<Categoria> categorias = dao.listar();
        assertTrue(categorias.size() >= 4);
        assertEquals("Abarrotes", categorias.get(0).getNombre());
    }

    @Test
    void noPermiteDosCategoriasConElMismoNombre() {
        Categoria repetida = new Categoria(0, "Abarrotes", "Repetida");
        PersistenciaException error = assertThrows(PersistenciaException.class, () -> dao.guardar(repetida));
        assertTrue(error.getMessage().toLowerCase().contains("existe"));
    }
}

