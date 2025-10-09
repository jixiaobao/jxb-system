import java.sql.*;

public class UpdateTableData {
    private static final String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";
    
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // 禁用自动提交，以便在出错时可以回滚
            conn.setAutoCommit(false);
            
            try (Statement stmt = conn.createStatement()) {
                // 1. 删除现有数据
                int deletedRows = stmt.executeUpdate("DELETE FROM evaluation_template");
                System.out.println("已删除 " + deletedRows + " 条记录");
                
                // 2. 重置自增ID（如果需要）
                stmt.executeUpdate("ALTER TABLE evaluation_template AUTO_INCREMENT = 1");
                
                // 3. 插入5条新的中文数据
                String[] templates = {
                    "年终绩效评估表",
                    "部门季度考核模板",
                    "员工培训评估表",
                    "项目完成度检查表",
                    "客户满意度调查表"
                };
                
                String insertSQL = "INSERT INTO evaluation_template (template_name, status, tenant_id, create_time) VALUES (?, ?, ?, NOW())";
                
                try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                    for (int i = 0; i < templates.length; i++) {
                        pstmt.setString(1, templates[i]);
                        pstmt.setString(2, String.valueOf(i % 2)); // 状态交替设置为0和1
                        pstmt.setInt(3, 1); // tenant_id固定为1
                        pstmt.executeUpdate();
                    }
                }
                
                conn.commit();
                System.out.println("✅ 数据更新成功！已插入5条中文数据记录");
                
                // 4. 验证数据
                System.out.println("\n当前表数据：");
                ResultSet rs = stmt.executeQuery("SELECT template_id, template_name, status, tenant_id, create_time FROM evaluation_template");
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("template_id") + 
                                     ", 模板名称: " + rs.getString("template_name") + 
                                     ", 状态: " + rs.getString("status") + 
                                     ", 租户ID: " + rs.getInt("tenant_id") + 
                                     ", 创建时间: " + rs.getTimestamp("create_time"));
                }
                
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("❌ 执行失败，已回滚操作: " + e.getMessage());
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}