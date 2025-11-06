import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class CheckTableConstraints {
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 数据库连接信息
            String url = "jdbc:mysql://127.0.0.1:3306/rycrm-tenant-1?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            String username = "root";
            String password = "dianjisoft";
            
            // 连接数据库
            System.out.println("正在连接数据库...");
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("数据库连接成功。");
            
            // 创建Statement
            stmt = conn.createStatement();
            
            // 查询表结构
            System.out.println("\n表结构信息:");
            rs = stmt.executeQuery("DESCRIBE evaluation_relationship");
            while (rs.next()) {
                System.out.println(rs.getString(1) + " - " + rs.getString(2) + " - " + rs.getString(3));
            }
            rs.close();
            
            // 查询表的索引和约束
            System.out.println("\n索引和约束信息:");
            rs = stmt.executeQuery("SHOW INDEX FROM evaluation_relationship");
            while (rs.next()) {
                String nonUnique = rs.getString("Non_unique");
                String keyName = rs.getString("Key_name");
                String columnName = rs.getString("Column_name");
                String type = "0".equals(nonUnique) ? "唯一索引" : "普通索引";
                System.out.println(keyName + " - " + type + " - " + columnName);
            }
            rs.close();
            
            // 查询表的创建SQL
            System.out.println("\n表创建SQL:");
            rs = stmt.executeQuery("SHOW CREATE TABLE evaluation_relationship");
            if (rs.next()) {
                System.out.println(rs.getString(2));
            }
            
            // 检查是否存在重复数据
            System.out.println("\n检查是否存在重复的关系组合:");
            rs = stmt.executeQuery("SELECT evaluator_id, evaluatee_id, template_id, COUNT(*) as count FROM evaluation_relationship GROUP BY evaluator_id, evaluatee_id, template_id HAVING count > 1");
            boolean hasDuplicates = false;
            while (rs.next()) {
                hasDuplicates = true;
                System.out.println("发现重复: evaluator_id=" + rs.getInt(1) + ", evaluatee_id=" + rs.getInt(2) + ", template_id=" + rs.getInt(3) + ", 出现次数=" + rs.getInt(4));
            }
            if (!hasDuplicates) {
                System.out.println("没有发现重复的关系组合。");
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