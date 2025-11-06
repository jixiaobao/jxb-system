import java.sql.*;

/**
 * 测试evaluation_relationship表的唯一约束
 * 验证重复插入相同关系是否会报错
 */
public class TestUniqueConstraint {
    // 数据库连接信息
    private static final String URL = "jdbc:mysql://localhost:3306/rycrm-tenant-1?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "dianjisoft";
    
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("正在连接数据库...");
            
            // 获取连接
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("数据库连接成功。");
            
            // 设置手动提交事务
            conn.setAutoCommit(false);
            
            // 插入一条具有不同ID但相同关系组合的记录来测试唯一约束
            String sql = "INSERT INTO evaluation_relationship (relationship_id, template_id, evaluator_id, evaluator_name, evaluatee_id, evaluatee_name, evaluation_type, status, score, tenant_id, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            pstmt = conn.prepareStatement(sql);
            // 使用新的ID但相同的关系组合（evaluator_id, evaluatee_id, template_id）
            pstmt.setInt(1, 9999);         // 新的relationship_id
            pstmt.setInt(2, 1);            // 相同的template_id
            pstmt.setInt(3, 100);          // 相同的evaluator_id
            pstmt.setString(4, "测试用户1");  // evaluator_name
            pstmt.setInt(5, 200);          // 相同的evaluatee_id
            pstmt.setString(6, "测试用户2");  // evaluatee_name
            pstmt.setString(7, "上级");      // evaluation_type
            pstmt.setString(8, "正常");      // status
            pstmt.setDouble(9, 0.0);       // score
            pstmt.setInt(10, 1);           // tenant_id
            pstmt.setString(11, "2025-11-05 20:03:53");  // create_time
            
            System.out.println("尝试插入重复记录...");
            int rows = pstmt.executeUpdate();
            System.out.println("插入成功，影响行数: " + rows);
            
            // 提交事务
            conn.commit();
            
        } catch (SQLIntegrityConstraintViolationException e) {
            // 捕获唯一约束违反异常
            System.out.println("✅ 唯一约束生效：" + e.getMessage());
            System.out.println("测试通过：重复插入相同关系时正确报错！");
            try {
                // 回滚事务
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } catch (ClassNotFoundException e) {
            System.out.println("数据库驱动加载失败：" + e.getMessage());
        } catch (SQLException e) {
            System.out.println("数据库操作失败：" + e.getMessage());
            e.printStackTrace();
            try {
                // 回滚事务
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            // 关闭资源
            try {
                if (pstmt != null) {
                    pstmt.close();
                }
                if (conn != null) {
                    conn.close();
                }
                System.out.println("数据库连接已关闭。");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}