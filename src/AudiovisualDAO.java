import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AudiovisualDAO {

    public static List<Map<String, String>> getAll(String type) throws SQLException {
        List<Map<String, String>> results = new ArrayList<>();
        String sql = "SELECT * FROM audiovisuales WHERE tipo = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, type);
            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int columns = md.getColumnCount();
                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    for (int i = 1; i <= columns; i++) {
                        row.put(md.getColumnName(i), String.valueOf(rs.getObject(i)));
                    }
                    results.add(row);
                }
            }
        }
        return results;
    }

    public static boolean create(Map<String, String> data) throws SQLException {
        String type = data.get("tipo");
        String sql = "INSERT INTO audiovisuales (tipo, titulo, genero, ano, director, duracion, temporadas, tema) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, type);
            pstmt.setString(2, data.get("titulo"));
            pstmt.setString(3, data.get("genero"));
            pstmt.setInt(4, Integer.parseInt(data.get("ano")));
            
            pstmt.setString(5, type.equals("Pelicula") ? data.get("director") : null);
            pstmt.setInt(6, type.equals("Pelicula") ? Integer.parseInt(data.get("duracion")) : 0);
            pstmt.setInt(7, type.equals("Serie") ? Integer.parseInt(data.get("temporadas")) : 0);
            pstmt.setString(8, type.equals("Documental") ? data.get("tema") : null);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public static boolean update(Map<String, String> data) throws SQLException {
        String sql = "UPDATE audiovisuales SET titulo = ?, genero = ?, ano = ?, director = ?, duracion = ?, temporadas = ?, tema = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String type = data.get("tipo");
            pstmt.setString(1, data.get("titulo"));
            pstmt.setString(2, data.get("genero"));
            pstmt.setInt(3, Integer.parseInt(data.get("ano")));

            pstmt.setString(4, type.equals("Pelicula") ? data.get("director") : null);
            pstmt.setInt(5, type.equals("Pelicula") ? Integer.parseInt(data.get("duracion")) : 0);
            pstmt.setInt(6, type.equals("Serie") ? Integer.parseInt(data.get("temporadas")) : 0);
            pstmt.setString(7, type.equals("Documental") ? data.get("tema") : null);
            
            pstmt.setInt(8, Integer.parseInt(data.get("id")));

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public static boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM audiovisuales WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
}
