import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VentanaMenuPrincipal extends JFrame {
    private JPanel panelMain;
    private JTabbedPane tabbedPane;
    private JPanel panelPeliculas;
    private JButton btnAgregarPelicula;
    private JButton btnEditarPelicula;
    private JButton btnEliminarPelicula;
    private JTable tablePeliculas;
    private JPanel panelSeries;
    private JButton btnAgregarSerie;
    private JButton btnEditarSerie;
    private JButton btnEliminarSerie;
    private JTable tableSeries;
    private JPanel panelDocumentales;
    private JButton btnAgregarDocumental;
    private JButton btnEditarDocumental;
    private JButton btnEliminarDocumental;
    private JTable tableDocumentales;

    private final ClientManager clientManager;
    private final String username;

    public VentanaMenuPrincipal(String username, ClientManager clientManager) {
        this.username = username;
        this.clientManager = clientManager;

        initComponents();
        setupListeners();
        loadAllData();
    }

    private void initComponents() {
        setTitle("Menú Principal - Usuario: " + username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setContentPane(panelMain);

        btnAgregarPelicula.setText("Añadir");
        btnEditarPelicula.setText("Editar");
        btnEliminarPelicula.setText("Eliminar");
        btnAgregarSerie.setText("Añadir");
        btnEditarSerie.setText("Editar");
        btnEliminarSerie.setText("Eliminar");
        btnAgregarDocumental.setText("Añadir");
        btnEditarDocumental.setText("Editar");
        btnEliminarDocumental.setText("Eliminar");

        setupTable(tablePeliculas);
        setupTable(tableSeries);
        setupTable(tableDocumentales);
    }

    private void setupTable(JTable table) {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void setupListeners() {
        btnAgregarPelicula.addActionListener(e -> addAudiovisual("Pelicula"));
        btnEditarPelicula.addActionListener(e -> editAudiovisual(tablePeliculas, "Pelicula"));
        btnEliminarPelicula.addActionListener(e -> deleteAudiovisual(tablePeliculas, "Pelicula"));

        btnAgregarSerie.addActionListener(e -> addAudiovisual("Serie"));
        btnEditarSerie.addActionListener(e -> editAudiovisual(tableSeries, "Serie"));
        btnEliminarSerie.addActionListener(e -> deleteAudiovisual(tableSeries, "Serie"));

        btnAgregarDocumental.addActionListener(e -> addAudiovisual("Documental"));
        btnEditarDocumental.addActionListener(e -> editAudiovisual(tableDocumentales, "Documental"));
        btnEliminarDocumental.addActionListener(e -> deleteAudiovisual(tableDocumentales, "Documental"));
    }

    private void loadAllData() {
        loadDataForTable(tablePeliculas, "Pelicula");
        loadDataForTable(tableSeries, "Serie");
        loadDataForTable(tableDocumentales, "Documental");
    }

    private void loadDataForTable(JTable table, String type) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<String> response = clientManager.sendCommandWithMultiLineResponse("GET_ALL;" + type);
        if (response == null) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos del servidor.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!response.isEmpty()) {
            String[] firstRow = response.get(0).split(",");
            String[] columns = new String[firstRow.length];
            for (int i = 0; i < firstRow.length; i++) {
                columns[i] = firstRow[i].split("=")[0];
            }
            model.setColumnIdentifiers(columns);
        } else {
             model.setColumnIdentifiers(new String[]{"ID", "Titulo", "Genero", "Año"});
        }


        for (String rowStr : response) {
            String[] pairs = rowStr.split(",");
            Object[] rowData = new Object[pairs.length];
            for (int i = 0; i < pairs.length; i++) {
                rowData[i] = pairs[i].split("=")[1];
            }
            model.addRow(rowData);
        }
    }

    private void addAudiovisual(String type) {
        Map<String, String> item = new HashMap<>();
        item.put("tipo", type);
        VentanaGestionAudiovisual dialog = new VentanaGestionAudiovisual(this, clientManager, null, () -> loadDataForTable(getTableForType(type), type));
        dialog.setVisible(true);
    }

    private void editAudiovisual(JTable table, String type) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona un item para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Map<String, String> itemToEdit = new HashMap<>();
        for (int i = 0; i < model.getColumnCount(); i++) {
            String colName = model.getColumnName(i);
            String value = model.getValueAt(selectedRow, i).toString();
            itemToEdit.put(colName, value);
        }
        itemToEdit.put("tipo", type);

        VentanaGestionAudiovisual dialog = new VentanaGestionAudiovisual(this, clientManager, itemToEdit, () -> loadDataForTable(table, type));
        dialog.setVisible(true);
    }

    private void deleteAudiovisual(JTable table, String type) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona un item para eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Estás seguro de que quieres eliminar este item?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String id = (String) table.getModel().getValueAt(selectedRow, 0);
        String response = clientManager.sendCommand("DELETE;" + id);

        if ("DELETE_SUCCESS".equals(response)) {
            JOptionPane.showMessageDialog(this, "Item eliminado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            loadDataForTable(table, type);
        } else {
            JOptionPane.showMessageDialog(this, "Error al eliminar: " + response, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTable getTableForType(String type) {
        switch (type) {
            case "Pelicula": return tablePeliculas;
            case "Serie": return tableSeries;
            case "Documental": return tableDocumentales;
            default: return null;
        }
    }
}
