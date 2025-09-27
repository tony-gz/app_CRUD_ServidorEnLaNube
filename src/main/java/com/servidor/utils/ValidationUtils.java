package com.servidor.utils;

import com.servidor.controller.UserController.ValidationResult;
import com.servidor.model.User;

import java.util.regex.Pattern;

/**
 * Utilidades para validación de datos
 * Contiene métodos para validar campos y formatos
 */
public class ValidationUtils {

    // Patrones de validación
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[\\+]?[0-9\\s\\-\\(\\)]{7,20}$"
    );

    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]{2,100}$"
    );

    // Constantes de validación
    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 150;
    public static final int MAX_PHONE_LENGTH = 20;

    /**
     * Valida un objeto User completo
     * @param user usuario a validar
     * @return resultado de validación
     */
    public static ValidationResult validateUser(User user) {
        if (user == null) {
            return ValidationResult.error("El usuario no puede ser null");
        }

        // Validar nombre
        ValidationResult nameValidation = validateName(user.getNombre());
        if (!nameValidation.isValid()) {
            return nameValidation;
        }

        // Validar email
        ValidationResult emailValidation = validateEmail(user.getEmail());
        if (!emailValidation.isValid()) {
            return emailValidation;
        }

        // Validar teléfono (opcional)
        if (user.getTelefono() != null && !user.getTelefono().trim().isEmpty()) {
            ValidationResult phoneValidation = validatePhone(user.getTelefono());
            if (!phoneValidation.isValid()) {
                return phoneValidation;
            }
        }

        return ValidationResult.success();
    }

    /**
     * Valida un nombre
     * @param name nombre a validar
     * @return resultado de validación
     */
    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.error("El nombre es obligatorio");
        }

        String trimmedName = name.trim();

        if (trimmedName.length() < MIN_NAME_LENGTH) {
            return ValidationResult.error(
                    "El nombre debe tener al menos " + MIN_NAME_LENGTH + " caracteres"
            );
        }

        if (trimmedName.length() > MAX_NAME_LENGTH) {
            return ValidationResult.error(
                    "El nombre no puede exceder " + MAX_NAME_LENGTH + " caracteres"
            );
        }

        if (!NAME_PATTERN.matcher(trimmedName).matches()) {
            return ValidationResult.error(
                    "El nombre solo puede contener letras y espacios"
            );
        }

        // Verificar que no sea solo espacios
        if (trimmedName.replaceAll("\\s+", "").isEmpty()) {
            return ValidationResult.error("El nombre no puede ser solo espacios");
        }

        return ValidationResult.success();
    }

    /**
     * Valida un email
     * @param email email a validar
     * @return resultado de validación
     */
    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return ValidationResult.error("El email es obligatorio");
        }

        String trimmedEmail = email.trim().toLowerCase();

        if (trimmedEmail.length() > MAX_EMAIL_LENGTH) {
            return ValidationResult.error(
                    "El email no puede exceder " + MAX_EMAIL_LENGTH + " caracteres"
            );
        }

        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            return ValidationResult.error("El formato del email no es válido");
        }

        // Validaciones adicionales
        if (trimmedEmail.startsWith(".") || trimmedEmail.endsWith(".")) {
            return ValidationResult.error("El email no puede comenzar o terminar con punto");
        }

        if (trimmedEmail.contains("..")) {
            return ValidationResult.error("El email no puede contener puntos consecutivos");
        }

        return ValidationResult.success();
    }

    /**
     * Valida un teléfono (opcional pero con formato si se proporciona)
     * @param phone teléfono a validar
     * @return resultado de validación
     */
    public static ValidationResult validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return ValidationResult.success(); // Teléfono es opcional
        }

        String trimmedPhone = phone.trim();

        if (trimmedPhone.length() > MAX_PHONE_LENGTH) {
            return ValidationResult.error(
                    "El teléfono no puede exceder " + MAX_PHONE_LENGTH + " caracteres"
            );
        }

        if (!PHONE_PATTERN.matcher(trimmedPhone).matches()) {
            return ValidationResult.error(
                    "El formato del teléfono no es válido. " +
                            "Debe contener solo números, espacios, guiones y paréntesis"
            );
        }

        return ValidationResult.success();
    }

    /**
     * Valida un ID de usuario
     * @param id ID a validar
     * @return resultado de validación
     */
    public static ValidationResult validateUserId(int id) {
        if (id <= 0) {
            return ValidationResult.error("El ID del usuario debe ser mayor a 0");
        }

        if (id > Integer.MAX_VALUE) {
            return ValidationResult.error("El ID del usuario es demasiado grande");
        }

        return ValidationResult.success();
    }

    /**
     * Valida que una cadena no esté vacía
     * @param value valor a validar
     * @param fieldName nombre del campo (para el mensaje de error)
     * @return resultado de validación
     */
    public static ValidationResult validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return ValidationResult.error(
                    "El campo " + fieldName + " es obligatorio"
            );
        }

        return ValidationResult.success();
    }

    /**
     * Valida la longitud de una cadena
     * @param value valor a validar
     * @param fieldName nombre del campo
     * @param minLength longitud mínima
     * @param maxLength longitud máxima
     * @return resultado de validación
     */
    public static ValidationResult validateLength(String value, String fieldName,
                                                  int minLength, int maxLength) {
        if (value == null) {
            return ValidationResult.error("El campo " + fieldName + " no puede ser null");
        }

        int length = value.trim().length();

        if (length < minLength) {
            return ValidationResult.error(
                    "El campo " + fieldName + " debe tener al menos " + minLength + " caracteres"
            );
        }

        if (length > maxLength) {
            return ValidationResult.error(
                    "El campo " + fieldName + " no puede exceder " + maxLength + " caracteres"
            );
        }

        return ValidationResult.success();
    }

    /**
     * Valida que un número esté en un rango específico
     * @param value valor a validar
     * @param fieldName nombre del campo
     * @param min valor mínimo
     * @param max valor máximo
     * @return resultado de validación
     */
    public static ValidationResult validateRange(int value, String fieldName, int min, int max) {
        if (value < min) {
            return ValidationResult.error(
                    "El campo " + fieldName + " debe ser mayor o igual a " + min
            );
        }

        if (value > max) {
            return ValidationResult.error(
                    "El campo " + fieldName + " debe ser menor o igual a " + max
            );
        }

        return ValidationResult.success();
    }

    /**
     * Valida un patrón regex personalizado
     * @param value valor a validar
     * @param pattern patrón regex
     * @param fieldName nombre del campo
     * @param errorMessage mensaje de error personalizado
     * @return resultado de validación
     */
    public static ValidationResult validatePattern(String value, Pattern pattern,
                                                   String fieldName, String errorMessage) {
        if (value == null) {
            return ValidationResult.error("El campo " + fieldName + " no puede ser null");
        }

        if (!pattern.matcher(value.trim()).matches()) {
            return ValidationResult.error(
                    errorMessage != null ? errorMessage :
                            "El formato del campo " + fieldName + " no es válido"
            );
        }

        return ValidationResult.success();
    }

    // ================= MÉTODOS DE VALIDACIÓN SIMPLES =================

    /**
     * Verifica si una cadena es un email válido
     * @param email email a verificar
     * @return true si es válido
     */
    public static boolean isValidEmail(String email) {
        return validateEmail(email).isValid();
    }

    /**
     * Verifica si una cadena es un teléfono válido
     * @param phone teléfono a verificar
     * @return true si es válido
     */
    public static boolean isValidPhone(String phone) {
        return validatePhone(phone).isValid();
    }

    /**
     * Verifica si una cadena es un nombre válido
     * @param name nombre a verificar
     * @return true si es válido
     */
    public static boolean isValidName(String name) {
        return validateName(name).isValid();
    }

    /**
     * Verifica si un ID es válido
     * @param id ID a verificar
     * @return true si es válido
     */
    public static boolean isValidId(int id) {
        return validateUserId(id).isValid();
    }

    /**
     * Limpia y normaliza una cadena
     * @param value cadena a limpiar
     * @return cadena limpia o null si era null
     */
    public static String cleanString(String value) {
        if (value == null) {
            return null;
        }

        return value.trim().replaceAll("\\s+", " ");
    }

    /**
     * Limpia y normaliza un email
     * @param email email a limpiar
     * @return email limpio y en minúsculas
     */
    public static String cleanEmail(String email) {
        if (email == null) {
            return null;
        }

        return email.trim().toLowerCase();
    }

    /**
     * Limpia y normaliza un teléfono
     * @param phone teléfono a limpiar
     * @return teléfono limpio
     */
    public static String cleanPhone(String phone) {
        if (phone == null) {
            return null;
        }

        // Quitar espacios extra pero mantener formato básico
        return phone.trim().replaceAll("\\s+", " ");
    }

    /**
     * Valida múltiples campos y retorna el primer error encontrado
     * @param validations array de resultados de validación
     * @return primer error encontrado o success si todos son válidos
     */
    public static ValidationResult validateAll(ValidationResult... validations) {
        for (ValidationResult validation : validations) {
            if (!validation.isValid()) {
                return validation;
            }
        }

        return ValidationResult.success();
    }

    /**
     * Crea un resumen de validación para múltiples campos
     * @param validations array de resultados de validación
     * @return resultado con todos los errores concatenados
     */
    public static ValidationResult validateAllWithSummary(ValidationResult... validations) {
        StringBuilder errors = new StringBuilder();
        boolean hasErrors = false;

        for (ValidationResult validation : validations) {
            if (!validation.isValid()) {
                if (hasErrors) {
                    errors.append("\n");
                }
                errors.append("• ").append(validation.getErrorMessage());
                hasErrors = true;
            }
        }

        if (hasErrors) {
            return ValidationResult.error("Se encontraron los siguientes errores:\n" + errors.toString());
        }

        return ValidationResult.success();
    }

    /**
     * Genera sugerencias para corregir un email inválido
     * @param email email inválido
     * @return sugerencias de corrección
     */
    public static String suggestEmailFix(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Ingrese un email";
        }

        String trimmed = email.trim();

        // Sugerencias comunes
        if (!trimmed.contains("@")) {
            return "Falta el símbolo @ en el email";
        }

        if (!trimmed.contains(".")) {
            return "Falta el dominio (ej: .com, .org)";
        }

        String[] parts = trimmed.split("@");
        if (parts.length != 2) {
            return "El email debe tener exactamente un símbolo @";
        }

        if (parts[0].isEmpty()) {
            return "Falta el nombre de usuario antes del @";
        }

        if (parts[1].isEmpty() || !parts[1].contains(".")) {
            return "Falta el dominio después del @ (ej: gmail.com)";
        }

        return "Verificar formato del email";
    }

    /**
     * Sanitiza una cadena para evitar caracteres problemáticos
     * @param input cadena de entrada
     * @return cadena sanitizada
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }

        // Remover caracteres de control y normalizar espacios
        return input.replaceAll("[\\p{Cntrl}]", "")
                .trim()
                .replaceAll("\\s+", " ");
    }
}