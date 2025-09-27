package com.servidor.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuración de la base de datos para conexión a Google Cloud VM
 * Maneja la conexión y configuración de MySQL en Ubuntu
 */
public class DatabaseConfig {

    // Configuración por defecto (puedes cambiar estos valores)
    private static final String DEFAULT_HOST = "35.225.72.118";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DATABASE = "crud_app";
    private static final String DEFAULT_USERNAME = "tony";
    private static final String DEFAULT_PASSWORD = "12345678";

    // Variables de configuración
    private static String DB_URL;
    private static String DB_USERNAME;
    private static String DB_PASSWORD;
    private static String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Configuración de conexión optimizada para Google Cloud
    private static final int CONNECTION_TIMEOUT = 15; // segundos
    private static final int SOCKET_TIMEOUT = 60; // segundos
    private static final int MAX_RECONNECT_ATTEMPTS = 3;

    static {
        // Cargar configuración al inicializar la clase
        loadConfiguration();
    }

    /**
     * Carga la configuración desde el archivo properties o usa valores por defecto
     */
    private static void loadConfiguration() {
        Properties props = new Properties();

        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (input != null) {
                props.load(input);
                System.out.println("✓ Archivo database.properties cargado");

                // Cargar desde archivo properties
                String host = props.getProperty("db.host", DEFAULT_HOST);
                String port = props.getProperty("db.port", DEFAULT_PORT);
                String database = props.getProperty("db.database", DEFAULT_DATABASE);

                DB_URL = buildConnectionUrl(host, port, database);
                DB_USERNAME = props.getProperty("db.username", DEFAULT_USERNAME);
                DB_PASSWORD = props.getProperty("db.password", DEFAULT_PASSWORD);

            } else {
                System.out.println("⚠ Archivo database.properties no encontrado, usando configuración por defecto");
                useDefaultConfiguration();
            }

        } catch (IOException e) {
            System.err.println("⚠ Error al cargar database.properties: " + e.getMessage());
            useDefaultConfiguration();
        }

