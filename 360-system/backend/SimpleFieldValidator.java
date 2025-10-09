import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class SimpleFieldValidator {
    // Valid database fields from central mapping dictionary (excluding primary key and create_time)
    private static final Set<String> VALID_FIELDS = new HashSet<>(Arrays.asList(
        "template_name", 
        "status", 
        "tenant_id"
    ));
    
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = "dianjisoft";
        String tableName = "evaluation_template";
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Database connected successfully");
            System.out.println("\n=== SIMPLE FIELD VALIDATION ===");
            System.out.println("Table: " + tableName);
            
            // Get all fields in the table
            System.out.println("\nActual fields in the table:");
            System.out.println("----------------------------------------");
            
            ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName + " LIMIT 0");
            java.sql.ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            Set<String> tableFields = new HashSet<>();
            
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                tableFields.add(columnName);
                System.out.println(columnName + " - " + metaData.getColumnTypeName(i));
            }
            rs.close();
            
            System.out.println("----------------------------------------");
            
            // Validate fields
            System.out.println("\nValidation Result:");
            System.out.println("----------------------------------------");
            
            boolean valid = true;
            
            // Check required fields existence
            System.out.println("Required fields check:");
            for (String field : VALID_FIELDS) {
                if (tableFields.contains(field)) {
                    System.out.println("PASS " + field + " - OK");
                } else {
                    System.out.println("FAIL " + field + " - MISSING");
                    valid = false;
                }
            }
            
            // Check for extra non-compliant fields (excluding id and create_time)
            System.out.println("\nExtra fields check:");
            for (String field : tableFields) {
                if (!VALID_FIELDS.contains(field) && !"id".equals(field) && !"create_time".equals(field)) {
                    System.out.println("FAIL " + field + " - INVALID (not in central dictionary)");
                    valid = false;
                }
            }
            
            System.out.println("----------------------------------------");
            
            // Final result
            if (valid) {
                System.out.println("PASS: Table structure complies with central field mapping dictionary!");
            } else {
                System.out.println("FAIL: Table structure contains issues, please check!");
            }
            
        } catch (Exception e) {
            System.err.println("Validation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}