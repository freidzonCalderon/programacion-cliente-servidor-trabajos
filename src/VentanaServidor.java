import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaServidor extends JFrame {
    private JPanel panelMain;
    private JTextArea textAreaLog;
    private JButton btnIniciarServidor;

    private Servidor servidor;

    public VentanaServidor() {
        super("Servidor");
        setContentPane(panelMain);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        btnIniciarServidor.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarServidor();
            }
        });
    }

    private void iniciarServidor() {
        btnIniciarServidor.setEnabled(false);
        
        Thread setupThread = new Thread(() -> {
            DatabaseSetup.inicializarBaseDeDatos(textAreaLog);

            SwingUtilities.invokeLater(() -> textAreaLog.append("Iniciando servidor de aplicaciones...\n"));
            servidor = new Servidor(9999, textAreaLog);
            servidor.iniciar();
        });

        setupThread.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new VentanaServidor().setVisible(true);
            }
        });
    }
}
