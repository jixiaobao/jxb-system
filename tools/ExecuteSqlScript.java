import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.sql.*;
import java.nio.charset.StandardCharsets;

public class ExecuteSqlScript {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/rycrm-tenant-1?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "dianjisoft";
        String scriptPath = "d:\\RuoyiCRM-master\\tools\\add_unique_constraint.sql";

        Connection conn = null;
        Statement stmt = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, username, password);
            conn.setAutoCommit(false);
            stmt = conn.createStatement();
            System.out.println("Connected to database successfully.");

            StringBuilder sqlBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(scriptPath), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().startsWith("--") || line.trim().isEmpty()) {
                        continue;
                    }
                    sqlBuilder.append(line);
                    if (line.trim().endsWith(";")) {
                        String sql = sqlBuilder.toString();
                        System.out.println("Executing: " + sql);
                        stmt.executeUpdate(sql);
                        sqlBuilder.setLength(0);
                    }
                }
            }

            // 执行SHOW CREATE TABLE来验证约束是否已添加
            System.out.println("\n验证表结构和约束:");
            stmt.execute("SHOW CREATE TABLE evaluation_relationship");
            try (ResultSet rs = stmt.getResultSet()) {
                if (rs.next()) {
                    String createTableSQL = rs.getString(2);
                    System.out.println(createTableSQL);
                    
                    // 检查是否包含唯一约束
                    if (createTableSQL.contains("uk_evaluator_evaluatee_template")) {
                        System.out.println("\n✅ 唯一约束已成功添加！");
                    } else {
                        System.out.println("\n❌ 唯一约束添加失败。");
                    }
                }
            }

            conn.commit();
            System.out.println("SQL script executed successfully.");

        } catch (SQLException e) {
            System.out.println("数据库操作异常: " + e.getMessage());
            if (e.getMessage().contains("Duplicate entry")) {
                System.out.println("✅ 唯一约束生效：重复插入相同关系报错");
            }
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Transaction rolled back due to error.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Transaction rolled back due to error.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (stmt != null) {
                try { stmt.close(); } catch (SQLException e) {}
            }
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
    }
}