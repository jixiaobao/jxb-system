import java.sql.*;

/**
 * 修改表字段名工具
 * 将evaluation_template表的id字段改为template_id
 */
public class AlterTableColumn {
    // 数据库连接信息
    private static final String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";
    
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("🛠️  修改表字段名工具");
        System.out.println("目标: 将evaluation_template表的id字段改为template_id");
        System.out.println("=========================================");
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("✅ 成功连接到数据库");
            
            // 执行修改表结构的SQL语句
            String sql = "ALTER TABLE evaluation_template CHANGE COLUMN id template_id BIGINT NOT NULL AUTO_INCREMENT FIRST";
            try (Statement stmt = conn.createStatement()) {
                System.out.println("📝 执行SQL语句: " + sql);
                stmt.executeUpdate(sql);
                System.out.println("✅ 成功将id字段修改为template_id");
            }
            
            // 验证修改结果
            String checkSql = "DESCRIBE evaluation_template";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(checkSql)) {
                
                System.out.println("\n📊 修改后的表结构:");
                System.out.println("-----------------------------------------");
                System.out.println("字段名 | 类型 | 是否可空 | 键");
                System.out.println("-----------------------------------------");
                
                while (rs.next()) {
                    String fieldName = rs.getString(1);
                    String fieldType = rs.getString(2);
                    String isNullable = rs.getString(3);
                    String key = rs.getString(4);
                    
                    System.out.printf("%-8s| %-15s| %-10s| %s\n", 
                            fieldName, 
                            fieldType, 
                            ("NO".equals(isNullable) ? "NOT NULL" : "NULL"),
                            ("PRI".equals(key) ? "PRIMARY KEY" : key));
                }
                System.out.println("-----------------------------------------");
            }
            
            System.out.println("\n🎉 表结构修改完成！");
            System.out.println("📌 现在SQL查询中可以使用template_id字段了");
            
        } catch (SQLException e) {
            System.err.println("❌ 数据库操作失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=========================================");
    }
}