package com.servidor.view;


import com.servidor.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Formulario modal para crear y editar usuarios
 * Incluye validación de campos y manejo de eventos
 */
public class UserForm extends JDialog {

    // Componentes del formulario
    private JTextField txtNombre;
    private JTextField txtEmail;
    private JTextField txtTelefono;
    private JButton btnGuardar;
    private JButton btnCancelar;

    // Estado del formulario
    private boolean isEditMode = false;
    private User currentUser = null;
    private boolean userSaved = false;

    // Callback para notificar cuando se guarda
    private UserSaveListener saveListener;

    /**
     * Interface para callback de guardado
     */
    public interface UserSaveListener {
        void onUserSaved(User user, boolean isEdit);
    }

    /**
     * Constructor para crear nuevo usuario
     * @param parent ventana padre
     */
    public UserForm(Window parent) {
        super(parent, "Nuevo Usuario", ModalityType.APPLICATION_MODAL);
        this.isEditMode = false;
        initializeForm();
    }

    /**
     * Constructor para editar usuario existente
     * @param parent ventana padre
     * @param user usuario a editar
     */
    public UserForm(Window parent, User user) {
        super(parent, "Editar Usuario", ModalityType.APPLICATION_MODAL);
        this.isEditMode = true;
        this.currentUser = user;
        initializeForm();
        populateFields();
    }

    /**
     * Inicializa el formulario
     */
    private void initializeForm() {
        createComponents();
        layoutComponents();
        configureDialog();
        addEventListeners();
    }

    /**
     * Crea los componentes del formulario
     */
    private void createComponents() {
        // Labels
        JLabel lblNombre = new JLabel("Nombre:");
        JLabel lblEmail = new JLabel("Email:");
        JLabel lblTelefono = new JLabel("Teléfono:");

        // Text fields
        txtNombre = new JTextField(20);
        txtEmail = new JTextField(20);
        txtTelefono = new JTextField(20);

        // Configurar campos
        txtNombre.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        txtEmail.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        txtTelefono.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        // Botones
        btnGuardar = new JButton(isEditMode ? "Actualizar" : "Crear");
        btnCancelar = new JButton("Cancelar");

        // Configurar botones
        btnGuardar.setPreferredSize(new Dimension(100, 30));
        btnCancelar.setPreferredSize(new Dimension(100, 30));

        btnGuardar.setBackground(new Color(76, 175, 80));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);

