import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

public class ClientManager {

    private static ClientManager instance;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 9999;

    private ClientManager() {
    }

    public static synchronized ClientManager getInstance() {
        if (instance == null) {
            instance = new ClientManager();
        }
        return instance;
    }

    public boolean connect() {
        try {
            if (socket == null || socket.isClosed()) {
                socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            }
            return true;
        } catch (UnknownHostException e) {
            System.err.println("Error: Servidor no encontrado en " + SERVER_ADDRESS + ":" + SERVER_PORT);
            return false;
        } catch (IOException e) {
            System.err.println("Error de I/O al conectar con el servidor: " + e.getMessage());
            return false;
        }
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al desconectar: " + e.getMessage());
        }
    }

    public String sendCommand(String command) {
        if (out == null || in == null) {
            System.err.println("Error: No conectado al servidor.");
            return "ERROR;No conectado";
        }
        try {
            out.println(command);
            return in.readLine();
        } catch (IOException e) {
            System.err.println("Error al enviar comando '" + command + "': " + e.getMessage());
            return "ERROR;" + e.getMessage();
        }
    }

    public List<String> sendCommandWithMultiLineResponse(String command) {
        if (out == null || in == null) {
            System.err.println("Error: No conectado al servidor.");
            return null;
        }
        try {
            out.println(command);
            List<String> response = new ArrayList<>();
            String line;
            if ((line = in.readLine()) != null && line.equals("DATA_START")) {
                while ((line = in.readLine()) != null && !line.equals("DATA_END")) {
                    response.add(line);
                }
            }
            return response;
        } catch (IOException e) {
            System.err.println("Error al enviar comando '" + command + "': " + e.getMessage());
            return null;
        }
    }
}
