package com.servidor.view;

import com.servidor.dao.UserDAO;
import com.servidor.model.User;
import com.servidor.view.components.CustomTable;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Ventana principal de la aplicación CRUD
 * Integra tabla de usuarios, botones de acción y búsqueda
 */
public class MainWindow extends JFrame {

    // Componentes principales
    private CustomTable userTable;
    private JTextField txtBuscar;
    private JButton btnNuevo;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnRefrescar;
    private JLabel lblStatus;
    private JLabel lblTotal;

    // DAO para operaciones de base de datos
    private UserDAO userDAO;

    /**
     * Constructor
     */
    public MainWindow() {
        super("Sistema CRUD - Gestión de Usuarios");

        // Inicializar DAO
        this.userDAO = new UserDAO();

        initializeComponents();
        layoutComponents();
        configureWindow();
        addEventListeners();
        loadUsers();
    }

    /**
     * Inicializa todos los componentes
     */
    private void initializeComponents() {
        // Tabla personalizada
        userTable = new CustomTable();

        // Campo de búsqueda
        txtBuscar = new JTextField(20);
        txtBuscar.setToolTipText("Buscar por nombre o email...");

        // Botones de acción
        btnNuevo = new JButton("Nuevo Usuario");
        btnEditar = new JButton("Editar");
        btnEliminar = new JButton("Eliminar");
        btnRefrescar = new JButton("Refrescar");

        // Labels de estado
        lblStatus = new JLabel("Listo");
        lblTotal = new JLabel("Total: 0 usuarios");

        // Configurar botones
        configureButtons();
    }

