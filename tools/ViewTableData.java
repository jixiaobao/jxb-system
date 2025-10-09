import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.ResultSetMetaData;

public class ViewTableData {
    // 生成指定长度的分隔线
    private static String generateSeparator(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append('-');
        }
        return sb.toString();
    }
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("请提供表名作为参数");
            return;
        }
        
        String tableName = args[0];
        String url = "jdbc:mysql://localhost:3306/360?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
        String user = "root";
        String password = "dianjisoft";
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            // 查询表数据
            String sql = "SELECT * FROM " + tableName;
            ResultSet rs = stmt.executeQuery(sql);
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // 打印列名
            System.out.println("表: " + tableName + " 的数据内容：");
            System.out.println(generateSeparator(80));
            
            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("%-20s", metaData.getColumnName(i));
            }
            System.out.println();
            System.out.println(generateSeparator(80));
            
            // 打印数据
            int rowCount = 0;
            while (rs.next()) {
                rowCount++;
                for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%-20s", rs.getString(i));
                }
                System.out.println();
            }
            
            System.out.println(generateSeparator(80));
            System.out.println("共找到 " + rowCount + " 条记录");
            
        } catch (Exception e) {
            System.out.println("查询数据时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}