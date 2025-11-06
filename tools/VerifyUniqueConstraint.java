import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VerifyUniqueConstraint {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement pstmt = null;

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
            
            // 开始事务
            conn.setAutoCommit(false);
            
            // 尝试插入一条重复的关系记录（使用已存在的组合：evaluator_id=100, evaluatee_id=200, template_id=1）
            String sql = "INSERT INTO evaluation_relationship (relationship_id, template_id, evaluator_id, evaluator_name, evaluatee_id, evaluatee_name, evaluation_type, status, score, tenant_id, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            pstmt = conn.prepareStatement(sql);
            // 使用新的ID但相同的关系组合
            pstmt.setInt(1, 8888);         // 新的relationship_id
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
            
            System.out.println("尝试插入重复的评估关系记录...");
            int rows = pstmt.executeUpdate();
            System.out.println("插入成功，影响行数: " + rows);
            
            conn.commit();
            
        } catch (SQLException e) {
            System.out.println("数据库操作异常: " + e.getMessage());
            if (e.getMessage().contains("Duplicate entry") && e.getMessage().contains("uk_evaluator_evaluatee_template")) {
                System.out.println("\n✅ 唯一约束生效：重复插入相同关系报错");
                System.out.println("测试通过：成功阻止了重复的评估关系插入");
            }
            // 回滚事务
            if (conn != null) {
                try { conn.rollback(); }
                catch (SQLException ex) { ex.printStackTrace(); }
            }
        } catch (Exception e) {
            System.out.println("程序异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭连接
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) {
                    conn.close();
                    System.out.println("\n数据库连接已关闭。");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}