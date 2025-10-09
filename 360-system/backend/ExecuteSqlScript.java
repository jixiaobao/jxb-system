import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

public class ExecuteSqlScript {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String password = "dianjisoft";
        // 默认使用指定脚本，如果提供了命令行参数则使用参数指定的脚本
        String sqlScriptPath = "d:\\jxb-system\\360-system\\sql\\evaluation_template.sql";
        if (args.length > 0) {
            sqlScriptPath = args[0];
        }

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Database connected successfully");
            
            // Read SQL script
            List<String> sqlStatements = readSqlScript(sqlScriptPath);
            
            // Execute SQL statements
            Statement stmt = conn.createStatement();
            for (String sql : sqlStatements) {
                if (!sql.trim().isEmpty() && !sql.trim().startsWith("--")) {
                    System.out.println("Executing SQL: " + sql);
                    
                    // Check if the SQL statement is a query (returns result set)
                    if (sql.trim().toLowerCase().startsWith("select") || 
                        sql.trim().toLowerCase().startsWith("describe") || 
                        sql.trim().toLowerCase().startsWith("show")) {
                        try (ResultSet rs = stmt.executeQuery(sql)) {
                            System.out.println("Query executed successfully");
                            
                            // Get result set metadata
                            ResultSetMetaData metaData = rs.getMetaData();
                            int columnCount = metaData.getColumnCount();
                            
                            // Print column names
                            System.out.println("\nQuery Results:");
                            for (int i = 1; i <= columnCount; i++) {
                                System.out.print(metaData.getColumnName(i) + "\t");
                            }
                            System.out.println();
                            
                            // Print row data
                            while (rs.next()) {
                                for (int i = 1; i <= columnCount; i++) {
                                    System.out.print(rs.getString(i) + "\t");
                                }
                                System.out.println();
                            }
                        }
                    } else {
                        // For update/insert/delete/ddl statements
                        int rowsAffected = stmt.executeUpdate(sql);
                        System.out.println("Execution successful, rows affected: " + rowsAffected);
                    }
                }
            }
            
            System.out.println("\nAll SQL statements executed successfully!");
            
        } catch (Exception e) {
            System.err.println("Execution failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static List<String> readSqlScript(String filePath) throws Exception {
        List<String> statements = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sb.append(line);
                if (line.endsWith(";")) {
                    statements.add(sb.toString());
                    sb.setLength(0);
                }
            }
        }
        
        return statements;
    }
}