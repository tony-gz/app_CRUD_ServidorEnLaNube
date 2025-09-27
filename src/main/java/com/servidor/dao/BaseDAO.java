package com.servidor.dao;
import com.servidor.model.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase base abstracta para todas las operaciones DAO
 * Proporciona métodos comunes y manejo de conexiones
 */
public abstract class BaseDAO<T> {

    protected DatabaseConnection dbConnection;

    /**
     * Constructor que inicializa la conexión
     */
    public BaseDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Obtiene una conexión activa a la base de datos
     * @return conexión MySQL
     * @throws SQLException si hay error de conexión
     */
    protected Connection getConnection() throws SQLException {
        return dbConnection.getConnection();
    }

    /**
     * Ejecuta una consulta de selección y retorna una lista de objetos
     * @param sql consulta SQL SELECT
     * @param params parámetros para la consulta
     * @return lista de objetos del tipo T
     * @throws SQLException si hay error en la consulta
     */
    protected List<T> executeQuery(String sql, Object... params) throws SQLException {
        List<T> results = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Establecer parámetros
            setParameters(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    T entity = mapResultSetToEntity(rs);
                    if (entity != null) {
                        results.add(entity);
                    }
                }
            }

            System.out.println("✓ Consulta SELECT ejecutada: " + results.size() + " resultados");

        } catch (SQLException e) {
            System.err.println("✗ Error en executeQuery: " + e.getMessage());
            throw e;
        }

        return results;
    }

    /**
     * Ejecuta una consulta de selección y retorna un solo objeto
     * @param sql consulta SQL SELECT
     * @param params parámetros para la consulta
     * @return objeto del tipo T o null si no se encuentra
     * @throws SQLException si hay error en la consulta
     */
    protected T executeQuerySingle(String sql, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Establecer parámetros
            setParameters(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    T entity = mapResultSetToEntity(rs);
                    System.out.println("✓ Consulta SELECT (single) ejecutada: resultado encontrado");
                    return entity;
                } else {
                    System.out.println("ℹ Consulta SELECT (single) ejecutada: sin resultados");
                    return null;
                }
            }

        } catch (SQLException e) {
            System.err.println("✗ Error en executeQuerySingle: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Ejecuta una consulta de actualización (UPDATE, DELETE)
     * @param sql consulta SQL
     * @param params parámetros para la consulta
     * @return número de filas afectadas
     * @throws SQLException si hay error en la consulta
     */
    protected int executeUpdate(String sql, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Establecer parámetros
            setParameters(pstmt, params);

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✓ Consulta UPDATE/DELETE ejecutada: " + affectedRows + " filas afectadas");

            return affectedRows;

        } catch (SQLException e) {
            System.err.println("✗ Error en executeUpdate: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Ejecuta una consulta de inserción y retorna el ID generado
     * @param sql consulta SQL INSERT
     * @param params parámetros para la consulta
     * @return ID generado por AUTO_INCREMENT
     * @throws SQLException si hay error en la inserción
     */
    protected int executeInsert(String sql, Object... params) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            // Establecer parámetros
            setParameters(pstmt, params);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("La inserción falló, no se afectaron filas");
            }

            // Obtener el ID generado
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    System.out.println("✓ Inserción ejecutada: ID generado = " + generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("La inserción falló, no se obtuvo ID generado");
                }
            }

        } catch (SQLException e) {
            System.err.println("✗ Error en executeInsert: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Establece los parámetros en un PreparedStatement
     * @param pstmt PreparedStatement
     * @param params parámetros a establecer
     * @throws SQLException si hay error al establecer parámetros
     */
    protected void setParameters(PreparedStatement pstmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object param = params[i];

            if (param == null) {
                pstmt.setNull(i + 1, java.sql.Types.NULL);
            } else if (param instanceof String) {
                pstmt.setString(i + 1, (String) param);
            } else if (param instanceof Integer) {
                pstmt.setInt(i + 1, (Integer) param);
            } else if (param instanceof Long) {
                pstmt.setLong(i + 1, (Long) param);
            } else if (param instanceof Double) {
                pstmt.setDouble(i + 1, (Double) param);
            } else if (param instanceof Boolean) {
                pstmt.setBoolean(i + 1, (Boolean) param);
            } else if (param instanceof java.time.LocalDateTime) {
                pstmt.setTimestamp(i + 1, java.sql.Timestamp.valueOf((java.time.LocalDateTime) param));
            } else if (param instanceof java.util.Date) {
                pstmt.setTimestamp(i + 1, new java.sql.Timestamp(((java.util.Date) param).getTime()));
            } else {
                // Para otros tipos, usar setObject
                pstmt.setObject(i + 1, param);
            }
        }
    }

    /**
     * Cuenta el número total de registros en una tabla
     * @param tableName nombre de la tabla
     * @return número de registros
     * @throws SQLException si hay error en la consulta
     */
    protected int countRecords(String tableName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("✓ Conteo ejecutado en " + tableName + ": " + count + " registros");
                return count;
            }

            return 0;

        } catch (SQLException e) {
            System.err.println("✗ Error en countRecords: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Verifica si existe un registro con el ID dado
     * @param tableName nombre de la tabla
     * @param id ID a verificar
     * @return true si existe, false si no
     * @throws SQLException si hay error en la consulta
     */
    protected boolean existsById(String tableName, int id) throws SQLException {
        String sql = "SELECT 1 FROM " + tableName + " WHERE id = ? LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                boolean exists = rs.next();
                System.out.println("✓ Verificación de existencia: ID " + id +
                        (exists ? " existe" : " no existe") + " en " + tableName);
                return exists;
            }

        } catch (SQLException e) {
            System.err.println("✗ Error en existsById: " + e.getMessage());
            throw e;
        }
    }

    // Métodos abstractos que deben ser implementados por las clases hijas

    /**
     * Mapea un ResultSet a una entidad del tipo T
     * @param rs ResultSet con los datos
     * @return entidad mapeada
     * @throws SQLException si hay error al acceder a los datos
     */
    protected abstract T mapResultSetToEntity(ResultSet rs) throws SQLException;

    /**
     * Obtiene el nombre de la tabla principal para esta entidad
     * @return nombre de la tabla
     */
    protected abstract String getTableName();
}