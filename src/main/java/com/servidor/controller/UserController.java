package com.servidor.controller;
import com.servidor.dao.UserDAO;
import com.servidor.model.User;
import com.servidor.utils.ValidationUtils;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Controlador para manejar la lógica de negocio de usuarios
 * Actúa como intermediario entre la vista y el modelo
 */
public class UserController {

    private UserDAO userDAO;

    // Listeners para notificar cambios a la vista
    public interface UserOperationListener {
        void onSuccess(String message);
        void onError(String error);
        void onProgress(String message);
    }

    public interface UserListListener {
        void onUsersLoaded(List<User> users);
        void onError(String error);
    }

    public interface UserListener {
        void onUserLoaded(User user);
        void onUserNotFound();
        void onError(String error);
    }

    /**
     * Constructor
     */
    public UserController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Constructor con DAO personalizado (para testing)
     */
    public UserController(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // ================= OPERACIONES CRUD ASÍNCRONAS =================

    /**
     * Crea un nuevo usuario de forma asíncrona
     * @param user usuario a crear
     * @param listener listener para notificar resultado
     */
    public void createUserAsync(User user, UserOperationListener listener) {
        if (listener != null) {
            listener.onProgress("Validando datos del usuario...");
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                // Validación previa
                ValidationResult validation = validateUserForCreation(user);
                if (!validation.isValid()) {
                    throw new IllegalArgumentException(validation.getErrorMessage());
                }

                return userDAO.create(user);

            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }).whenComplete((userId, throwable) -> {
            if (throwable != null) {
                if (listener != null) {
                    listener.onError("Error al crear usuario: " + throwable.getMessage());
                }
            } else {
                user.setId(userId); // Actualizar el ID en el objeto
                if (listener != null) {
                    listener.onSuccess("Usuario creado exitosamente con ID: " + userId);
                }
            }
        });
    }

    /**
     * Obtiene todos los usuarios de forma asíncrona
     * @param listener listener para notificar resultado
     */
    public void getAllUsersAsync(UserListListener listener) {
        CompletableFuture.supplyAsync(() -> {
            try {
                return userDAO.findAll();
            } catch (SQLException e) {
                throw new RuntimeException("Error al obtener usuarios: " + e.getMessage(), e);
            }
        }).whenComplete((users, throwable) -> {
            if (throwable != null) {
                if (listener != null) {
                    listener.onError(throwable.getMessage());
                }
            } else {
                if (listener != null) {
                    listener.onUsersLoaded(users);
                }
            }
        });
    }

