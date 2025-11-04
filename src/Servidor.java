import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Servidor {

    private static final String ARCHIVO_USUARIOS = "usuarios.dat";
    private static ArrayList<Usuario> usuarios;

    public static void main(String[] args) {
        usuarios = cargarUsuariosDesdeArchivo();
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            System.out.println("Servidor esperando conexiones en el puerto 12345...");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Cliente conectado desde " + clientSocket.getInetAddress());
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private static synchronized ArrayList<Usuario> cargarUsuariosDesdeArchivo() {
        File file = new File(ARCHIVO_USUARIOS);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (ArrayList<Usuario>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        return new ArrayList<>();
    }

    private static synchronized boolean guardarUsuariosEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_USUARIOS))) {
            oos.writeObject(usuarios);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static synchronized boolean registrarUsuario(Usuario nuevoUsuario) {
        for (Usuario u : usuarios) {
            if (u.getName().equals(nuevoUsuario.getName())) {
                return false;
            }
        }
        usuarios.add(nuevoUsuario);
        return guardarUsuariosEnArchivo();
    }

    public static synchronized boolean validarUsuario(String username, String password) {
        for (Usuario u : usuarios) {
            if (u.getName().equals(username) && u.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }
}
