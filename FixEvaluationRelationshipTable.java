import java.sql.*;

public class FixEvaluationRelationshipTable {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/rycrm-tenant-1?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "dianjisoft";
        
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            System.out.println("Successfully connected to database");
            
            // Check current table structure
            System.out.println("=== Current table structure ===");
            checkTableStructure(conn);
            
            // Modify field names to match entity class
            System.out.println("\n=== Modifying field names ===");
            alterTableFields(conn);
            
            // Verify modification results
            System.out.println("\n=== Table structure after modification ===");
            checkTableStructure(conn);
            
            // Check if data still exists
            System.out.println("\n=== Current data ===");
            checkTableData(conn);
            
            System.out.println("\n=== Repair completed ===");
            
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void checkTableStructure(Connection conn) throws SQLException {
        String sql = "DESC evaluation_relationship";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("Field\t\tType\t\tNullable\tDefault");
            System.out.println("------------------------------------------------------------");
            while (rs.next()) {
                String field = rs.getString(1);
                String type = rs.getString(2);
                String nullable = rs.getString(3);
                String defaultValue = rs.getString(4);
                
                System.out.printf("%-15s %-15s %-8s %-10s%n", 
                    field, type, nullable, defaultValue);
            }
        }
    }
    
    private static void alterTableFields(Connection conn) throws SQLException {
        String[] alterSqls = {
            "ALTER TABLE evaluation_relationship CHANGE COLUMN evaluatee_id evaluated_id INT COMMENT '被评价人ID'",
            "ALTER TABLE evaluation_relationship CHANGE COLUMN evaluation_type relationship_type VARCHAR(50) COMMENT '关系类型'"
        };
        
        for (String sql : alterSqls) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
                System.out.println("Executed successfully: " + sql);
            } catch (SQLException e) {
                System.err.println("Execution failed: " + sql);
                System.err.println("Error message: " + e.getMessage());
            }
        }
    }
    
    private static void checkTableData(Connection conn) throws SQLException {
        String sql = "SELECT * FROM evaluation_relationship LIMIT 10";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // Print table header
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println();
            
            // Print data
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
        }
    }
}