    /**
     * Configura la apariencia de los botones
     */
    private void configureButtons() {
        // Tamaños
        Dimension buttonSize = new Dimension(120, 35);
        btnNuevo.setPreferredSize(buttonSize);
        btnEditar.setPreferredSize(buttonSize);
        btnEliminar.setPreferredSize(buttonSize);
        btnRefrescar.setPreferredSize(new Dimension(100, 35));

        // Colores y estilos
        btnNuevo.setBackground(new Color(76, 175, 80));
        btnNuevo.setForeground(Color.WHITE);
        btnNuevo.setFocusPainted(false);

        btnEditar.setBackground(new Color(33, 150, 243));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setFocusPainted(false);

        btnEliminar.setBackground(new Color(244, 67, 54));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFocusPainted(false);

        btnRefrescar.setBackground(new Color(158, 158, 158));
        btnRefrescar.setForeground(Color.WHITE);
        btnRefrescar.setFocusPainted(false);

        // Estados iniciales
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    /**
     * Organiza los componentes en el layout
     */
    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));

        // Panel superior - Búsqueda y botones
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Panel central - Tabla
        add(userTable, BorderLayout.CENTER);

        // Panel inferior - Estado y botones de acción
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        // Márgenes
        ((JComponent) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * Crea el panel superior con búsqueda
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));

        // Panel de búsqueda
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Buscar:"));
        searchPanel.add(txtBuscar);
        searchPanel.add(btnRefrescar);

        // Panel de información
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        infoPanel.add(lblTotal);

        panel.add(searchPanel, BorderLayout.WEST);
        panel.add(infoPanel, BorderLayout.EAST);

        return panel;
    }

    /**
     * Crea el panel inferior con botones y estado
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(btnNuevo);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);

        // Panel de estado
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.add(lblStatus);

        panel.add(buttonPanel, BorderLayout.WEST);
        panel.add(statusPanel, BorderLayout.EAST);

        return panel;
    }

    /**
     * Configura las propiedades de la ventana
     */
    private void configureWindow() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(800, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);

        // Icono de la aplicación (opcional)
        try {
            setIconImage(createDefaultIcon());
        } catch (Exception e) {
            // Si no se puede crear el icono, continuar sin él
        }
    }

    /**
     * Crea un icono por defecto simple
     */
    private Image createDefaultIcon() {
        int size = 32;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(33, 150, 243));
        g2.fillRoundRect(4, 4, size - 8, size - 8, 8, 8);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g2.drawString("U", 12, 22);
        g2.dispose();

        return image;
    }

    /**
     * Agrega todos los event listeners
     */
    private void addEventListeners() {
        // Selección en tabla
        userTable.addSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateButtonStates();
                }
            }
        });

        // Búsqueda en tiempo real
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                performSearch();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                performSearch();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                performSearch();
            }
        });

        // Botones de acción
        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showNewUserForm();
            }
        });

        btnEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSelectedUser();
            }
        });

        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedUser();
            }
        });

        btnRefrescar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadUsers();
            }
        });

        // Cerrar ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeApplication();
            }
        });

        // Doble clic en tabla para editar
        userTable.getTable().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && userTable.hasSelection()) {
                    editSelectedUser();
                }
            }
        });
    }

    // ================= OPERACIONES CRUD =================

    /**
     * Carga todos los usuarios desde la base de datos
     */
    private void loadUsers() {
        SwingUtilities.invokeLater(() -> {
            updateStatus("Cargando usuarios...");
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<List<User>, Void> worker = new SwingWorker<List<User>, Void>() {
                @Override
                protected List<User> doInBackground() throws Exception {
                    return userDAO.findAll();
                }

                @Override
                protected void done() {
                    try {
                        List<User> users = get();
                        userTable.loadUsers(users);
                        updateTotalLabel(users.size());
                        updateStatus("Usuarios cargados correctamente");
                        txtBuscar.setText(""); // Limpiar búsqueda
                    } catch (Exception e) {
                        handleError("Error al cargar usuarios", e);
                    } finally {
                        setCursor(Cursor.getDefaultCursor());
                        updateButtonStates();
                    }
                }
            };
            worker.execute();
        });
    }

    /**
     * Muestra el formulario para crear nuevo usuario
     */
    private void showNewUserForm() {
        UserForm form = new UserForm(this);
        form.setSaveListener(new UserForm.UserSaveListener() {
            @Override
            public void onUserSaved(User user, boolean isEdit) {
                createUser(user);
            }
        });
        form.setVisible(true);
    }

    /**
     * Crea un nuevo usuario en la base de datos
     */
    private void createUser(User user) {
        updateStatus("Creando usuario...");

        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return userDAO.create(user);
            }

            @Override
            protected void done() {
                try {
                    Integer id = get();
                    updateStatus("Usuario creado exitosamente");
                    loadUsers(); // Recargar tabla

                    // Seleccionar el nuevo usuario
                    SwingUtilities.invokeLater(() -> userTable.selectUser(id));

                } catch (Exception e) {
                    handleError("Error al crear usuario", e);
                }
            }
        };
        worker.execute();
    }

    /**
     * Edita el usuario seleccionado
     */
    private void editSelectedUser() {
        int userId = userTable.getSelectedUserId();
        if (userId == -1) {
            showWarning("Selecciona un usuario para editar");
            return;
        }

        updateStatus("Cargando datos del usuario...");

        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.findById(userId);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        showEditUserForm(user);
                    } else {
                        showError("No se pudo cargar el usuario seleccionado");
                    }
                    updateStatus("Listo");
                } catch (Exception e) {
                    handleError("Error al cargar usuario", e);
                }
            }
        };
        worker.execute();
    }

    /**
     * Muestra el formulario para editar usuario
     */
    private void showEditUserForm(User user) {
        UserForm form = new UserForm(this, user);
        form.setSaveListener(new UserForm.UserSaveListener() {
            @Override
            public void onUserSaved(User editedUser, boolean isEdit) {
                updateUser(editedUser);
            }
        });
        form.setVisible(true);
    }

    /**
     * Actualiza un usuario en la base de datos
     */
    private void updateUser(User user) {
        updateStatus("Actualizando usuario...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return userDAO.update(user);
            }

            @Override
            protected void done() {
                try {
                    Boolean success = get();
                    if (success) {
                        updateStatus("Usuario actualizado exitosamente");
                        loadUsers(); // Recargar tabla
                        SwingUtilities.invokeLater(() -> userTable.selectUser(user.getId()));
                    } else {
                        showError("No se pudo actualizar el usuario");
                    }
                } catch (Exception e) {
                    handleError("Error al actualizar usuario", e);
                }
            }
        };
        worker.execute();
    }

    /**
     * Elimina el usuario seleccionado
     */
    private void deleteSelectedUser() {
        int userId = userTable.getSelectedUserId();
        if (userId == -1) {
            showWarning("Selecciona un usuario para eliminar");
            return;
        }

        // Confirmar eliminación
        int option = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que quieres eliminar este usuario?\n" +
                        "Esta acción no se puede deshacer.",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            deleteUser(userId);
        }
    }

    /**
     * Elimina un usuario de la base de datos
     */
    private void deleteUser(int userId) {
        updateStatus("Eliminando usuario...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return userDAO.delete(userId);
            }

            @Override
            protected void done() {
                try {
                    Boolean success = get();
                    if (success) {
                        updateStatus("Usuario eliminado exitosamente");
                        loadUsers(); // Recargar tabla
                    } else {
                        showError("No se pudo eliminar el usuario");
                    }
                } catch (Exception e) {
                    handleError("Error al eliminar usuario", e);
                }
            }
        };
        worker.execute();
    }

    /**
     * Realiza búsqueda en tiempo real
     */
    private void performSearch() {
        String searchTerm = txtBuscar.getText().trim();

        if (searchTerm.isEmpty()) {
            loadUsers();
            return;
        }

        updateStatus("Buscando...");

        SwingWorker<List<User>, Void> worker = new SwingWorker<List<User>, Void>() {
            @Override
            protected List<User> doInBackground() throws Exception {
                return userDAO.search(searchTerm);
            }

            @Override
            protected void done() {
                try {
                    List<User> users = get();
                    userTable.loadUsers(users);
                    updateTotalLabel(users.size());
                    updateStatus("Búsqueda completada: " + users.size() + " resultado(s)");
                } catch (Exception e) {
                    handleError("Error en la búsqueda", e);
                } finally {
                    updateButtonStates();
                }
            }
        };
        worker.execute();
    }

    // ================= MÉTODOS DE UTILIDAD =================

    /**
     * Actualiza el estado de los botones según la selección
     */
    private void updateButtonStates() {
        boolean hasSelection = userTable.hasSelection();
        btnEditar.setEnabled(hasSelection);
        btnEliminar.setEnabled(hasSelection);
    }

    /**
     * Actualiza el label de estado
     */
    private void updateStatus(String message) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText(message);
        });
    }

    /**
     * Actualiza el label de total de usuarios
     */
    private void updateTotalLabel(int total) {
        SwingUtilities.invokeLater(() -> {
            lblTotal.setText("Total: " + total + " usuario" + (total != 1 ? "s" : ""));
        });
    }

    /**
     * Maneja errores de forma centralizada
     */
    private void handleError(String title, Exception e) {
        String message = e.getMessage() != null ? e.getMessage() : "Error desconocido";
        System.err.println(title + ": " + message);
        e.printStackTrace();

        SwingUtilities.invokeLater(() -> {
            updateStatus("Error: " + message);
            showError(title + ":\n" + message);
        });
    }

    /**
     * Muestra un mensaje de error
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Muestra un mensaje de advertencia
     */
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Advertencia",
                JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * Cierra la aplicación de forma segura
     */
    private void closeApplication() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que quieres salir?",
                "Confirmar Salida",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            updateStatus("Cerrando aplicación...");

            // Cerrar conexiones de base de datos
            try {
                com.servidor.model.DatabaseConnection.shutdown();
            } catch (Exception e) {
                System.err.println("Error al cerrar conexiones: " + e.getMessage());
            }

            System.out.println("✓ Aplicación cerrada correctamente");
            System.exit(0);
        }
    }

}