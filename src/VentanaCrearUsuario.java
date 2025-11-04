import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class VentanaCrearUsuario extends JFrame {
    private JTextField usernameInput;
    private JTextField passwordInput;
    private JButton saveUser;
    private JPanel createUser;
    private JButton volverAtrasButton;
    private JLabel crearUsuarioLabel;

    public VentanaCrearUsuario() {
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

                try (Socket socket = new Socket("localhost", 12345);
                     ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
                     ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {

                    oos.writeObject("CREATE_USER");
                    oos.writeObject(new Usuario(username, password));

                    String response = (String) ois.readObject();

                    if ("SUCCESS".equals(response)) {
                        JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                                "Usuario creado: " + username, "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        limpiarCampos();
                    } else {
                        JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                                "El usuario ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(VentanaCrearUsuario.this,
                            "Error de conexión con el servidor.", "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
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