package com.servidor.dao;
import com.servidor.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO para operaciones CRUD de la entidad User
 * Implementa todas las operaciones básicas: Create, Read, Update, Delete
 */
public class UserDAO extends BaseDAO<User> {

    // Consultas SQL predefinidas
    private static final String TABLE_NAME = "users";

    private static final String SELECT_ALL =
            "SELECT id, nombre, email, telefono, fecha_creacion, fecha_actualizacion FROM " + TABLE_NAME + " ORDER BY id";

    private static final String SELECT_BY_ID =
            "SELECT id, nombre, email, telefono, fecha_creacion, fecha_actualizacion FROM " + TABLE_NAME + " WHERE id = ?";

    private static final String SELECT_BY_EMAIL =
            "SELECT id, nombre, email, telefono, fecha_creacion, fecha_actualizacion FROM " + TABLE_NAME + " WHERE email = ?";

    private static final String INSERT_USER =
            "INSERT INTO " + TABLE_NAME + " (nombre, email, telefono) VALUES (?, ?, ?)";

    private static final String UPDATE_USER =
            "UPDATE " + TABLE_NAME + " SET nombre = ?, email = ?, telefono = ? WHERE id = ?";

    private static final String DELETE_USER =
            "DELETE FROM " + TABLE_NAME + " WHERE id = ?";

    private static final String SEARCH_USERS =
            "SELECT id, nombre, email, telefono, fecha_creacion, fecha_actualizacion FROM " + TABLE_NAME +
                    " WHERE nombre LIKE ? OR email LIKE ? ORDER BY nombre";

    /**
     * Constructor
     */
    public UserDAO() {
        super();
    }

    // ================= OPERACIONES CRUD =================

    /**
     * CREATE - Inserta un nuevo usuario en la base de datos
     * @param user usuario a insertar
     * @return ID del usuario insertado
     * @throws SQLException si hay error en la inserción
     * @throws IllegalArgumentException si el usuario no es válido
     */
    public int create(User user) throws SQLException {
        if (user == null) {
            throw new IllegalArgumentException("El usuario no puede ser null");
        }

        if (!user.isValid()) {
            throw new IllegalArgumentException("El usuario no es válido: " + user);
        }

        // Verificar que el email no exista
        if (findByEmail(user.getEmail()) != null) {
            throw new SQLException("Ya existe un usuario con el email: " + user.getEmail());
        }

        System.out.println("Insertando usuario: " + user);

        int generatedId = executeInsert(INSERT_USER,
                user.getNombre(),
                user.getEmail(),
                user.getTelefono()
        );

        // Actualizar el ID en el objeto user
        user.setId(generatedId);

        System.out.println("✓ Usuario creado exitosamente con ID: " + generatedId);
        return generatedId;
    }

    /**
     * READ - Obtiene todos los usuarios
     * @return lista de todos los usuarios
     * @throws SQLException si hay error en la consulta
     */
    public List<User> findAll() throws SQLException {
        System.out.println("Obteniendo todos los usuarios...");
        List<User> users = executeQuery(SELECT_ALL);
        System.out.println("✓ Se encontraron " + users.size() + " usuarios");
        return users;
    }

    /**
     * READ - Busca un usuario por su ID
     * @param id ID del usuario a buscar
     * @return usuario encontrado o null si no existe
     * @throws SQLException si hay error en la consulta
     */
    public User findById(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a 0");
        }

        System.out.println("Buscando usuario con ID: " + id);
        User user = executeQuerySingle(SELECT_BY_ID, id);

        if (user != null) {
            System.out.println("✓ Usuario encontrado: " + user);
        } else {
            System.out.println("ℹ No se encontró usuario con ID: " + id);
        }

