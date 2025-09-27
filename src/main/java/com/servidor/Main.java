package com.servidor;

import com.formdev.flatlaf.FlatLightLaf;
import com.servidor.config.DatabaseConfig;
import com.servidor.view.MainWindow;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Clase principal de la aplicación CRUD
 * Punto de entrada del programa
 */
public class Main {

    public static void main(String[] args) {
// Configurar el Look and Feel moderno
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("No se pudo cargar FlatLaf, usando Look and Feel por defecto");
        }

// Configurar propiedades del sistema para mejor renderizado
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

// Ejecutar en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            try {
// Verificar conexión a la base de datos al iniciar
                System.out.println("Iniciando aplicación CRUD...");
                System.out.println("Verificando conexión a la base de datos...");

// Test de conexión
                try (Connection conn = DatabaseConfig.getConnection()) {
                    if (conn != null && !conn.isClosed()) {
                        System.out.println("✓ Conexión exitosa a la base de datos");

// Crear y mostrar la ventana principal
                        MainWindow mainWindow = new MainWindow();
                        mainWindow.setVisible(true);

                        System.out.println("✓ Aplicación iniciada correctamente");
                    }
                } catch (SQLException e) {
                    showConnectionError(e);
                }

            } catch (Exception e) {
                System.err.println("Error al iniciar la aplicación: " + e.getMessage());
                e.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        "Error crítico al iniciar la aplicación:\n" + e.getMessage(),
                        "Error de Inicialización",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }

    /**
     * Muestra un diálogo de error de conexión y termina la aplicación
     */
    private static void showConnectionError(SQLException e) {
        System.err.println("✗ Error de conexión a la base de datos: " + e.getMessage());

        String errorMessage = "No se pudo conectar a la base de datos.\n\n" +
                "Detalles del error:\n" + e.getMessage() + "\n\n" +
                "Verifica:\n" +
                "• Que la VM en Google Cloud esté ejecutándose\n" +
                "• Que MySQL esté activo en la VM\n" +
                "• Las credenciales de acceso\n" +
                "• Las reglas de firewall de Google Cloud";

        JOptionPane.showMessageDialog(
                null,
                errorMessage,
                "Error de Conexión a Base de Datos",
                JOptionPane.ERROR_MESSAGE
        );

        System.exit(1);
    }
}