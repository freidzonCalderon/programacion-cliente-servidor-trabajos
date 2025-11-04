import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class VentanaInicioSesion extends JFrame {
    private JTextField usernameInput;
    private JButton logIn;
    private JButton createNewUser;
    private JPasswordField passwordField;
    private JPanel panel1;
    public VentanaInicioSesion() {
        setTitle("Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setContentPane(panel1);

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

                try (Socket socket = new Socket("localhost", 12345);
                     ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                     ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {

                    oos.writeObject("LOGIN");
                    oos.writeObject(username);
                    oos.writeObject(password);

                    String response = (String) ois.readObject();

                    if ("SUCCESS".equals(response)) {
                        dispose();
                        new VentanaMenuPrincipal(username).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(VentanaInicioSesion.this,
                                "Usuario o contraseña incorrectos.", "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(VentanaInicioSesion.this,
                            "Error de conexión con el servidor.", "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        });

        createNewUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VentanaCrearUsuario().setVisible(true);
            }
        });
    }
}
