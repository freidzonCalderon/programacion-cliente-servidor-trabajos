import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class VentanaGestionAudiovisual extends JDialog {
    private JPanel panelMain;
    private JComboBox<String> comboTipo;
    private JTextField txtTitulo;
    private JTextField txtGenero;
    private JSpinner spinnerAno;
    private JPanel panelEspecifico;
    private JPanel panelBotones;
    private JLabel labelTipo;
    private JLabel labelTitulo;
    private JLabel labelGenero;
    private JLabel labelAno;
    private JPanel panelPelicula;
    private JLabel labelDuracion;
    private JSpinner spinnerDuracion;
    private JPanel panelSerie;
    private JLabel labelTemporadas;
    private JSpinner spinnerTemporadas;
    private JPanel panelDocumental;
    private JLabel labelTema;
    private JTextField txtTema;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final ClientManager clientManager;
    private final Map<String, String> itemToEdit;
    private final Runnable onSaveCallback;

    public VentanaGestionAudiovisual(JFrame parent, ClientManager clientManager, Map<String, String> itemToEdit, Runnable onSaveCallback) {
        super(parent, true);
        this.clientManager = clientManager;
        this.itemToEdit = itemToEdit;
        this.onSaveCallback = onSaveCallback;

        initComponents();
        setupListeners();

        if (itemToEdit != null) {
            setTitle("Editar Audiovisual");
            populateFields();
        } else {
            setTitle("Añadir Audiovisual");
        }
    }

    private void initComponents() {
        setContentPane(panelMain);
        pack();
        setLocationRelativeTo(getParent());

        labelTipo.setText("Tipo:");
        labelTitulo.setText("Título:");
        labelGenero.setText("Género:");
        labelAno.setText("Año:");
        labelDuracion.setText("Duración (min):");
        labelTemporadas.setText("Temporadas:");
        labelTema.setText("Tema:");

        btnGuardar.setText("Guardar");
        btnCancelar.setText("Cancelar");

        comboTipo.addItem("Pelicula");
        comboTipo.addItem("Serie");
        comboTipo.addItem("Documental");

        spinnerAno.setModel(new SpinnerNumberModel(2024, 1888, 2100, 1));
        spinnerDuracion.setModel(new SpinnerNumberModel(120, 1, 1000, 1));
        spinnerTemporadas.setModel(new SpinnerNumberModel(1, 1, 100, 1));
    }

    private void setupListeners() {
        comboTipo.addActionListener(e -> updateSpecificPanel());

        btnGuardar.addActionListener(e -> save());

        btnCancelar.addActionListener(e -> dispose());

        updateSpecificPanel();
    }

    private void updateSpecificPanel() {
        String selectedType = (String) comboTipo.getSelectedItem();
        CardLayout cl = (CardLayout) (panelEspecifico.getLayout());
        if (selectedType != null) {
            cl.show(panelEspecifico, "Card" + selectedType);
        }
    }

    private void populateFields() {
        comboTipo.setSelectedItem(itemToEdit.get("tipo"));
        txtTitulo.setText(itemToEdit.get("titulo"));
        txtGenero.setText(itemToEdit.get("genero"));
        spinnerAno.setValue(Integer.parseInt(itemToEdit.getOrDefault("ano", "2024")));
        spinnerDuracion.setValue(Integer.parseInt(itemToEdit.getOrDefault("duracion", "0")));
        spinnerTemporadas.setValue(Integer.parseInt(itemToEdit.getOrDefault("temporadas", "0")));
        txtTema.setText(itemToEdit.get("tema"));
        comboTipo.setEnabled(false);
    }

    private void save() {
        String tipo = (String) comboTipo.getSelectedItem();
        String titulo = txtTitulo.getText();
        String genero = txtGenero.getText();
        int ano = (Integer) spinnerAno.getValue();

        if (titulo.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El título no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Map<String, String> dataMap = new HashMap<>();
        dataMap.put("tipo", tipo);
        dataMap.put("titulo", titulo);
        dataMap.put("genero", genero);
        dataMap.put("ano", String.valueOf(ano));

        switch (tipo) {
            case "Pelicula":
                dataMap.put("duracion", String.valueOf(spinnerDuracion.getValue()));
                break;
            case "Serie":
                dataMap.put("temporadas", String.valueOf(spinnerTemporadas.getValue()));
                break;
            case "Documental":
                dataMap.put("tema", txtTema.getText());
                break;
        }

        String command;
        StringBuilder dataPayload = new StringBuilder();
        for (Map.Entry<String, String> entry : dataMap.entrySet()) {
            dataPayload.append(entry.getKey()).append("=").append(entry.getValue()).append(";");
        }
        if (dataPayload.length() > 0) {
            dataPayload.setLength(dataPayload.length() - 1);
        }

        if (itemToEdit == null) {
            command = "CREATE;" + dataPayload.toString();
        } else {
            command = "UPDATE;id=" + itemToEdit.get("id") + ";" + dataPayload.toString();
        }

        String response = clientManager.sendCommand(command);

        if (response != null && (response.equals("CREATE_SUCCESS") || response.equals("UPDATE_SUCCESS"))) {
            JOptionPane.showMessageDialog(this, "Guardado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            onSaveCallback.run();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + response, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
