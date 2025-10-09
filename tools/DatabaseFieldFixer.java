import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseFieldFixer {
    private static final String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";
    
    public static void main(String[] args) {
        try {
            fixTableFields("evaluation_template");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void fixTableFields(String tableName) throws SQLException {
        List<String> alterStatements = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            // 使用DESCRIBE命令获取更准确的字段信息
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("DESCRIBE `" + tableName + "`")) {
                
                while (rs.next()) {
                    String columnName = rs.getString(1); // 字段名
                    String type = rs.getString(2);       // 类型（包含长度）
                    String nullInfo = rs.getString(3);    // 是否允许NULL
                    String key = rs.getString(4);         // 键信息
                    String defaultValue = rs.getString(5); // 默认值
                    String extra = rs.getString(6);       // 额外信息（如auto_increment）
                    
                    String newColumnName = camelToSnake(columnName);
                    
                    if (!columnName.equals(newColumnName)) {
                        // 构建ALTER TABLE语句
                        StringBuilder alterSQL = new StringBuilder();
                        alterSQL.append("ALTER TABLE `").append(tableName).append("` ");
                        alterSQL.append("CHANGE COLUMN `").append(columnName).append("` `").append(newColumnName).append("` ");
                        alterSQL.append(type);
                        
                        // 添加NOT NULL约束
                        if ("NO".equalsIgnoreCase(nullInfo)) {
                            alterSQL.append(" NOT NULL");
                        }
                        
                        // 添加默认值
                        if (defaultValue != null && !defaultValue.equals("null")) {
                            alterSQL.append(" DEFAULT ");
                            if (defaultValue.equals("CURRENT_TIMESTAMP")) {
                                alterSQL.append(defaultValue);
                            } else {
                                alterSQL.append("'").append(defaultValue).append("'");
                            }
                        }
                        
                        // 添加额外信息（只保留有效的SQL关键字）
                        if (extra != null && !extra.isEmpty()) {
                            // 过滤掉非SQL语法元素，只保留auto_increment等关键字
                            if (extra.contains("auto_increment") || extra.contains("AUTO_INCREMENT")) {
                                alterSQL.append(" AUTO_INCREMENT");
                            }
                            // 其他有效的extra关键字可以在这里添加
                        }
                        
                        alterStatements.add(alterSQL.toString());
                    }
                }
            }
        }
        
        // 执行修改
        if (!alterStatements.isEmpty()) {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                
                // 禁用自动提交，以便在出错时可以回滚
                conn.setAutoCommit(false);
                
                try {
                    for (String sql : alterStatements) {
                        System.out.println("执行: " + sql);
                        stmt.executeUpdate(sql);
                    }
                    conn.commit();
                    System.out.println("✅ 表字段命名修复完成！");
                } catch (SQLException e) {
                    conn.rollback();
                    System.err.println("❌ 执行失败，已回滚操作: " + e.getMessage());
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
                
                // 验证修改结果
                System.out.println("\n修改后的表结构:");
                try (Statement stmt2 = conn.createStatement();
                     ResultSet rs = stmt2.executeQuery("DESCRIBE `" + tableName + "`")) {
                    while (rs.next()) {
                        System.out.println("字段名: " + rs.getString(1) + ", 类型: " + rs.getString(2));
                    }
                }
                
            }
        } else {
            System.out.println("✅ 表字段命名规范，无需修复");
        }
    }
    
    private static String camelToSnake(String camelCase) {
        // 将驼峰命名转换为下划线命名
        return camelCase.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
}