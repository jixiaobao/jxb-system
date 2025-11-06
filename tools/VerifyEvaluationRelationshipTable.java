import java.sql.*;

/**
 * 验证评价关系表结构和数据的工具类
 */
public class VerifyEvaluationRelationshipTable {
    // 数据库连接信息
    private static final String URL = "jdbc:mysql://localhost:3306/rycrm-tenant-1?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";

    public static void main(String[] args) {
        Connection conn = null;
        try {
            // 加载数据库驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 建立数据库连接
            System.out.println("正在连接数据库...");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("数据库连接成功。");
            
            // 检查表结构
            checkTableStructure(conn);
            
            // 检查数据
            checkTableData(conn);
            
        } catch (ClassNotFoundException e) {
            System.out.println("数据库驱动加载失败: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("数据库操作失败: " + e.getMessage());
        } finally {
            // 关闭数据库连接
            if (conn != null) {
                try {
                    conn.close();
                    System.out.println("数据库连接已关闭。");
                } catch (SQLException e) {
                    System.out.println("关闭数据库连接失败: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * 检查表结构
     */
    private static void checkTableStructure(Connection conn) throws SQLException {
        System.out.println("\n===== 表结构信息 =====");
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("DESC evaluation_relationship");
        
        System.out.printf("%-20s %-15s %-10s %-10s %-10s\n", 
                        "字段名", "类型", "是否为空", "键", "默认值");
        System.out.println("-------------------------------------------------------------");
        
        while (rs.next()) {
            String field = rs.getString(1);
            String type = rs.getString(2);
            String nullable = rs.getString(3);
            String key = rs.getString(4) != null ? rs.getString(4) : "";
            String defaultValue = rs.getString(5) != null ? rs.getString(5) : "";
            
            System.out.printf("%-20s %-15s %-10s %-10s %-10s\n", 
                            field, type, nullable, key, defaultValue);
        }
        
        rs.close();
        stmt.close();
    }
    
    /**
     * 检查数据
     */
    private static void checkTableData(Connection conn) throws SQLException {
        System.out.println("\n===== 表数据信息 =====");
        Statement stmt = conn.createStatement();
        
        // 查询总记录数
        ResultSet rsCount = stmt.executeQuery("SELECT COUNT(*) FROM evaluation_relationship");
        rsCount.next();
        int totalCount = rsCount.getInt(1);
        rsCount.close();
        
        System.out.println("总记录数: " + totalCount);
        System.out.println("\n最新插入的测试数据:");
        
        // 查询测试数据（我们插入的记录）
        ResultSet rs = stmt.executeQuery(
            "SELECT relationship_id, template_id, evaluator_id, evaluatee_id, " +
            "evaluation_type, tenant_id, status, create_time " +
            "FROM evaluation_relationship " +
            "WHERE relationship_id >= 1000 " +
            "ORDER BY relationship_id");
        
        System.out.printf("%-15s %-10s %-10s %-10s %-10s %-10s %-10s %-20s\n",
                        "relationship_id", "template_id", "evaluator_id", "evaluatee_id",
                        "eval_type", "tenant_id", "status", "create_time");
        System.out.println("------------------------------------------------------------------------------------------");
        
        while (rs.next()) {
            System.out.printf("%-15s %-10s %-10s %-10s %-10s %-10s %-10s %-20s\n",
                            rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8));
        }
        
        rs.close();
        stmt.close();
        
        System.out.println("\n===== 验证完成 =====");
    }
}