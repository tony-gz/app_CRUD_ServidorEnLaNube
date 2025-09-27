package com.servidor.model;

import java.time.LocalDateTime;

/**
 * Modelo de datos para la entidad User
 * Representa la tabla 'users' en la base de datos
 */
public class User {

    // Atributos principales
    private int id;
    private String nombre;
    private String email;
    private String telefono;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    // Constructor vacío (necesario para crear instancias)
    public User() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Constructor con parámetros principales
    public User(String nombre, String email, String telefono) {
        this();
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
    }

    // Constructor completo (para cargar desde BD)
    public User(int id, String nombre, String email, String telefono,
                LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
        updateTimestamp();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        updateTimestamp();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
        updateTimestamp();
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    // Método auxiliar para actualizar timestamp
    private void updateTimestamp() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Validaciones básicas
    public boolean isValid() {
        return nombre != null && !nombre.trim().isEmpty() &&
                email != null && !email.trim().isEmpty() &&
                isValidEmail(email);
    }

    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".");
    }

    // toString para depuración
    @Override
    public String toString() {
        return String.format("User{id=%d, nombre='%s', email='%s', telefono='%s'}",
                id, nombre, email, telefono);
    }

    // equals y hashCode para comparaciones
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        User user = (User) obj;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}