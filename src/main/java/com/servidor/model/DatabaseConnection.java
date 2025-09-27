package com.servidor.model;

import com.servidor.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton para manejo centralizado de conexiones a la base de datos
 * Proporciona métodos para obtener conexiones y ejecutar operaciones básicas
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    // Constructor privado para Singleton
    private DatabaseConnection() {
        try {
            initializeConnection();
        } catch (SQLException e) {
            System.err.println("Error al inicializar DatabaseConnection: " + e.getMessage());
            throw new RuntimeException("No se pudo establecer conexión con la base de datos", e);
        }
    }

    /**
     * Obtiene la instancia única de DatabaseConnection
     * @return instancia singleton
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Inicializa la conexión con la base de datos
     */
    private void initializeConnection() throws SQLException {
        try {
            // Cargar driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Obtener conexión usando DatabaseConfig
            this.connection = DatabaseConfig.getConnection();

            // Crear tabla users si no existe
            createUsersTableIfNotExists();

            System.out.println("✓ DatabaseConnection inicializado correctamente");

        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado", e);
        }
    }

    /**
     * Obtiene una conexión activa a la base de datos
     * @return conexión MySQL
     * @throws SQLException si hay error en la conexión
     */
    public Connection getConnection() throws SQLException {
        // Verificar si la conexión está cerrada o es inválida
        if (connection == null || connection.isClosed() || !connection.isValid(5)) {
            System.out.println("Reconectando a la base de datos...");
            initializeConnection();
        }
        return connection;
    }

    /**
     * Crea la tabla users si no existe
     */
    private void createUsersTableIfNotExists() {
        // Reemplazar text block con concatenación de strings tradicional
        String createTableSQL = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "nombre VARCHAR(100) NOT NULL," +
                "email VARCHAR(150) NOT NULL UNIQUE," +
                "telefono VARCHAR(20)," +
                "fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "INDEX idx_email (email)," +
                "INDEX idx_nombre (nombre)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(createTableSQL);
            System.out.println("✓ Tabla 'users' verificada/creada correctamente");
        } catch (SQLException e) {
            System.err.println("⚠ Error al crear/verificar tabla users: " + e.getMessage());
        }
    }

    /**
     * Ejecuta una consulta de actualización (INSERT, UPDATE, DELETE)
     * @param sql consulta SQL
     * @param params parámetros de la consulta
     * @return número de filas afectadas
     * @throws SQLException si hay error en la ejecución
     */
    public int executeUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            // Establecer parámetros
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            int result = pstmt.executeUpdate();
            System.out.println("✓ Consulta ejecutada: " + result + " filas afectadas");
            return result;
        }
    }

    /**
     * Ejecuta una consulta de inserción y retorna el ID generado
     * @param sql consulta SQL INSERT
     * @param params parámetros de la consulta
     * @return ID generado por AUTO_INCREMENT
     * @throws SQLException si hay error en la ejecución
     */
    public int executeInsertAndGetId(String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Establecer parámetros
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("La inserción falló, no se afectaron filas");
            }

            // Obtener el ID generado
            try (var generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    System.out.println("✓ Registro insertado con ID: " + generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("La inserción falló, no se obtuvo ID");
                }
            }
        }
    }

    /**
     * Verifica si la conexión está activa
     * @return true si la conexión está activa
     */
    public boolean isConnectionActive() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Cierra la conexión de forma segura
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("✓ Conexión cerrada correctamente");
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            } finally {
                connection = null;
                instance = null;
            }
        }
    }

    /**
     * Método para limpiar recursos al finalizar la aplicación
     */
    public static void shutdown() {
        if (instance != null) {
            instance.closeConnection();
        }
    }
}