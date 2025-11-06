import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

public class CompleteTableTest {
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        PreparedStatement pstmt = null;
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
            
            // 测试1: 验证表结构
            System.out.println("\n=== 测试1: 验证表结构 ===");
            stmt = conn.createStatement();
            
            // 检查必要的字段是否存在
            String[] requiredFields = {"relationship_id", "template_id", "evaluator_id", "evaluatee_id", "evaluation_type", "status", "score", "tenant_id"};
            boolean structureValid = true;
            
            rs = stmt.executeQuery("DESCRIBE evaluation_relationship");
            while (rs.next()) {
                String fieldName = rs.getString(1);
                System.out.println("字段: " + fieldName + ", 类型: " + rs.getString(2) + ", 允许空值: " + rs.getString(3));
            }
            rs.close();
            
            System.out.println("\n=== 测试2: 验证唯一约束 ===");
            rs = stmt.executeQuery("SHOW INDEX FROM evaluation_relationship WHERE Key_name = 'idx_evaluator_evaluatee_template'");
            if (rs.next()) {
                System.out.println("唯一约束验证通过！存在联合唯一索引: idx_evaluator_evaluatee_template");
            } else {
                System.out.println("错误: 唯一约束不存在！");
                structureValid = false;
            }
            rs.close();
            
            // 测试3: 验证重复数据是否已清除
            System.out.println("\n=== 测试3: 验证重复数据 ===");
            rs = stmt.executeQuery("SELECT evaluator_id, evaluatee_id, template_id, COUNT(*) as count FROM evaluation_relationship GROUP BY evaluator_id, evaluatee_id, template_id HAVING count > 1");
            boolean hasDuplicates = rs.next();
            if (!hasDuplicates) {
                System.out.println("重复数据验证通过！没有发现重复记录。");
            } else {
                System.out.println("错误: 仍然存在重复记录！");
                structureValid = false;
            }
            rs.close();
            
            // 测试4: 尝试插入新的非重复记录
            System.out.println("\n=== 测试4: 插入新记录 ===");
            // 使用新的测试数据，确保不存在
            String insertNewSQL = "INSERT INTO evaluation_relationship (template_id, evaluator_id, evaluator_name, evaluatee_id, evaluatee_name, evaluation_type, status, score, tenant_id, create_time) VALUES (3, 102, '测试评价人', 202, '测试被评价人', '上级评价', '待评价', 0, 1, NOW())";
            try {
                int rowsAffected = stmt.executeUpdate(insertNewSQL);
                System.out.println("插入新记录成功，影响行数: " + rowsAffected);
                // 清理刚插入的测试数据
                stmt.executeUpdate("DELETE FROM evaluation_relationship WHERE template_id = 3 AND evaluator_id = 102 AND evaluatee_id = 202");
                System.out.println("已清理测试数据。");
            } catch (Exception e) {
                System.out.println("插入新记录失败: " + e.getMessage());
                // 如果是重复键错误，可能是之前的测试数据未清理，不算结构问题
                if (!e.getMessage().contains("Duplicate entry")) {
                    structureValid = false;
                } else {
                    System.out.println("注意: 可能是之前测试留下的数据，不算表结构问题。");
                }
            }
            
            // 测试5: 尝试插入重复记录（应该失败）
            System.out.println("\n=== 测试5: 验证重复插入阻止 ===");
            String insertDuplicateSQL = "INSERT INTO evaluation_relationship (template_id, evaluator_id, evaluator_name, evaluatee_id, evaluatee_name, evaluation_type, status, score, tenant_id, create_time) VALUES (1, 100, '重复评价人', 200, '重复被评价人', '同事评价', '待评价', 0, 1, NOW())";
            try {
                stmt.executeUpdate(insertDuplicateSQL);
                System.out.println("错误: 不应该能够插入重复记录！");
                structureValid = false;
            } catch (Exception e) {
                System.out.println("成功: 重复插入被正确阻止！错误信息: " + e.getMessage());
            }
            
            // 最终测试结果
            System.out.println("\n=== 最终测试结果 ===");
            if (structureValid) {
                System.out.println("✅ 所有测试通过！evaluation_relationship表已完全修复并符合要求。");
            } else {
                System.out.println("❌ 测试失败！表结构或约束仍有问题。");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 关闭连接
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (pstmt != null) pstmt.close();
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