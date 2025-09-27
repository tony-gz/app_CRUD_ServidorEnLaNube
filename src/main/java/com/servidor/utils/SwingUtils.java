package com.servidor.utils;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.concurrent.CompletableFuture;

/**
 * Utilidades para componentes Swing
 * Métodos helper para mejorar la experiencia de usuario
 */
public class SwingUtils {

    // Colores predefinidos
    public static final Color SUCCESS_COLOR = new Color(76, 175, 80);
    public static final Color ERROR_COLOR = new Color(244, 67, 54);
    public static final Color WARNING_COLOR = new Color(255, 152, 0);
    public static final Color INFO_COLOR = new Color(33, 150, 243);
    public static final Color NEUTRAL_COLOR = new Color(158, 158, 158);

    // Bordes predefinidos
    public static final Border ERROR_BORDER = BorderFactory.createLineBorder(ERROR_COLOR, 2);
    public static final Border SUCCESS_BORDER = BorderFactory.createLineBorder(SUCCESS_COLOR, 2);
    public static final Border FOCUS_BORDER = BorderFactory.createLineBorder(INFO_COLOR, 1);

    /**
     * Centra una ventana en la pantalla
     * @param window ventana a centrar
     */
    public static void centerWindow(Window window) {
        if (window != null) {
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            Dimension windowSize = window.getSize();

            int x = (screenSize.width - windowSize.width) / 2;
            int y = (screenSize.height - windowSize.height) / 2;

            window.setLocation(x, y);
        }
    }

    /**
     * Centra una ventana respecto a su padre
     * @param window ventana a centrar
     * @param parent ventana padre
     */
    public static void centerWindowOnParent(Window window, Window parent) {
        if (window != null && parent != null) {
            Point parentLocation = parent.getLocation();
            Dimension parentSize = parent.getSize();
            Dimension windowSize = window.getSize();

            int x = parentLocation.x + (parentSize.width - windowSize.width) / 2;
            int y = parentLocation.y + (parentSize.height - windowSize.height) / 2;

            window.setLocation(x, y);
        }
    }

    /**
     * Configura un botón con estilo predefinido
     * @param button botón a configurar
     * @param color color de fondo
     * @param width ancho preferido
     * @param height alto preferido
     */
    public static void styleButton(JButton button, Color color, int width, int height) {
        if (button != null) {
            button.setPreferredSize(new Dimension(width, height));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Efectos hover
            addHoverEffect(button, color);
        }
    }