    /**
     * Busca un usuario por ID de forma asíncrona
     * @param id ID del usuario
     * @param listener listener para notificar resultado
     */
    public void getUserByIdAsync(int id, UserListener listener) {
        if (id <= 0) {
            if (listener != null) {
                listener.onError("ID de usuario inválido");
            }
            return;
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                return userDAO.findById(id);
            } catch (SQLException e) {
                throw new RuntimeException("Error al buscar usuario: " + e.getMessage(), e);
            }
        }).whenComplete((user, throwable) -> {
            if (throwable != null) {
                if (listener != null) {
                    listener.onError(throwable.getMessage());
                }
            } else {
                if (listener != null) {
                    if (user != null) {
                        listener.onUserLoaded(user);
                    } else {
                        listener.onUserNotFound();
                    }
                }
            }
        });
    }

    /**
     * Actualiza un usuario de forma asíncrona
     * @param user usuario a actualizar
     * @param listener listener para notificar resultado
     */
    public void updateUserAsync(User user, UserOperationListener listener) {
        if (listener != null) {
            listener.onProgress("Validando datos del usuario...");
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                // Validación previa
                ValidationResult validation = validateUserForUpdate(user);
                if (!validation.isValid()) {
                    throw new IllegalArgumentException(validation.getErrorMessage());
                }

                return userDAO.update(user);

            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }).whenComplete((success, throwable) -> {
            if (throwable != null) {
                if (listener != null) {
                    listener.onError("Error al actualizar usuario: " + throwable.getMessage());
                }
            } else {
                if (listener != null) {
                    if (success) {
                        listener.onSuccess("Usuario actualizado exitosamente");
                    } else {
                        listener.onError("No se pudo actualizar el usuario (no encontrado)");
                    }
                }
            }
        });
    }

    /**
     * Elimina un usuario de forma asíncrona
     * @param id ID del usuario a eliminar
     * @param listener listener para notificar resultado
     */
    public void deleteUserAsync(int id, UserOperationListener listener) {
        if (id <= 0) {
            if (listener != null) {
                listener.onError("ID de usuario inválido");
            }
            return;
        }

        if (listener != null) {
            listener.onProgress("Eliminando usuario...");
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                return userDAO.delete(id);
            } catch (SQLException e) {
                throw new RuntimeException("Error al eliminar usuario: " + e.getMessage(), e);
            }
        }).whenComplete((success, throwable) -> {
            if (throwable != null) {
                if (listener != null) {
                    listener.onError(throwable.getMessage());
                }
            } else {
                if (listener != null) {
                    if (success) {
                        listener.onSuccess("Usuario eliminado exitosamente");
                    } else {
                        listener.onError("No se pudo eliminar el usuario (no encontrado)");
                    }
                }
            }
        });
    }

    /**
     * Busca usuarios por término de forma asíncrona
     * @param searchTerm término de búsqueda
     * @param listener listener para notificar resultado
     */
    public void searchUsersAsync(String searchTerm, UserListListener listener) {
        CompletableFuture.supplyAsync(() -> {
            try {
                return userDAO.search(searchTerm);
            } catch (SQLException e) {
                throw new RuntimeException("Error en búsqueda: " + e.getMessage(), e);
            }
        }).whenComplete((users, throwable) -> {
            if (throwable != null) {
                if (listener != null) {
                    listener.onError(throwable.getMessage());
                }
            } else {
                if (listener != null) {
                    listener.onUsersLoaded(users);
                }
            }
        });
    }

    // ================= OPERACIONES SÍNCRONAS (para casos simples) =================

    /**
     * Obtiene el total de usuarios
     * @return número total de usuarios
     * @throws SQLException si hay error en la consulta
     */
    public int getTotalUsers() throws SQLException {
        return userDAO.getTotalUsers();
    }

    /**
     * Verifica si existe un usuario con el ID dado
     * @param id ID a verificar
     * @return true si existe
     * @throws SQLException si hay error en la consulta
     */
    public boolean userExists(int id) throws SQLException {
        return userDAO.exists(id);
    }

    /**
     * Busca un usuario por email (síncrono)
     * @param email email a buscar
     * @return usuario encontrado o null
     * @throws SQLException si hay error en la consulta
     */
    public User findUserByEmail(String email) throws SQLException {
        return userDAO.findByEmail(email);
    }

    // ================= VALIDACIONES DE NEGOCIO =================

    /**
     * Valida un usuario para creación
     * @param user usuario a validar
     * @return resultado de validación
     */
    public ValidationResult validateUserForCreation(User user) {
        if (user == null) {
            return ValidationResult.error("El usuario no puede ser null");
        }

        // Validar campos básicos
        ValidationResult basicValidation = ValidationUtils.validateUser(user);
        if (!basicValidation.isValid()) {
            return basicValidation;
        }

        // Validar email único (para creación)
        try {
            User existingUser = userDAO.findByEmail(user.getEmail());
            if (existingUser != null) {
                return ValidationResult.error(
                        "Ya existe un usuario con el email: " + user.getEmail()
                );
            }
        } catch (SQLException e) {
            return ValidationResult.error("Error al verificar email: " + e.getMessage());
        }

        return ValidationResult.success();
    }

    /**
     * Valida un usuario para actualización
     * @param user usuario a validar
     * @return resultado de validación
     */
    public ValidationResult validateUserForUpdate(User user) {
        if (user == null) {
            return ValidationResult.error("El usuario no puede ser null");
        }

        if (user.getId() <= 0) {
            return ValidationResult.error("El usuario debe tener un ID válido para actualizar");
        }

        // Validar campos básicos
        ValidationResult basicValidation = ValidationUtils.validateUser(user);
        if (!basicValidation.isValid()) {
            return basicValidation;
        }

        // Verificar que el usuario existe
        try {
            if (!userDAO.exists(user.getId())) {
                return ValidationResult.error("El usuario con ID " + user.getId() + " no existe");
            }
        } catch (SQLException e) {
            return ValidationResult.error("Error al verificar existencia: " + e.getMessage());
        }

        // Validar email único (excluyendo el usuario actual)
        try {
            User existingUser = userDAO.findByEmail(user.getEmail());
            if (existingUser != null && existingUser.getId() != user.getId()) {
                return ValidationResult.error(
                        "Ya existe otro usuario con el email: " + user.getEmail()
                );
            }
        } catch (SQLException e) {
            return ValidationResult.error("Error al verificar email: " + e.getMessage());
        }

        return ValidationResult.success();
    }

    // ================= LÓGICA DE NEGOCIO ADICIONAL =================

    /**
     * Obtiene estadísticas básicas de usuarios
     * @return objeto con estadísticas
     * @throws SQLException si hay error en consultas
     */
    public UserStats getUserStats() throws SQLException {
        int total = userDAO.getTotalUsers();
        List<User> allUsers = userDAO.findAll();

        long usersWithPhone = allUsers.stream()
                .filter(u -> u.getTelefono() != null && !u.getTelefono().trim().isEmpty())
                .count();

        return new UserStats(total, (int) usersWithPhone);
    }

    /**
     * Valida si se puede eliminar un usuario
     * @param userId ID del usuario
     * @return resultado de validación
     */
    public ValidationResult validateUserDeletion(int userId) {
        if (userId <= 0) {
            return ValidationResult.error("ID de usuario inválido");
        }

        try {
            if (!userDAO.exists(userId)) {
                return ValidationResult.error("El usuario no existe");
            }
        } catch (SQLException e) {
            return ValidationResult.error("Error al verificar usuario: " + e.getMessage());
        }

        // Aquí podrías agregar más validaciones de negocio
        // Por ejemplo: verificar si el usuario tiene registros dependientes

        return ValidationResult.success();
    }

    // ================= CLASES DE UTILIDAD =================

    /**
     * Clase para encapsular resultados de validación
     */
    public static class ValidationResult {
        private boolean valid;
        private String errorMessage;

        private ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
    }

    /**
     * Clase para estadísticas de usuarios
     */
    public static class UserStats {
        private int totalUsers;
        private int usersWithPhone;

        public UserStats(int totalUsers, int usersWithPhone) {
            this.totalUsers = totalUsers;
            this.usersWithPhone = usersWithPhone;
        }

        public int getTotalUsers() { return totalUsers; }
        public int getUsersWithPhone() { return usersWithPhone; }
        public int getUsersWithoutPhone() { return totalUsers - usersWithPhone; }

        @Override
        public String toString() {
            return String.format("UserStats{total=%d, withPhone=%d, withoutPhone=%d}",
                    totalUsers, usersWithPhone, getUsersWithoutPhone());
        }
    }
}