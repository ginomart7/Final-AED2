package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrica de conexiones JDBC puras hacia MySQL / MariaDB.
 * Lee las credenciales desde el archivo local db.properties (no versionado)
 * o desde variables de entorno (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD).
 * Cada invocacion a getConnection() devuelve una conexion nueva pensada
 * para usarse dentro de bloques try-with-resources.
 */
public final class ConexionBD {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DATABASE = "dietetica_vida_natural_bd";

    private static final Properties CONFIG = cargarConfiguracion();

    private static final String HOST = obtenerPropiedad("db.host", "DB_HOST", DEFAULT_HOST);
    private static final String PORT = obtenerPropiedad("db.port", "DB_PORT", DEFAULT_PORT);
    private static final String DATABASE = obtenerPropiedad("db.name", "DB_NAME", DEFAULT_DATABASE);
    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Argentina/Buenos_Aires";

    private static final String USER = obtenerPropiedad("db.user", "DB_USER", "");
    private static final String PASSWORD = obtenerPropiedad("db.password", "DB_PASSWORD", "");

    private ConexionBD() {
        // Clase utilitaria: no instanciable
    }

    private static Properties cargarConfiguracion() {
        Properties props = new Properties();
        String[] rutasCandidatas = {
            "db.properties",
            "DieteticaVidaNatural/db.properties"
        };

        for (String ruta : rutasCandidatas) {
            File archivo = new File(ruta);
            if (archivo.isFile()) {
                try (InputStream in = new FileInputStream(archivo)) {
                    props.load(in);
                    return props;
                } catch (IOException e) {
                    System.err.println("No se pudo leer " + ruta + ": " + e.getMessage());
                }
            }
        }

        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer db.properties del classpath: " + e.getMessage());
        }

        return props;
    }

    private static String obtenerPropiedad(String claveProp, String claveEnv, String valorPorDefecto) {
        String valor = CONFIG.getProperty(claveProp);
        if (valor != null && !valor.trim().isEmpty()) {
            return valor.trim();
        }
        String env = System.getenv(claveEnv);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        return valorPorDefecto;
    }

    /**
     * Abre y devuelve una nueva conexion JDBC.
     *
     * @return conexion activa a la base de datos
     * @throws SQLException si falla la conexion
     */
    public static Connection getConnection() throws SQLException {
        if (USER.isEmpty()) {
            throw new SQLException(
                "Credenciales de base de datos no configuradas. Copie db.properties.example a db.properties y complete db.user y db.password."
            );
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Permite verificar rapidamente si la base de datos responde.
     *
     * @return true si la conexion fue exitosa
     */
    public static boolean probarConexion() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
            return false;
        }
    }
}
