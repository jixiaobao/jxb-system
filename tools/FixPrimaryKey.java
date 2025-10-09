import java.sql.*;

public class FixPrimaryKey {
    private static final String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";
    
    public static void main(String[] args) {
        String tableName = "evaluation_template";
        String oldColumnName = "templateid";
        String newColumnName = "template_id";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // 禁用自动提交，以便在出错时可以回滚
            conn.setAutoCommit(false);
            
            try (Statement stmt = conn.createStatement()) {
                // 先检查字段是否存在
                ResultSet rs = stmt.executeQuery("DESCRIBE `" + tableName + "`");
                boolean fieldExists = false;
                String fieldType = ""; // 存储字段类型
                
                while (rs.next()) {
                    if (oldColumnName.equalsIgnoreCase(rs.getString(1))) {
                        fieldExists = true;
                        fieldType = rs.getString(2);
                        break;
                    }
                }
                
                if (fieldExists) {
                    // 构建ALTER TABLE语句，修改主键字段名
                    String alterSQL = "ALTER TABLE `" + tableName + "` " +
                                     "CHANGE COLUMN `" + oldColumnName + "` `" + newColumnName + "` " +
                                     fieldType + " NOT NULL AUTO_INCREMENT";
                    
                    System.out.println("执行: " + alterSQL);
                    stmt.executeUpdate(alterSQL);
                    
                    // 更新主键约束（如果需要）
                    String updateKeySQL = "ALTER TABLE `" + tableName + "` " +
                                          "DROP PRIMARY KEY, " +
                                          "ADD PRIMARY KEY (`" + newColumnName + "`)";
                    
                    System.out.println("执行: " + updateKeySQL);
                    stmt.executeUpdate(updateKeySQL);
                    
                    conn.commit();
                    System.out.println("✅ 主键字段修改成功！");
                    
                    // 验证修改结果
                    System.out.println("\n修改后的表结构:");
                    try (ResultSet rs2 = stmt.executeQuery("DESCRIBE `" + tableName + "`")) {
                        while (rs2.next()) {
                            System.out.println("字段名: " + rs2.getString(1) + ", 类型: " + rs2.getString(2) + ", 键: " + rs2.getString(4));
                        }
                    }
                } else {
                    System.out.println("❌ 字段 `" + oldColumnName + "` 不存在！");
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