    /**
     * Agrega efecto hover a un botón
     * @param button botón
     * @param originalColor color original
     */
    public static void addHoverEffect(JButton button, Color originalColor) {
        Color hoverColor = originalColor.darker();
        Color pressedColor = originalColor.darker().darker();

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(originalColor);
                }
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(pressedColor);
                }
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(hoverColor);
                }
            }
        });
    }

    /**
     * Configura un campo de texto con placeholder
     * @param textField campo de texto
     * @param placeholder texto del placeholder
     */
    public static void addPlaceholder(JTextField textField, String placeholder) {
        if (textField != null && placeholder != null) {
            Color placeholderColor = Color.GRAY;
            Color normalColor = textField.getForeground();

            // Establecer placeholder inicial si está vacío
            if (textField.getText().isEmpty()) {
                textField.setText(placeholder);
                textField.setForeground(placeholderColor);
            }

            textField.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (textField.getText().equals(placeholder)) {
                        textField.setText("");
                        textField.setForeground(normalColor);
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
                    if (textField.getText().isEmpty()) {
                        textField.setText(placeholder);
                        textField.setForeground(placeholderColor);
                    }
                }
            });
        }
    }

    /**
     * Obtiene el texto real de un campo con placeholder
     * @param textField campo de texto
     * @param placeholder texto del placeholder
     * @return texto real (vacío si es placeholder)
     */
    public static String getRealText(JTextField textField, String placeholder) {
        if (textField != null && placeholder != null) {
            String text = textField.getText();
            return text.equals(placeholder) ? "" : text;
        }
        return textField != null ? textField.getText() : "";
    }

    /**
     * Resalta un campo con error
     * @param component componente a resaltar
     */
    public static void highlightError(JComponent component) {
        if (component != null) {
            component.setBorder(ERROR_BORDER);

            // Quitar resaltado después de 3 segundos
            Timer timer = new Timer(3000, e -> clearHighlight(component));
            timer.setRepeats(false);
            timer.start();
        }
    }

    /**
     * Resalta un campo con éxito
     * @param component componente a resaltar
     */
    public static void highlightSuccess(JComponent component) {
        if (component != null) {
            component.setBorder(SUCCESS_BORDER);

            // Quitar resaltado después de 2 segundos
            Timer timer = new Timer(2000, e -> clearHighlight(component));
            timer.setRepeats(false);
            timer.start();
        }
    }

    /**
     * Limpia el resaltado de un componente
     * @param component componente
     */
    public static void clearHighlight(JComponent component) {
        if (component != null) {
            if (component instanceof JTextField) {
                component.setBorder(UIManager.getBorder("TextField.border"));
            } else {
                component.setBorder(null);
            }
        }
    }

    /**
     * Muestra un mensaje de confirmación personalizado
     * @param parent componente padre
     * @param message mensaje a mostrar
     * @param title título del diálogo
     * @return true si el usuario confirma
     */
    public static boolean showConfirmDialog(Component parent, String message, String title) {
        int option = JOptionPane.showConfirmDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return option == JOptionPane.YES_OPTION;
    }

    /**
     * Muestra un mensaje de error con icono personalizado
     * @param parent componente padre
     * @param message mensaje de error
     * @param title título del diálogo
     */
    public static void showErrorDialog(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title != null ? title : "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Muestra un mensaje de éxito
     * @param parent componente padre
     * @param message mensaje de éxito
     * @param title título del diálogo
     */
    public static void showSuccessDialog(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title != null ? title : "Éxito",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Muestra un mensaje de advertencia
     * @param parent componente padre
     * @param message mensaje de advertencia
     * @param title título del diálogo
     */
    public static void showWarningDialog(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title != null ? title : "Advertencia",
                JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * Configura el Look and Feel del sistema
     */
    public static void setNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            // Si Nimbus no está disponible, usar el del sistema

        } catch (Exception e) {
            System.err.println("Error estableciendo Look and Feel: " + e.getMessage());
        }
    }

    /**
     * Configura FlatLaf como Look and Feel
     */
    public static void setFlatLookAndFeel() {
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf");
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            System.err.println("FlatLaf no disponible, usando Look and Feel por defecto:");
        }
    }

    /**
     * Ejecuta una tarea en background con indicador de progreso
     * @param parent componente padre
     * @param taskName nombre de la tarea
     * @param task tarea a ejecutar
     * @param onSuccess callback de éxito
     * @param onError callback de error
     */
    public static <T> void executeWithProgress(
            Component parent,
            String taskName,
            java.util.concurrent.Callable<T> task,
            java.util.function.Consumer<T> onSuccess,
            java.util.function.Consumer<Exception> onError) {

        // Crear diálogo de progreso
        JDialog progressDialog = createProgressDialog(parent, taskName);

        CompletableFuture.supplyAsync(() -> {
            try {
                return task.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).whenComplete((result, throwable) -> {
            SwingUtilities.invokeLater(() -> {
                progressDialog.dispose();

                if (throwable != null) {
                    if (onError != null) {
                        Exception cause = (Exception) throwable.getCause();
                        onError.accept(cause != null ? cause : new Exception(throwable.getMessage()));
                    }
                } else {
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                }
            });
        });

        progressDialog.setVisible(true);
    }

    /**
     * Crea un diálogo de progreso simple
     * @param parent componente padre
     * @param message mensaje a mostrar
     * @return diálogo de progreso
     */
    private static JDialog createProgressDialog(Component parent, String message) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Procesando...");
        dialog.setModal(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel(message != null ? message : "Procesando...", JLabel.CENTER);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);

        panel.add(label, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);

        return dialog;
    }

    /**
     * Configura propiedades para mejor renderizado de texto
     */
    public static void setupTextRendering() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("swing.plaf.metal.controlFont", "Dialog-12");
        System.setProperty("swing.plaf.metal.systemFont", "Dialog-12");
    }

    /**
     * Obtiene el componente Window padre de un componente
     * @param component componente
     * @return Window padre o null
     */
    public static Window getParentWindow(Component component) {
        while (component != null) {
            if (component instanceof Window) {
                return (Window) component;
            }
            component = component.getParent();
        }
        return null;
    }

    /**
     * Configura shortcuts de teclado comunes para una ventana
     * @param window ventana
     * @param onNew acción para Ctrl+N
     * @param onSave acción para Ctrl+S
     * @param onRefresh acción para F5
     */
    public static void setupCommonShortcuts(JFrame window, Runnable onNew, Runnable onSave, Runnable onRefresh) {
        JRootPane rootPane = window.getRootPane();
        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        if (onNew != null) {
            inputMap.put(KeyStroke.getKeyStroke("control N"), "new");
            actionMap.put("new", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    onNew.run();
                }
            });
        }

        if (onSave != null) {
            inputMap.put(KeyStroke.getKeyStroke("control S"), "save");
            actionMap.put("save", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    onSave.run();
                }
            });
        }

        if (onRefresh != null) {
            inputMap.put(KeyStroke.getKeyStroke("F5"), "refresh");
            actionMap.put("refresh", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    onRefresh.run();
                }
            });
        }
    }
}