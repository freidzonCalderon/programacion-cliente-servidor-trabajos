import javax.swing.*;
import java.io.*;
import java.net.Socket;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final JTextArea logTextArea;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket, JTextArea logTextArea) {
        this.clientSocket = socket;
        this.logTextArea = logTextArea;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                log("Comando recibido: " + inputLine);
                String[] parts = inputLine.split(";", 2);
                String command = parts[0];

                try {
                    switch (command) {
                        case "LOGIN":
                            handleLogin(parts[1]);
                            break;
                        case "REGISTER":
                            handleRegister(parts[1]);
                            break;
                        case "GET_ALL":
                            handleGetAll(parts[1]);
                            break;
                        case "CREATE":
                            handleCreate(parts[1]);
                            break;
                        case "UPDATE":
                            handleUpdate(parts[1]);
                            break;
                        case "DELETE":
                            handleDelete(parts[1]);
                            break;
                        default:
                            out.println("ERROR;Comando desconocido");
                            break;
                    }
                } catch (SQLException e) {
                    out.println("ERROR;Error de base de datos: " + e.getMessage());
                    log("Error de SQL: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            log("Cliente desconectado: " + clientSocket.getInetAddress());
        } catch (Exception e) {
            log("Error en ClientHandler: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleLogin(String data) throws SQLException {
        String[] credentials = data.split(";");
        boolean success = UsuarioDAO.validarLogin(credentials[0], credentials[1]);
        if (success) {
            out.println("LOGIN_SUCCESS");
            log("Usuario '" + credentials[0] + "' ha iniciado sesión.");
        } else {
            out.println("LOGIN_FAILURE");
            log("Intento de inicio de sesión fallido para '" + credentials[0] + "'.");
        }
    }

    private void handleRegister(String data) throws SQLException {
        String[] credentials = data.split(";");
        try {
            boolean success = UsuarioDAO.registrarUsuario(credentials[0], credentials[1]);
            if (success) {
                out.println("REGISTER_SUCCESS");
                log("Nuevo usuario '" + credentials[0] + "' registrado.");
            } else {
                out.println("REGISTER_FAILURE");
            }
        } catch (SQLException e) {
            if (e.getSQLState().startsWith("23")) {
                out.println("REGISTER_FAILURE;El usuario ya existe");
            } else {
                throw e;
            }
        }
    }

    private void handleGetAll(String type) throws SQLException {
        List<Map<String, String>> results = AudiovisualDAO.getAll(type);
        
        StringBuilder response = new StringBuilder("DATA_START\n");
        if (results != null && !results.isEmpty()) {
            for (Map<String, String> row : results) {
                String rowStr = row.entrySet().stream()
                                   .map(entry -> entry.getKey() + "=" + entry.getValue())
                                   .collect(Collectors.joining(","));
                response.append(rowStr).append("\n");
            }
        }
        response.append("DATA_END");
        out.println(response.toString());
        log("Enviando lista de " + type + "s.");
    }

    private void handleCreate(String data) throws SQLException {
        Map<String, String> dataMap = parseData(data);
        boolean success = AudiovisualDAO.create(dataMap);
        if (success) {
            out.println("CREATE_SUCCESS");
            log("Nuevo " + dataMap.get("tipo") + " creado: " + dataMap.get("titulo"));
        } else {
            out.println("CREATE_FAILURE");
        }
    }

    private void handleUpdate(String data) throws SQLException {
        Map<String, String> dataMap = parseData(data);
        boolean success = AudiovisualDAO.update(dataMap);
        if (success) {
            out.println("UPDATE_SUCCESS");
            log("Audiovisual ID " + dataMap.get("id") + " actualizado.");
        } else {
            out.println("UPDATE_FAILURE");
        }
    }

    private void handleDelete(String idStr) throws SQLException {
        boolean success = AudiovisualDAO.delete(Integer.parseInt(idStr));
        if (success) {
            out.println("DELETE_SUCCESS");
            log("Audiovisual ID " + idStr + " eliminado.");
        } else {
            out.println("DELETE_FAILURE");
        }
    }

    private Map<String, String> parseData(String data) {
        Map<String, String> map = new HashMap<>();
        String[] pairs = data.split(";");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> logTextArea.append(message + "\n"));
    }
}
