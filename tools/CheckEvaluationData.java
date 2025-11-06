import java.sql.*;

public class CheckEvaluationData {
    public static void main(String[] args) {
        // 数据库连接信息
        String url = "jdbc:mysql://localhost:3306/rycrm-master?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "dianjisoft";
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            // 加载驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 建立连接
            System.out.println("连接数据库...");
            conn = DriverManager.getConnection(url, username, password);
            
            // 创建Statement
            stmt = conn.createStatement();
            
            // 查询evaluation_template表数据
            System.out.println("查询evaluation_template表数据...");
            rs = stmt.executeQuery("SELECT id, template_name, status, tenant_id FROM evaluation_template");
            
            // 获取元数据
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // 打印列名
            System.out.println("\n表数据:");
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(metaData.getColumnName(i) + "\t");
            }
            System.out.println();
            
            // 打印数据
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
            
            if (!hasData) {
                System.out.println("表中没有数据");
            } else {
                System.out.println("\n测试记录验证成功：表中包含测试数据");
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("驱动加载失败: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("数据库操作失败: " + e.getMessage());
        } finally {
            // 关闭资源
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("关闭资源失败: " + e.getMessage());
            }
        }
    }
}