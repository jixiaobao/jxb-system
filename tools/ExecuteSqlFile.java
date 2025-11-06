import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExecuteSqlFile {
    public static void main(String[] args) {
        // Check arguments
        if (args.length == 0) {
            System.out.println("Usage: java ExecuteSqlFile <sql_file_path>");
            return;
        }
        
        String sqlFilePath = args[0];
        
        // Database connection info (from QueryDatabase.java)
        String url = "jdbc:mysql://localhost:3306/rycrm-master?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "dianjisoft";
        
        Connection conn = null;
        Statement stmt = null;
        
        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            System.out.println("Connecting to database...");
            conn = DriverManager.getConnection(url, username, password);
            
            // Create Statement
            stmt = conn.createStatement();
            
            // Read SQL file
            System.out.println("Reading SQL file: " + sqlFilePath);
            List<String> sqlStatements = readSqlFile(sqlFilePath);
            
            // Execute each SQL statement
            System.out.println("Executing SQL statements...");
            for (String sql : sqlStatements) {
                if (!sql.trim().isEmpty() && !sql.trim().startsWith("--")) {
                    System.out.println("Executing: " + sql);
                    if (sql.trim().toUpperCase().startsWith("SELECT")) {
                        // For SELECT statements, execute query
                        executeQuery(stmt, sql);
                    } else {
                        // For other statements, execute update
                        int rowsAffected = stmt.executeUpdate(sql);
                        System.out.println("Rows affected: " + rowsAffected);
                    }
                }
            }
            
            System.out.println("\nSQL execution completed successfully!");
            
        } catch (ClassNotFoundException e) {
            System.out.println("Driver load failed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database operation failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Close resources
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Close resources failed: " + e.getMessage());
            }
        }
    }
    
    private static List<String> readSqlFile(String filePath) throws Exception {
        List<String> statements = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip comments
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sb.append(line);
                if (line.endsWith(";")) {
                    statements.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(" ");
                }
            }
        }
        
        return statements;
    }
    
    private static void executeQuery(Statement stmt, String sql) throws SQLException {
        ResultSet rs = null;
        try {
            rs = stmt.executeQuery(sql);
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
                System.out.println("No data returned");
            }
        } finally {
            if (rs != null) rs.close();
        }
    }
}