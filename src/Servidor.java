import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private final int puerto;
    private final JTextArea logTextArea;

    public Servidor(int puerto, JTextArea logTextArea) {
        this.puerto = puerto;
        this.logTextArea = logTextArea;
    }

    public void iniciar() {
        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            log("Servidor esperando conexiones en el puerto " + puerto + "...");
            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                log("Cliente conectado desde " + clientSocket.getInetAddress());
                new Thread(new ClientHandler(clientSocket, logTextArea)).start();
            }
        } catch (IOException e) {
            log("Error en el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void log(String mensaje) {
        SwingUtilities.invokeLater(() -> logTextArea.append(mensaje + "\n"));
    }
}
