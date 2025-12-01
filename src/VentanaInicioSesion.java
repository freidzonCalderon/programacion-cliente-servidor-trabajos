import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaInicioSesion extends JFrame {
    private JTextField usernameInput;
    private JButton logIn;
    private JButton createNewUser;
    private JPasswordField passwordField;
    private JPanel panel1;
    private final ClientManager clientManager;

    public VentanaInicioSesion() {
        setTitle("Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setContentPane(panel1);

        this.clientManager = ClientManager.getInstance();

        logIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameInput.getText().trim();
                String password = new String(passwordField.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(VentanaInicioSesion.this,
                            "Por favor, completa ambos campos.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!clientManager.connect()) {
                    JOptionPane.showMessageDialog(VentanaInicioSesion.this,
                            "Error de conexión con el servidor.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String command = "LOGIN;" + username + ";" + password;
                String response = clientManager.sendCommand(command);

                if ("LOGIN_SUCCESS".equals(response)) {
                    dispose();
                    new VentanaMenuPrincipal(username, clientManager).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(VentanaInicioSesion.this,
                            "Usuario o contraseña incorrectos.", "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        createNewUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VentanaCrearUsuario(clientManager).setVisible(true);
            }
        });
    }
}