        return user;
    }

    /**
     * READ - Busca un usuario por su email
     * @param email email del usuario a buscar
     * @return usuario encontrado o null si no existe
     * @throws SQLException si hay error en la consulta
     */
    public User findByEmail(String email) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El email no puede estar vacío");
        }

        System.out.println("Buscando usuario con email: " + email);
        User user = executeQuerySingle(SELECT_BY_EMAIL, email.trim());

        if (user != null) {
            System.out.println("✓ Usuario encontrado: " + user);
        } else {
            System.out.println("ℹ No se encontró usuario con email: " + email);
        }

        return user;
    }

    /**
     * UPDATE - Actualiza un usuario existente
     * @param user usuario con los datos actualizados
     * @return true si se actualizó correctamente, false si no se encontró
     * @throws SQLException si hay error en la actualización
     * @throws IllegalArgumentException si el usuario no es válido
     */
    public boolean update(User user) throws SQLException {
        if (user == null) {
            throw new IllegalArgumentException("El usuario no puede ser null");
        }

        if (user.getId() <= 0) {
            throw new IllegalArgumentException("El usuario debe tener un ID válido para actualizar");
        }

        if (!user.isValid()) {
            throw new IllegalArgumentException("El usuario no es válido: " + user);
        }

        // Verificar que el usuario existe
        User existingUser = findById(user.getId());
        if (existingUser == null) {
            System.out.println("⚠ No se puede actualizar: usuario con ID " + user.getId() + " no existe");
            return false;
        }

        // Verificar email duplicado (solo si cambió el email)
        if (!existingUser.getEmail().equals(user.getEmail())) {
            User userWithEmail = findByEmail(user.getEmail());
            if (userWithEmail != null && userWithEmail.getId() != user.getId()) {
                throw new SQLException("Ya existe otro usuario con el email: " + user.getEmail());
            }
        }

        System.out.println("Actualizando usuario: " + user);

        int affectedRows = executeUpdate(UPDATE_USER,
                user.getNombre(),
                user.getEmail(),
                user.getTelefono(),
                user.getId()
        );

        if (affectedRows > 0) {
            System.out.println("✓ Usuario actualizado exitosamente");
            return true;
        } else {
            System.out.println("⚠ No se actualizó ningún registro");
            return false;
        }
    }

    /**
     * DELETE - Elimina un usuario por su ID
     * @param id ID del usuario a eliminar
     * @return true si se eliminó correctamente, false si no se encontró
     * @throws SQLException si hay error en la eliminación
     */
    public boolean delete(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor a 0");
        }

        // Verificar que el usuario existe antes de eliminarlo
        User user = findById(id);
        if (user == null) {
            System.out.println("⚠ No se puede eliminar: usuario con ID " + id + " no existe");
            return false;
        }

        System.out.println("Eliminando usuario: " + user);

        int affectedRows = executeUpdate(DELETE_USER, id);

        if (affectedRows > 0) {
            System.out.println("✓ Usuario eliminado exitosamente");
            return true;
        } else {
            System.out.println("⚠ No se eliminó ningún registro");
            return false;
        }
    }

    // ================= OPERACIONES ADICIONALES =================

    /**
     * Busca usuarios por nombre o email (búsqueda parcial)
     * @param searchTerm término de búsqueda
     * @return lista de usuarios que coinciden
     * @throws SQLException si hay error en la consulta
     */
    public List<User> search(String searchTerm) throws SQLException {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll(); // Si no hay término, devolver todos
        }

        String pattern = "%" + searchTerm.trim() + "%";
        System.out.println("Buscando usuarios con término: " + searchTerm);

        List<User> users = executeQuery(SEARCH_USERS, pattern, pattern);
        System.out.println("✓ Búsqueda completada: " + users.size() + " resultados");

        return users;
    }

    /**
     * Cuenta el total de usuarios en la base de datos
     * @return número total de usuarios
     * @throws SQLException si hay error en la consulta
     */
    public int getTotalUsers() throws SQLException {
        return countRecords(TABLE_NAME);
    }

    /**
     * Verifica si existe un usuario con el ID dado
     * @param id ID a verificar
     * @return true si existe, false si no
     * @throws SQLException si hay error en la consulta
     */
    public boolean exists(int id) throws SQLException {
        return existsById(TABLE_NAME, id);
    }

    // ================= MÉTODOS HEREDADOS =================

    /**
     * Mapea un ResultSet a un objeto User
     * @param rs ResultSet con los datos
     * @return objeto User mapeado
     * @throws SQLException si hay error al acceder a los datos
     */
    @Override
    protected User mapResultSetToEntity(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        String email = rs.getString("email");
        String telefono = rs.getString("telefono");

        // Manejar fechas que pueden ser null
        LocalDateTime fechaCreacion = null;
        LocalDateTime fechaActualizacion = null;

        java.sql.Timestamp tsCreacion = rs.getTimestamp("fecha_creacion");
        if (tsCreacion != null) {
            fechaCreacion = tsCreacion.toLocalDateTime();
        }

        java.sql.Timestamp tsActualizacion = rs.getTimestamp("fecha_actualizacion");
        if (tsActualizacion != null) {
            fechaActualizacion = tsActualizacion.toLocalDateTime();
        }

        return new User(id, nombre, email, telefono, fechaCreacion, fechaActualizacion);
    }

    /**
     * Obtiene el nombre de la tabla principal
     * @return nombre de la tabla
     */
    @Override
    protected String getTableName() {
        return TABLE_NAME;
    }
}