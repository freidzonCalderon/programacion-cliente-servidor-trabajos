import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "media_db";
    private static final String DB_USER = "freidzon";
    private static final String DB_PASSWORD = "123";

    public static void inicializarBaseDeDatos(JTextArea logTextArea) {
        try {
            log(logTextArea, "Conectando al servidor MySQL...");
            Connection conn = DriverManager.getConnection(SERVER_URL, DB_USER, DB_PASSWORD);
            Statement stmt = conn.createStatement();
            log(logTextArea, "Conexión exitosa.");

            log(logTextArea, "Creando base de datos '" + DB_NAME + "' si no existe...");
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            log(logTextArea, "Base de datos asegurada.");

            stmt.close();
            conn.close();

            log(logTextArea, "Conectando a la base de datos '" + DB_NAME + "'...");
            conn = DriverManager.getConnection(SERVER_URL + DB_NAME, DB_USER, DB_PASSWORD);
            stmt = conn.createStatement();
            log(logTextArea, "Conexión exitosa.");

            log(logTextArea, "Creando tabla 'usuarios' si no existe...");
            String sqlUsuarios = "CREATE TABLE IF NOT EXISTS usuarios (" +
                                 "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                 "username VARCHAR(50) NOT NULL UNIQUE, " +
                                 "password VARCHAR(50) NOT NULL, " +
                                 "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                                 ")";
            stmt.executeUpdate(sqlUsuarios);
            log(logTextArea, "Tabla 'usuarios' asegurada.");

            log(logTextArea, "Creando tabla 'audiovisuales' si no existe...");
            String sqlAudiovisuales = "CREATE TABLE IF NOT EXISTS audiovisuales (" +
                                      "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                      "tipo VARCHAR(20) NOT NULL, " +
                                      "titulo VARCHAR(255) NOT NULL, " +
                                      "genero VARCHAR(100), " +
                                      "ano INT, " +
                                      "director VARCHAR(255), " +
                                      "duracion INT, " +
                                      "temporadas INT, " +
                                      "tema VARCHAR(255)" +
                                      ")";
            stmt.executeUpdate(sqlAudiovisuales);
            log(logTextArea, "Tabla 'audiovisuales' asegurada.");

            log(logTextArea, "¡La configuración de la base de datos ha finalizado con éxito!");

            stmt.close();
            conn.close();

        } catch (SQLException e) {
            log(logTextArea, "ERROR en la configuración de la base de datos: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar o configurar la base de datos MySQL.\n" +
                "Por favor, asegúrese de que MySQL está corriendo en el puerto 3306 y que las credenciales son correctas.\n\n" +
                "Error: " + e.getMessage(),
                "Error Crítico de Base de Datos",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void log(JTextArea logTextArea, String message) {
        if (logTextArea != null) {
            SwingUtilities.invokeLater(() -> logTextArea.append(message + "\n"));
        } else {
            System.out.println(message);
        }
    }
}
