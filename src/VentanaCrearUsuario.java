import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaCrearUsuario extends JFrame {
    private JTextField usernameInput;
    private JTextField passwordInput;
    private JButton saveUser;
    private JPanel createUser;
    private JButton volverAtrasButton;
    private JLabel crearUsuarioLabel;

    private final ClientManager clientManager;

    public VentanaCrearUsuario(ClientManager clientManager) {
        this.clientManager = clientManager;

        setTitle("Crear Usuario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setContentPane(createUser);

        saveUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameInput.getText().trim();
                String password = passwordInput.getText().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                            "Por favor, completa ambos campos.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!clientManager.connect()) {
                    JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                            "Error de conexión con el servidor.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String command = "REGISTER;" + username + ";" + password;
                String response = clientManager.sendCommand(command);

                if ("REGISTER_SUCCESS".equals(response)) {
                    JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                            "Usuario creado: " + username, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    limpiarCampos();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                            "El usuario ya existe o ha ocurrido un error.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        volverAtrasButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void limpiarCampos() {
        usernameInput.setText("");
        passwordInput.setText("");
    }
}