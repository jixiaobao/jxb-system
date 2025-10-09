import java.sql.*;

/**
 * 将evaluation_template表中的驼峰命名字段转换为下划线命名
 * 例如：templateId -> template_id, templateName -> template_name, tenantId -> tenant_id, createTime -> create_time
 */
public class ConvertToSnakeCase {
    private static final String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "dianjisoft";
    private static final String TABLE_NAME = "evaluation_template";
    
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("连接数据库成功!");
            
            // 禁用自动提交，以便在出错时可以回滚
            conn.setAutoCommit(false);
            
            try {
                // 获取所有字段信息
                System.out.println("获取当前表结构...");
                DatabaseMetaData metaData = conn.getMetaData();
                ResultSet columns = metaData.getColumns(null, null, TABLE_NAME, "%");
                
                // 存储需要转换的字段信息
                StringBuilder alterTableSql = new StringBuilder();
                alterTableSql.append("ALTER TABLE ").append(TABLE_NAME).append(" ");
                boolean first = true;
                
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME");
                    String dataType = columns.getString("TYPE_NAME");
                    int columnSize = columns.getInt("COLUMN_SIZE");
                    String defaultValue = columns.getString("COLUMN_DEF");
                    boolean isNullable = "YES".equals(columns.getString("IS_NULLABLE"));
                    String extra = columns.getString("EXTRA");
                    
                    // 检查是否是驼峰命名（包含大写字母）
                    if (columnName.matches(".*[A-Z].*")) {
                        String snakeCaseName = camelToSnake(columnName);
                        System.out.println("将转换: " + columnName + " -> " + snakeCaseName);
                        
                        if (!first) {
                            alterTableSql.append(", ");
                        } else {
                            first = false;
                        }
                        
                        // 构建字段修改语句
                        alterTableSql.append("CHANGE COLUMN `").append(columnName).append("` `").append(snakeCaseName).append("` ");
                        alterTableSql.append(dataType);
                        
                        // 添加长度信息（如果适用）
                        if (dataType.equals("VARCHAR") || dataType.equals("CHAR")) {
                            alterTableSql.append("(").append(columnSize).append(")");
                        }
                        
                        // 添加NOT NULL约束
                        if (!isNullable) {
                            alterTableSql.append(" NOT NULL");
                        } else {
                            alterTableSql.append(" NULL");
                        }
                        
                        // 添加默认值
                        if (defaultValue != null) {
                            alterTableSql.append(" DEFAULT '").append(defaultValue).append("'");
                        }
                        
                        // 添加额外信息（如AUTO_INCREMENT）
                        if (extra != null && !extra.isEmpty()) {
                            alterTableSql.append(" ").append(extra);
                        }
                    }
                }
                
                // 执行修改
                if (!first) { // 如果有字段需要修改
                    String sql = alterTableSql.toString();
                    System.out.println("\n执行SQL语句: " + sql);
                    
                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate(sql);
                        System.out.println("字段名转换成功!");
                    }
                    
                    // 提交事务
                    conn.commit();
                    System.out.println("事务提交成功!");
                } else {
                    System.out.println("没有发现需要转换的驼峰命名字段。");
                    conn.rollback(); // 回滚空事务
                }
                
                // 验证修改后的表结构
                System.out.println("\n验证修改后的表结构:");
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("DESCRIBE " + TABLE_NAME)) {
                    while (rs.next()) {
                        System.out.println("字段名: " + rs.getString(1) + ", 类型: " + rs.getString(2));
                    }
                }
                
            } catch (SQLException e) {
                System.err.println("执行过程中出错，回滚事务...");
                conn.rollback();
                throw e;
            } finally {
                // 恢复自动提交设置
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("数据库操作失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 将驼峰命名转换为下划线命名
     * 例如：templateId -> template_id, createTime -> create_time
     */
    private static String camelToSnake(String camelCase) {
        return camelCase.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
}