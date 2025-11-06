import java.sql.*;

public class QueryDatabase {
    public static void main(String[] args) {
        // Database connection info
        String url = "jdbc:mysql://localhost:3306/rycrm-master?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "dianjisoft";
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            System.out.println("Connecting to database...");
            conn = DriverManager.getConnection(url, username, password);
            
            // Create Statement
            stmt = conn.createStatement();
            
            // Execute query for all menus with menu_type = 'C' (菜单) or 'M' (目录)
            System.out.println("Querying all menu and directory items...");
            rs = stmt.executeQuery("SELECT menu_id, menu_name, path FROM sys_menu WHERE menu_type IN ('C', 'M') ORDER BY menu_name");
            
            // Get metadata
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // Print column names
            System.out.println("Table Data:");
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println();
            
            // Print data
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
            
            if (!hasData) {
                System.out.println("No data in table");
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("Driver load failed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database operation failed: " + e.getMessage());
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Close resources failed: " + e.getMessage());
            }
        }
    }
}