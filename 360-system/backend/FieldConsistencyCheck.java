import java.sql.*;

public class FieldConsistencyCheck {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "dianjisoft";
        
        try {
            // 显式加载MySQL驱动
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return;
        }
        
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("=== 数据库字段检查 ===");
            checkTableColumns(conn, "evaluation_template");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    static void checkTableColumns(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_KEY " +
                    "FROM INFORMATION_SCHEMA.COLUMNS " +
                    "WHERE TABLE_NAME = ? AND TABLE_SCHEMA = DATABASE()";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tableName);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("表 " + tableName + " 的字段结构:");
            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                String dataType = rs.getString("DATA_TYPE");
                String isNullable = rs.getString("IS_NULLABLE");
                String columnKey = rs.getString("COLUMN_KEY");
                
                System.out.println("□ " + columnName + " | " + dataType +
                                  " | " + (columnKey.equals("PRI") ? "主键" : "") +
                                  " | " + (isNullable.equals("NO") ? "非空" : "可空"));
            }
        }
    }
}