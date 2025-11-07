import java.sql.*;

public class FixRelationshipTypeData {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/rycrm-tenant-1?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "dianjisoft";
        
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            System.out.println("Database connection successful!");
            
            // View current data
            System.out.println("\n=== Relationship Type Data Before Fix ===");
            String selectSql = "SELECT relationship_id, relationship_type FROM evaluation_relationship";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(selectSql)) {
                while (rs.next()) {
                    int id = rs.getInt("relationship_id");
                    String type = rs.getString("relationship_type");
                    System.out.println("ID: " + id + ", Relationship Type: " + type);
                }
            }
            
            // Fix relationship type data
            System.out.println("\n=== Starting Relationship Type Data Fix ===");
            
            // Fix superior relationship
            String updateSql1 = "UPDATE evaluation_relationship SET relationship_type = '1' WHERE relationship_type = '上级' OR relationship_type = 'ä¸çº§'";
            int count1 = executeUpdate(conn, updateSql1, "Superior");
            
            // Fix peer relationship
            String updateSql2 = "UPDATE evaluation_relationship SET relationship_type = '2' WHERE relationship_type = '同级' OR relationship_type = 'åçº§'";
            int count2 = executeUpdate(conn, updateSql2, "Peer");
            
            // Fix subordinate relationship
            String updateSql3 = "UPDATE evaluation_relationship SET relationship_type = '3' WHERE relationship_type = '下级'";
            int count3 = executeUpdate(conn, updateSql3, "Subordinate");
            
            System.out.println("\n=== Fix Completed ===");
            System.out.println("Fixed Superior relationships: " + count1 + " records");
            System.out.println("Fixed Peer relationships: " + count2 + " records");
            System.out.println("Fixed Subordinate relationships: " + count3 + " records");
            
            // View fixed data
            System.out.println("\n=== Relationship Type Data After Fix ===");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(selectSql)) {
                while (rs.next()) {
                    int id = rs.getInt("relationship_id");
                    String type = rs.getString("relationship_type");
                    System.out.println("ID: " + id + ", Relationship Type: " + type);
                }
            }
            
            System.out.println("\nRelationship type data fix completed!");
            
        } catch (SQLException e) {
            System.err.println("Database operation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static int executeUpdate(Connection conn, String sql, String typeName) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            int count = stmt.executeUpdate(sql);
            System.out.println("Fixed " + typeName + " relationships: " + count + " records");
            return count;
        }
    }
}