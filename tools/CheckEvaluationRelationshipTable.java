import java.sql.*;

public class CheckEvaluationRelationshipTable {
    public static void main(String[] args) {
        // 数据库连接信息
        String url = "jdbc:mysql://localhost:3306/rycrm-master?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "dianjisoft";
        
        Connection conn = null;
        Statement stmt = null;
        
        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 建立连接
            conn = DriverManager.getConnection(url, username, password);
            stmt = conn.createStatement();
            
            // 检查表是否存在
            System.out.println("检查evaluation_relationship表是否存在...");
            ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'evaluation_relationship'");
            if (rs.next()) {
                System.out.println("表存在，正在检查表结构...");
                
                // 查看表结构
                ResultSet metaData = stmt.executeQuery("DESCRIBE evaluation_relationship");
                System.out.println("字段名\t类型\t\t是否为空\t默认值\t备注");
                System.out.println("-----------------------------------------");
                
                while (metaData.next()) {
                    String fieldName = metaData.getString(1);
                    String fieldType = metaData.getString(2);
                    String nullable = metaData.getString(3);
                    String defaultValue = metaData.getString(4);
                    String remarks = metaData.getString(5);
                    
                    System.out.print(fieldName + "\t");
                    System.out.print(fieldType + "\t");
                    System.out.print(nullable + "\t");
                    System.out.print((defaultValue != null ? defaultValue : "") + "\t");
                    System.out.println((remarks != null ? remarks : ""));
                }
                
                metaData.close();
                
                // 查看索引
                System.out.println("\n表索引信息：");
                ResultSet indexes = stmt.executeQuery("SHOW INDEX FROM evaluation_relationship");
                while (indexes.next()) {
                    String keyName = indexes.getString("Key_name");
                    String columnName = indexes.getString("Column_name");
                    String nonUnique = indexes.getString("Non_unique");
                    
                    System.out.println("索引名: " + keyName + ", 字段: " + columnName + ", 是否唯一: " + ("0".equals(nonUnique) ? "是" : "否"));
                }
                
                indexes.close();
            } else {
                System.out.println("表不存在，需要创建。");
            }
            
            rs.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (stmt != null) try { stmt.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }
}