        System.out.println("Configuración de BD:");
        System.out.println("  URL: " + DB_URL);
        System.out.println("  Usuario: " + DB_USERNAME);
    }

    /**
     * Usa la configuración por defecto
     */
    private static void useDefaultConfiguration() {
        DB_URL = buildConnectionUrl(DEFAULT_HOST, DEFAULT_PORT, DEFAULT_DATABASE);
        DB_USERNAME = DEFAULT_USERNAME;
        DB_PASSWORD = DEFAULT_PASSWORD;
    }

    /**
     * Construye la URL de conexión con parámetros optimizados para Google Cloud
     */
    private static String buildConnectionUrl(String host, String port, String database) {
        return String.format(
                "jdbc:mysql://%s:%s/%s?" +
                        "useSSL=false&" +
                        "allowPublicKeyRetrieval=true&" +
                        "serverTimezone=UTC&" +
                        "connectTimeout=%d&" +
                        "socketTimeout=%d&" +
                        "autoReconnect=true&" +
                        "useUnicode=true&" +
                        "characterEncoding=UTF-8&" +
                        "maxReconnects=3&" +
                        "initialTimeout=2&" +
                        "allowMultiQueries=false",
                host, port, database, CONNECTION_TIMEOUT * 1000, SOCKET_TIMEOUT * 1000
        );
    }

    /**
     * Obtiene una conexión a la base de datos con reintentos automáticos
     * @return Connection objeto de conexión
     * @throws SQLException si hay error en la conexión después de todos los reintentos
     */
    public static Connection getConnection() throws SQLException {
        SQLException lastException = null;

        for (int attempt = 1; attempt <= MAX_RECONNECT_ATTEMPTS; attempt++) {
            try {
                // Cargar el driver de MySQL
                Class.forName(DB_DRIVER);

                System.out.println("Intentando conexión a: " + maskPassword(DB_URL));

                // Establecer conexión
                Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

                // Verificar que la conexión esté activa
                if (conn != null && !conn.isClosed() && conn.isValid(5)) {
                    if (attempt > 1) {
                        System.out.println("✓ Conexión establecida en intento " + attempt);
                    } else {
                        System.out.println("✓ Conexión establecida exitosamente");
                    }
                    return conn;
                } else {
                    throw new SQLException("La conexión no es válida o se cerró inesperadamente");
                }

            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL no encontrado: " + e.getMessage() +
                        ". Asegúrate de tener mysql-connector-java en el classpath", e);
            } catch (SQLException e) {
                lastException = e;
                System.err.println("⚠ Intento " + attempt + "/" + MAX_RECONNECT_ATTEMPTS +
                        " falló: " + e.getMessage());

                // Si es el último intento, no esperar
                if (attempt < MAX_RECONNECT_ATTEMPTS) {
                    try {
                        int waitTime = 2000 * attempt; // Espera incremental: 2s, 4s, 6s
                        System.out.println("  Esperando " + (waitTime/1000) + " segundos antes del siguiente intento...");
                        Thread.sleep(waitTime);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new SQLException("Conexión interrumpida durante reintento", ie);
                    }
                }
            }
        }

        // Si llegamos aquí, todos los intentos fallaron
        String errorMsg = String.format(
                "No se pudo establecer conexión después de %d intentos.\n\n" +
                        "Verifica:\n" +
                        "• Que la VM de Google Cloud esté ejecutándose\n" +
                        "• Que MySQL esté activo: sudo systemctl status mysql\n" +
                        "• Las reglas de firewall para el puerto 3306\n" +
                        "• La configuración en database.properties\n" +
                        "• La conectividad de red\n\n" +
                        "Último error: %s",
                MAX_RECONNECT_ATTEMPTS,
                lastException != null ? lastException.getMessage() : "Desconocido"
        );

        throw new SQLException(errorMsg, lastException);
    }

    /**
     * Prueba la conexión a la base de datos
     * @return true si la conexión es exitosa
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            boolean isValid = conn != null && !conn.isClosed() && conn.isValid(3);
            if (isValid) {
                System.out.println("✓ Test de conexión exitoso");
            } else {
                System.err.println("✗ Test de conexión falló: conexión inválida");
            }
            return isValid;
        } catch (SQLException e) {
            System.err.println("✗ Test de conexión falló: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cierra una conexión de forma segura
     * @param conn conexión a cerrar
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("✓ Conexión cerrada correctamente");
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    /**
     * Enmascara la contraseña en la URL para logs seguros
     */
    private static String maskPassword(String url) {
        // No mostramos la URL completa para evitar exponer la IP en logs
        if (url.contains("@")) {
            return "jdbc:mysql://[HOST_OCULTO]/[DATABASE]?[PARAMS]";
        }
        return url.replaceAll("password=[^&]*", "password=****");
    }

    /**
     * Obtiene información sobre la configuración actual (sin datos sensibles)
     */
    public static String getConfigInfo() {
        return String.format(
                "Configuración de Base de Datos:\n" +
                        "- Driver: %s\n" +
                        "- Usuario: %s\n" +
                        "- Timeout de conexión: %d segundos\n" +
                        "- Timeout de socket: %d segundos\n" +
                        "- Máximo de reintentos: %d",
                DB_DRIVER, DB_USERNAME, CONNECTION_TIMEOUT, SOCKET_TIMEOUT, MAX_RECONNECT_ATTEMPTS
        );
    }

    // Getters para acceder a la configuración (sin exponer datos sensibles)
    public static String getDbUrl() { return maskPassword(DB_URL); }
    public static String getDbUsername() { return DB_USERNAME; }
    public static String getDbDriver() { return DB_DRIVER; }
    public static int getConnectionTimeout() { return CONNECTION_TIMEOUT; }
    public static int getMaxReconnectAttempts() { return MAX_RECONNECT_ATTEMPTS; }
}