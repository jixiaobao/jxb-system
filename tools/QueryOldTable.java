import java.sql.*;

public class QueryOldTable {
    public static void main(String[] args) {
        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            String url = "jdbc:mysql://localhost:3306/rycrm-tenant-1?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8";
            String user = "root";
            String password = "dianjisoft";
            Connection conn = DriverManager.getConnection(url, user, password);
            
            Statement stmt = conn.createStatement();
            
            // Query table structure
            System.out.println("===== evaluation_template_old Table Structure =====");
            ResultSet rs = stmt.executeQuery("DESCRIBE evaluation_template_old");
            while (rs.next()) {
                System.out.println(rs.getString(1) + "\t" + rs.getString(2) + "\t" + rs.getString(3));
            }
            rs.close();
            
            // Query table data
            System.out.println("\n===== evaluation_template_old Table Data =====");
            rs = stmt.executeQuery("SELECT * FROM evaluation_template_old");
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // Print column names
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
                System.out.println("No data");
            }
            
            // Close resources
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}