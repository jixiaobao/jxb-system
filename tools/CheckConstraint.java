import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.ResultSetMetaData;

public class CheckConstraint {
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 数据库连接信息
            String url = "jdbc:mysql://localhost:3306/rycrm?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            String username = "root";
            String password = "";
            // 尝试使用空密码
            
            // 连接数据库
            System.out.println("正在连接数据库...");
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("数据库连接成功。");
            
            // 创建Statement
            stmt = conn.createStatement();
            
            // 查询表结构和约束信息
            String sql = "SHOW CREATE TABLE evaluation_relationship";
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                String createTableSQL = rs.getString(2);
                System.out.println("\n表创建SQL:\n" + createTableSQL);
                
                // 检查是否包含唯一约束
                if (createTableSQL.contains("UNIQUE KEY")) {
                    System.out.println("\n发现唯一约束！");
                } else {
                    System.out.println("\n未发现唯一约束！");
                }
                
                // 检查是否包含evaluator_id, evaluatee_id, template_id的组合约束
                if (createTableSQL.contains("evaluator_id") && createTableSQL.contains("evaluatee_id") && createTableSQL.contains("template_id")) {
                    System.out.println("表中包含必要的字段。");
                }
            }
            
            // 查询约束详情
            System.out.println("\n约束详情:");
            sql = "SELECT * FROM information_schema.TABLE_CONSTRAINTS WHERE TABLE_NAME = 'evaluation_relationship'";
            rs = stmt.executeQuery(sql);
            
            boolean hasConstraint = false;
            while (rs.next()) {
                hasConstraint = true;
                System.out.println("约束名称: " + rs.getString("CONSTRAINT_NAME"));
                System.out.println("约束类型: " + rs.getString("CONSTRAINT_TYPE"));
                System.out.println("---------------------------");
            }
            
            if (!hasConstraint) {
                System.out.println("表没有任何约束。");
            }
            
            // 查询索引详情，包括唯一索引
            System.out.println("\n索引详情:");
            sql = "SHOW INDEX FROM evaluation_relationship";
            rs = stmt.executeQuery(sql);
            
            boolean hasUniqueIndex = false;
            while (rs.next()) {
                String nonUnique = rs.getString("Non_unique");
                String columnName = rs.getString("Column_name");
                String indexName = rs.getString("Key_name");
                
                if ("0".equals(nonUnique)) {
                    hasUniqueIndex = true;
                    System.out.println("唯一索引: " + indexName + " (" + columnName + ")");
                } else {
                    System.out.println("普通索引: " + indexName + " (" + columnName + ")");
                }
            }
            
            if (!hasUniqueIndex) {
                System.out.println("表没有唯一索引。");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 关闭连接
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) {
                    conn.close();
                    System.out.println("\n数据库连接已关闭。");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}