import java.sql.*;

public class CheckTableStructure {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/rycrm-tenant-1?useSSL=false&serverTimezone=UTC";
        String username = "root";
        String password = "dianjisoft";

        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("Database connection successful!");

            DatabaseMetaData metaData = conn.getMetaData();
            String tableName = "evaluation_template";

            System.out.println("\n=== Table Structure Details ===");
            ResultSet columns = metaData.getColumns(null, null, tableName, null);
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String columnType = columns.getString("TYPE_NAME");
                int columnSize = columns.getInt("COLUMN_SIZE");
                String nullable = columns.getString("IS_NULLABLE");
                String remarks = columns.getString("REMARKS");
                String columnDef = columns.getString("COLUMN_DEF");

                System.out.println("Column: " + columnName);
                System.out.println("  Type: " + columnType + "(" + columnSize + ")");
                System.out.println("  Nullable: " + nullable);
                System.out.println("  Default: " + columnDef);
                System.out.println("  Remarks: " + remarks);
                System.out.println();
            }

            System.out.println("\n=== Primary Key Information ===");
            ResultSet primaryKeys = metaData.getPrimaryKeys(null, null, tableName);
            while (primaryKeys.next()) {
                String columnName = primaryKeys.getString("COLUMN_NAME");
                System.out.println("Primary Key Column: " + columnName);
            }

            System.out.println("\n=== Record Count ===");
            Statement stmt = conn.createStatement();
            ResultSet countResult = stmt.executeQuery("SELECT COUNT(*) AS record_count FROM " + tableName);
            if (countResult.next()) {
                System.out.println("Record Count: " + countResult.getInt("record_count"));
            }
            countResult.close();
            stmt.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}