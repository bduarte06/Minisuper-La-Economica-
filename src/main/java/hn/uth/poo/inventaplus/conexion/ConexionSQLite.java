package hn.uth.poo.inventaplus.conexion;

import hn.uth.poo.inventaplus.excepciones.PersistenciaException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConexionSQLite {

    private static String rutaBaseDatos = "inventaplus.db";
    private static boolean driverCargado = false;

    private ConexionSQLite() {
    }

    public static void configurarRuta(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta de la base de datos no puede estar vacia.");
        }
        rutaBaseDatos = ruta.trim();
    }

    public static String getRutaBaseDatos() {
        return rutaBaseDatos;
    }

    public static Connection conectar() {
        cargarDriver();
        try {
            Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + rutaBaseDatos);
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute("PRAGMA foreign_keys = ON");
                sentencia.execute("PRAGMA busy_timeout = 5000");
            }
            return conexion;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo abrir la base de datos SQLite.", e);
        }
    }

    public static void inicializar() {
        cargarDriver();
        crearCarpetaSiHaceFalta();
        String script = leerScript();
        try (Connection conexion = conectar()) {
            ejecutarScript(conexion, script);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo preparar la base de datos.", e);
        }
    }

    private static void cargarDriver() {
        if (driverCargado) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
            driverCargado = true;
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("Falta la libreria sqlite-jdbc en la carpeta lib.", e);
        }
    }

    private static void crearCarpetaSiHaceFalta() {
        if (rutaBaseDatos.startsWith(":memory:")) {
            return;
        }
        Path ruta = Paths.get(rutaBaseDatos).toAbsolutePath();
        Path carpeta = ruta.getParent();
        if (carpeta != null) {
            try {
                Files.createDirectories(carpeta);
            } catch (IOException e) {
                throw new PersistenciaException("No se pudo crear la carpeta de la base de datos.", e);
            }
        }
    }

    private static String leerScript() {
        String texto = leerRecurso("/sql/inventaplus.sql");
        if (texto != null) {
            return texto;
        }
        String[] rutas = {
            "src/main/resources/sql/inventaplus.sql",
            "sql/inventaplus.sql"
        };
        for (String ruta : rutas) {
            Path path = Paths.get(ruta);
            if (Files.exists(path)) {
                try {
                    return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    throw new PersistenciaException("No se pudo leer el script SQL.", e);
                }
            }
        }
        throw new PersistenciaException("No se encontro el script sql/inventaplus.sql.");
    }

    private static String leerRecurso(String nombre) {
        try (InputStream entrada = ConexionSQLite.class.getResourceAsStream(nombre)) {
            if (entrada == null) {
                return null;
            }
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int leidos;
            while ((leidos = entrada.read(buffer)) != -1) {
                salida.write(buffer, 0, leidos);
            }
            return new String(salida.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el recurso SQL.", e);
        }
    }

    private static void ejecutarScript(Connection conexion, String script) throws SQLException {
        StringBuilder sinComentarios = new StringBuilder();
        String[] lineas = script.replace("\r\n", "\n").split("\n");
        for (String linea : lineas) {
            if (!linea.trim().startsWith("--")) {
                sinComentarios.append(linea).append('\n');
            }
        }
        String[] sentencias = sinComentarios.toString().split(";");
        try (Statement statement = conexion.createStatement()) {
            for (String sentencia : sentencias) {
                if (!sentencia.trim().isEmpty()) {
                    statement.execute(sentencia);
                }
            }
        }
    }
}