        btnCancelar.setBackground(new Color(158, 158, 158));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
    }

    /**
     * Organiza los componentes en el layout
     */
    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));

        // Panel principal con formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Configurar constraints base
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Fila 1: Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(txtNombre, gbc);

        // Fila 2: Email
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(txtEmail, gbc);

        // Fila 3: Teléfono
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(txtTelefono, gbc);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.add(btnCancelar);
        buttonPanel.add(btnGuardar);

        // Agregar al dialog
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Panel de título (opcional)
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel titleLabel = new JLabel(isEditMode ? "Editar Usuario" : "Nuevo Usuario");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
    }

    /**
     * Configura las propiedades del diálogo
     */
    private void configureDialog() {
        setSize(400, 200);
        setResizable(false);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Enfocar el primer campo
        SwingUtilities.invokeLater(() -> txtNombre.requestFocus());
    }

    /**
     * Agrega los event listeners
     */
    private void addEventListeners() {
        // Botón Guardar
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveUser();
            }
        });

        // Botón Cancelar
        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelForm();
            }
        });

        // Enter en campos de texto
        ActionListener enterAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveUser();
            }
        };

        txtNombre.addActionListener(enterAction);
        txtEmail.addActionListener(enterAction);
        txtTelefono.addActionListener(enterAction);

        // Escape para cancelar
        KeyStroke escapeKeyStroke = KeyStroke.getKeyStroke("ESCAPE");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(escapeKeyStroke, "ESCAPE");
        getRootPane().getActionMap().put("ESCAPE", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelForm();
            }
        });
    }

    /**
     * Llena los campos con datos del usuario (modo edición)
     */
    private void populateFields() {
        if (currentUser != null) {
            txtNombre.setText(currentUser.getNombre() != null ? currentUser.getNombre() : "");
            txtEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
            txtTelefono.setText(currentUser.getTelefono() != null ? currentUser.getTelefono() : "");
        }
    }

    /**
     * Guarda el usuario (crear o actualizar)
     */
    private void saveUser() {
        try {
            // Validar campos
            if (!validateFields()) {
                return;
            }

            // Crear o actualizar usuario
            User user;
            if (isEditMode && currentUser != null) {
                // Actualizar usuario existente
                user = currentUser;
                user.setNombre(txtNombre.getText().trim());
                user.setEmail(txtEmail.getText().trim());
                user.setTelefono(txtTelefono.getText().trim());
            } else {
                // Crear nuevo usuario
                user = new User(
                        txtNombre.getText().trim(),
                        txtEmail.getText().trim(),
                        txtTelefono.getText().trim()
                );
            }

            // Notificar al listener
            if (saveListener != null) {
                userSaved = true;
                saveListener.onUserSaved(user, isEditMode);
            }

            // Cerrar formulario
            dispose();

        } catch (Exception e) {
            showError("Error al guardar usuario: " + e.getMessage());
        }
    }

    /**
     * Cancela el formulario
     */
    private void cancelForm() {
        userSaved = false;
        dispose();
    }

    /**
     * Valida los campos del formulario
     * @return true si todos los campos son válidos
     */
    private boolean validateFields() {
        // Limpiar estilos previos
        resetFieldStyles();

        boolean isValid = true;
        StringBuilder errors = new StringBuilder();

        // Validar nombre
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            highlightField(txtNombre);
            errors.append("- El nombre es obligatorio\n");
            isValid = false;
        } else if (nombre.length() > 100) {
            highlightField(txtNombre);
            errors.append("- El nombre no puede exceder 100 caracteres\n");
            isValid = false;
        }

        // Validar email
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            highlightField(txtEmail);
            errors.append("- El email es obligatorio\n");
            isValid = false;
        } else if (!isValidEmail(email)) {
            highlightField(txtEmail);
            errors.append("- El email no tiene un formato válido\n");
            isValid = false;
        } else if (email.length() > 150) {
            highlightField(txtEmail);
            errors.append("- El email no puede exceder 150 caracteres\n");
            isValid = false;
        }

        // Validar teléfono (opcional pero con formato si se proporciona)
        String telefono = txtTelefono.getText().trim();
        if (!telefono.isEmpty() && telefono.length() > 20) {
            highlightField(txtTelefono);
            errors.append("- El teléfono no puede exceder 20 caracteres\n");
            isValid = false;
        }

        // Mostrar errores si los hay
        if (!isValid) {
            showError("Por favor corrige los siguientes errores:\n\n" + errors.toString());
        }

        return isValid;
    }

    /**
     * Valida formato de email básico
     */
    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".") &&
                email.indexOf("@") > 0 &&
                email.lastIndexOf(".") > email.indexOf("@");
    }

    /**
     * Resalta un campo con error
     */
    private void highlightField(JTextField field) {
        field.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
    }

    /**
     * Resetea los estilos de los campos
     */
    private void resetFieldStyles() {
        txtNombre.setBorder(UIManager.getBorder("TextField.border"));
        txtEmail.setBorder(UIManager.getBorder("TextField.border"));
        txtTelefono.setBorder(UIManager.getBorder("TextField.border"));
    }

    /**
     * Muestra un mensaje de error
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error de Validación",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Establece el listener para notificación de guardado
     * @param listener listener a establecer
     */
    public void setSaveListener(UserSaveListener listener) {
        this.saveListener = listener;
    }

    /**
     * Verifica si el usuario fue guardado
     * @return true si se guardó el usuario
     */
    public boolean wasUserSaved() {
        return userSaved;
    }

    /**
     * Obtiene el usuario actual del formulario
     * @return usuario con los datos del formulario
     */
    public User getCurrentUser() {
        if (isEditMode) {
            return currentUser;
        } else {
            return new User(
                    txtNombre.getText().trim(),
                    txtEmail.getText().trim(),
                    txtTelefono.getText().trim()
            );
        }
    }
}