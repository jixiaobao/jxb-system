import java.sql.*;

/**
 * 检查表结构工具
 */
public class CheckTableStructure {
    private static final String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";
    
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SHOW CREATE TABLE evaluation_template";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    System.out.println("表结构:");
                    System.out.println(rs.getString(2));
                }
            }
            
            // 获取所有字段名
            System.out.println("\n所有字段:");
            sql = "DESCRIBE evaluation_template";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    System.out.println("字段名: " + rs.getString(1) + ", 类型: " + rs.getString(2));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}