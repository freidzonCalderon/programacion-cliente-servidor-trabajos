import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream());
             ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream())) {

            String command = (String) ois.readObject();

            if ("CREATE_USER".equals(command)) {
                Usuario newUser = (Usuario) ois.readObject();
                if (Servidor.registrarUsuario(newUser)) {
                    oos.writeObject("SUCCESS");
                } else {
                    oos.writeObject("FAILURE");
                }
            } else if ("LOGIN".equals(command)) {
                String username = (String) ois.readObject();
                String password = (String) ois.readObject();
                if (Servidor.validarUsuario(username, password)) {
                    oos.writeObject("SUCCESS");
                } else {
                    oos.writeObject("FAILURE");
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
