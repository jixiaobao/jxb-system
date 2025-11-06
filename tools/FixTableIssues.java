import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class FixTableIssues {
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
            
            // 设置自动提交为false，以便事务管理
            conn.setAutoCommit(false);
            stmt = conn.createStatement();
            
            // 1. 先查询并删除重复数据，保留relationship_id最小的那条
            System.out.println("\n1. 删除重复数据，保留relationship_id最小的记录...");
            String deleteDuplicatesSQL = "DELETE FROM evaluation_relationship " +
                                         "WHERE relationship_id NOT IN (" +
                                         "    SELECT min_relationship_id FROM (" +
                                         "        SELECT MIN(relationship_id) as min_relationship_id " +
                                         "        FROM evaluation_relationship " +
                                         "        GROUP BY evaluator_id, evaluatee_id, template_id" +
                                         "    ) as temp_table" +
                                         ")";
            
            int deletedCount = stmt.executeUpdate(deleteDuplicatesSQL);
            System.out.println("已删除 " + deletedCount + " 条重复记录。");
            
            // 2. 修改relationship_id为自增
            System.out.println("\n2. 修改relationship_id为自增...");
            String modifyPrimaryKeySQL = "ALTER TABLE evaluation_relationship MODIFY COLUMN relationship_id INT NOT NULL AUTO_INCREMENT";
            stmt.executeUpdate(modifyPrimaryKeySQL);
            System.out.println("relationship_id已设置为自增。");
            
            // 3. 索引已存在，跳过添加步骤
            System.out.println("\n3. 检查索引是否存在...");
            ResultSet indexCheck = stmt.executeQuery("SHOW INDEX FROM evaluation_relationship WHERE Key_name = 'idx_evaluator_evaluatee_template'");
            if (indexCheck.next()) {
                System.out.println("联合唯一索引已存在，跳过添加。");
            } else {
                System.out.println("错误: 索引不存在！");
            }
            indexCheck.close();
            
            // 提交事务
            conn.commit();
            System.out.println("\n事务提交成功。");
            
            // 3. 验证修复结果
            System.out.println("\n3. 验证修复结果:");
            // 检查索引
            System.out.println("\n索引信息:");
            rs = stmt.executeQuery("SHOW INDEX FROM evaluation_relationship");
            while (rs.next()) {
                String nonUnique = rs.getString("Non_unique");
                String keyName = rs.getString("Key_name");
                String columnName = rs.getString("Column_name");
                String type = "0".equals(nonUnique) ? "唯一索引" : "普通索引";
                System.out.println(keyName + " - " + type + " - " + columnName);
            }
            rs.close();
            
            // 检查是否还有重复数据
            System.out.println("\n检查是否还有重复数据:");
            rs = stmt.executeQuery("SELECT evaluator_id, evaluatee_id, template_id, COUNT(*) as count FROM evaluation_relationship GROUP BY evaluator_id, evaluatee_id, template_id HAVING count > 1");
            boolean hasDuplicates = false;
            while (rs.next()) {
                hasDuplicates = true;
                System.out.println("发现重复: evaluator_id=" + rs.getInt(1) + ", evaluatee_id=" + rs.getInt(2) + ", template_id=" + rs.getInt(3) + ", 出现次数=" + rs.getInt(4));
            }
            if (!hasDuplicates) {
                System.out.println("没有发现重复数据，修复成功！");
            }
            
        } catch (Exception e) {
            // 回滚事务
            try {
                if (conn != null) {
                    conn.rollback();
                    System.out.println("事务回滚成功。");
                }
            } catch (Exception rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            // 关闭连接
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // 恢复默认设置
                    conn.close();
                    System.out.println("\n数据库连接已关闭。");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}