import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.sql.*;
import java.nio.charset.StandardCharsets;

public class CreateEvaluationRelationshipTable {
    public static void main(String[] args) {
        // 数据库连接信息，与项目配置保持一致
        String url = "jdbc:mysql://localhost:3306/rycrm-tenant-1?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "dianjisoft";
        
        // SQL脚本路径
        String scriptPath = "d:\\RuoyiCRM-master\\sql\\evaluation_relationship.sql";

        Connection conn = null;
        Statement stmt = null;
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 建立数据库连接
            System.out.println("正在连接数据库...");
            conn = DriverManager.getConnection(url, username, password);
            conn.setAutoCommit(false); // 开启事务
            stmt = conn.createStatement();
            System.out.println("数据库连接成功。");

            StringBuilder sqlBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(scriptPath), StandardCharsets.UTF_8))) {
                String line;
                int executedCount = 0;
                boolean inMultiLineComment = false;
                
                System.out.println("开始执行SQL脚本：" + scriptPath);
                
                while ((line = reader.readLine()) != null) {
                    // 去除行首尾空白字符
                    String trimmedLine = line.trim();
                    
                    // 处理多行注释
                    if (inMultiLineComment) {
                        // 检查是否是注释结束行
                        if (trimmedLine.contains("*/")) {
                            inMultiLineComment = false;
                        }
                        continue; // 跳过注释内容
                    }
                    
                    // 检查是否开始多行注释
                    if (trimmedLine.startsWith("/*")) {
                        inMultiLineComment = true;
                        // 检查是否在同一行结束
                        if (trimmedLine.contains("*/")) {
                            inMultiLineComment = false;
                        }
                        continue;
                    }
                    
                    // 跳过单行注释和空行
                    if (trimmedLine.startsWith("--") || trimmedLine.isEmpty()) {
                        continue;
                    }
                    
                    // 处理行尾注释
                    int commentIndex = trimmedLine.indexOf("--");
                    if (commentIndex != -1) {
                        trimmedLine = trimmedLine.substring(0, commentIndex).trim();
                        if (trimmedLine.isEmpty()) {
                            continue;
                        }
                    }
                    
                    sqlBuilder.append(trimmedLine);
                    sqlBuilder.append(" "); // 添加空格避免SQL语句拼接错误
                    
                    // 遇到分号执行SQL
                    if (trimmedLine.endsWith(";")) {
                        String sql = sqlBuilder.toString().trim();
                        // 跳过纯注释和空SQL
                        if (sql.isEmpty() || sql.startsWith("--") || sql.startsWith("/*")) {
                            sqlBuilder.setLength(0);
                            continue;
                        }
                        
                        System.out.println("执行SQL: " + sql);
                        
                        try {
                            // 执行SQL
                            boolean isResultSet = stmt.execute(sql);
                            
                            // 处理查询结果
                            if (isResultSet) {
                                ResultSet rs = stmt.getResultSet();
                                printResultSet(rs);
                                rs.close();
                            } else {
                                int affectedRows = stmt.getUpdateCount();
                                System.out.println("SQL执行成功，影响行数: " + affectedRows);
                            }
                            
                            executedCount++;
                            System.out.println("已执行 " + executedCount + " 条语句");
                        } catch (SQLException e) {
                            // 忽略表已存在的错误，继续执行其他SQL
                            if (e.getErrorCode() == 1050) { // Table already exists
                                System.out.println("表已存在，跳过: " + e.getMessage());
                            } else {
                                throw e; // 其他错误抛出
                            }
                        }
                        
                        sqlBuilder.setLength(0); // 清空SQL构建器
                    }
                }
                
                // 检查是否还有未执行的SQL
                if (sqlBuilder.length() > 0) {
                    String remainingSql = sqlBuilder.toString().trim();
                    if (!remainingSql.isEmpty() && !remainingSql.startsWith("--") && !remainingSql.startsWith("/*")) {
                        System.out.println("执行剩余SQL: " + remainingSql);
                        boolean isResultSet = stmt.execute(remainingSql);
                        if (isResultSet) {
                            ResultSet rs = stmt.getResultSet();
                            printResultSet(rs);
                            rs.close();
                        } else {
                            int affectedRows = stmt.getUpdateCount();
                            System.out.println("SQL执行成功，影响行数: " + affectedRows);
                        }
                        executedCount++;
                        System.out.println("已执行 " + executedCount + " 条语句");
                    }
                }
            }

            conn.commit();
            System.out.println("✅ 执行建表SQL成功");

        } catch (Exception e) {
            System.err.println("执行SQL脚本时出错: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("事务已回滚。");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            // 关闭资源
            if (stmt != null) {
                try { stmt.close(); } catch (SQLException e) {}
            }
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
    }
    
    // 打印查询结果集
    private static void printResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        
        // 打印列名
        for (int i = 1; i <= columnCount; i++) {
            System.out.print(metaData.getColumnName(i) + "\t");
        }
        System.out.println();
        
        // 打印分隔线
        for (int i = 1; i <= columnCount; i++) {
            System.out.print("--------\t");
        }
        System.out.println();
        
        // 打印数据行
        while (rs.next()) {
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(rs.getString(i) + "\t");
            }
            System.out.println();
        }
    }
}