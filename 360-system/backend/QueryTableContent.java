import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class QueryTableContent {
    public static void main(String[] args) {
        // Connection URL
        String url = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = "dianjisoft";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Database connected successfully");
            
            // Clear table
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("TRUNCATE TABLE evaluation_template");
            System.out.println("Table cleared");
            
            // Insert 8 records with English names
            String insertSql = "INSERT INTO evaluation_template (template_name, status, tenant_id) VALUES " +
                              "('Template 1', '0', 1), " +
                              "('Template 2', '1', 1), " +
                              "('Template 3', '0', 1), " +
                              "('Template 4', '0', 1), " +
                              "('Template 5', '1', 1), " +
                              "('Template 6', '0', 1), " +
                              "('Template 7', '1', 1), " +
                              "('Template 8', '0', 1)";
            
            int count = stmt.executeUpdate(insertSql);
            System.out.println("Inserted " + count + " records");
            
            // Verify records
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM evaluation_template");
            if (rs.next()) {
                System.out.println("Total records in database: " + rs.getInt("total"));
            }
            
            // Show all records
            rs = stmt.executeQuery("SELECT templateId, template_name FROM evaluation_template");
            System.out.println("Records inserted:");
            while (rs.next()) {
                System.out.println(rs.getLong("templateId") + ": " + rs.getString("template_name"));
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}