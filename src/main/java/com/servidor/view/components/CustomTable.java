package com.servidor.view.components;

import com.servidor.model.User;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Tabla personalizada para mostrar usuarios
 * Incluye funcionalidades de ordenamiento, selección y formateo
 */
public class CustomTable extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private TableRowSorter<DefaultTableModel> sorter;

    // Columnas de la tabla
    private static final String[] COLUMN_NAMES = {
            "ID", "Nombre", "Email", "Teléfono", "Fecha Creación"
    };

    // Anchos preferidos para las columnas
    private static final int[] COLUMN_WIDTHS = {
            50, 150, 200, 100, 120
    };

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Constructor
     */
    public CustomTable() {
        initializeComponents();
        setupLayout();
        configureTable();
    }

    /**
     * Inicializa los componentes de la tabla
     */
    private void initializeComponents() {
        // Crear modelo de tabla no editable
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabla de solo lectura
            }
        };

        // Crear tabla
        table = new JTable(tableModel);

        // Crear sorter para ordenamiento
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Crear scroll pane
        scrollPane = new JScrollPane(table);
    }

    /**
     * Configura el layout del panel
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);

        // Configurar el panel
        setBorder(BorderFactory.createTitledBorder("Lista de Usuarios"));
        setPreferredSize(new Dimension(650, 400));
    }

    /**
     * Configura las propiedades de la tabla
     */
    private void configureTable() {
        // Configurar selección
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);

        // Configurar apariencia
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setRowHeight(25);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        // Configurar header
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(230, 230, 230));
        table.getTableHeader().setReorderingAllowed(false);

        // Configurar anchos de columnas
        configureColumnWidths();

        // Configurar colores alternados
        table.setDefaultRenderer(Object.class, new AlternatingRowRenderer());

        // Configurar scroll
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    }

    /**
     * Configura los anchos de las columnas
     */
    private void configureColumnWidths() {
        for (int i = 0; i < COLUMN_WIDTHS.length && i < table.getColumnCount(); i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(COLUMN_WIDTHS[i]);

            // Configurar ancho mínimo para ID
            if (i == 0) {
                column.setMinWidth(40);
                column.setMaxWidth(80);
            }
        }
    }

    /**
     * Carga una lista de usuarios en la tabla
     * @param users lista de usuarios a mostrar
     */
    public void loadUsers(List<User> users) {
        // Limpiar tabla actual
        clearTable();

        if (users == null || users.isEmpty()) {
            showEmptyMessage();
            return;
        }

        // Agregar usuarios a la tabla
        for (User user : users) {
            addUserToTable(user);
        }

        // Actualizar UI
        tableModel.fireTableDataChanged();

        System.out.println("✓ Tabla actualizada: " + users.size() + " usuarios cargados");
    }

    /**
     * Agrega un usuario individual a la tabla
     * @param user usuario a agregar
     */
    private void addUserToTable(User user) {
        if (user == null) return;

        Object[] rowData = {
                user.getId(),
                user.getNombre() != null ? user.getNombre() : "",
                user.getEmail() != null ? user.getEmail() : "",
                user.getTelefono() != null ? user.getTelefono() : "",
                user.getFechaCreacion() != null ?
                        user.getFechaCreacion().format(DATE_FORMATTER) : ""
        };

        tableModel.addRow(rowData);
    }

    /**
     * Limpia todos los datos de la tabla
     */
    public void clearTable() {
        tableModel.setRowCount(0);
    }

    /**
     * Muestra un mensaje cuando la tabla está vacía
     */
    private void showEmptyMessage() {
        Object[] emptyRow = {"", "No hay usuarios registrados", "", "", ""};
        tableModel.addRow(emptyRow);
    }

    /**
     * Obtiene el usuario seleccionado
     * @return ID del usuario seleccionado, o -1 si no hay selección
     */
    public int getSelectedUserId() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            return -1; // No hay selección
        }

        // Convertir índice de vista a índice de modelo (por el sorting)
        int modelRow = table.convertRowIndexToModel(selectedRow);

        Object idValue = tableModel.getValueAt(modelRow, 0);

        if (idValue instanceof Integer) {
            return (Integer) idValue;
        } else if (idValue instanceof String && !((String) idValue).isEmpty()) {
            try {
                return Integer.parseInt((String) idValue);
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        return -1;
    }

    /**
     * Selecciona un usuario por su ID
     * @param userId ID del usuario a seleccionar
     */
    public void selectUser(int userId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Object idValue = tableModel.getValueAt(i, 0);

            if (idValue instanceof Integer && (Integer) idValue == userId) {
                // Convertir índice de modelo a índice de vista
                int viewRow = table.convertRowIndexToView(i);
                table.setRowSelectionInterval(viewRow, viewRow);

                // Scroll hacia la fila seleccionada
                table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                return;
            }
        }
    }

    /**
     * Agrega un listener para selección de filas
     * @param listener listener a agregar
     */
    public void addSelectionListener(ListSelectionListener listener) {
        table.getSelectionModel().addListSelectionListener(listener);
    }

    /**
     * Obtiene la tabla interna (para operaciones avanzadas)
     * @return JTable interna
     */
    public JTable getTable() {
        return table;
    }

    /**
     * Obtiene el número total de filas
     * @return número de filas
     */
    public int getRowCount() {
        return tableModel.getRowCount();
    }

    /**
     * Verifica si hay una fila seleccionada
     * @return true si hay selección
     */
    public boolean hasSelection() {
        return table.getSelectedRow() != -1;
    }

    /**
     * Renderer personalizado para filas alternadas
     */
    private static class AlternatingRowRenderer extends javax.swing.table.DefaultTableCellRenderer {
        private static final Color EVEN_ROW_COLOR = Color.WHITE;
        private static final Color ODD_ROW_COLOR = new Color(248, 248, 248);
        private static final Color SELECTION_COLOR = new Color(184, 207, 229);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {

            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            if (isSelected) {
                component.setBackground(SELECTION_COLOR);
            } else {
                // Alternar colores de filas
                Color backgroundColor = (row % 2 == 0) ? EVEN_ROW_COLOR : ODD_ROW_COLOR;
                component.setBackground(backgroundColor);
            }

            return component;
        }
    }
}