import java.sql.*;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;

public class FieldNamingValidator {
    public static void main(String[] args) {
        System.out.println("🔍 开始字段命名强制检查...\n");
        
        // 数据库配置 - 项目实际配置
        String url = "jdbc:mysql://localhost:3306/360?useSSL=false&characterEncoding=utf-8&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "dianjisoft";
        
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("✅ 数据库连接成功");
            
            // 1. 检查数据库实际字段名
            System.out.println("\n📊 数据库实际字段名:");
            checkDatabaseFields(conn, "evaluation_template");
            
            // 2. 检查实体类字段映射
            System.out.println("\n📄 实体类字段映射:");
            checkEntityClassMapping();
            
            // 3. 检查Mapper XML字段使用
            System.out.println("\n📝 Mapper XML字段使用:");
            checkMapperXMLFields();
            
            // 4. 生成字段映射报告
            System.out.println("\n📋 字段映射一致性报告:");
            generateFieldMappingReport(conn);
            
        } catch (Exception e) {
            System.err.println("❌ 检查失败: " + e.getMessage());
        }
    }
    
    static void checkDatabaseFields(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS " +
                    "WHERE TABLE_NAME = ? AND TABLE_SCHEMA = DATABASE()";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tableName);
            ResultSet rs = stmt.executeQuery();
            
            System.out.println("表 " + tableName + " 的字段列表:");
            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                System.out.println("  🔹 " + columnName);
            }
        }
    }
    
    static void checkEntityClassMapping() {
        String entityFile = "d:\\jxb-system\\360-system\\backend\\ruoyi-360\\src\\main\\java\\com\\ruoyi\\system360\\domain\\EvaluationTemplate.java";
        try (BufferedReader reader = new BufferedReader(new FileReader(entityFile))) {
            String line;
            System.out.println("实体类字段注解检查:");
            while ((line = reader.readLine()) != null) {
                if (line.contains("@TableId") || line.contains("@TableField")) {
                    System.out.println("  " + line.trim());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ 无法读取实体类文件: " + e.getMessage());
        }
    }
    
    static void checkMapperXMLFields() {
        String mapperFile = "d:\\jxb-system\\360-system\\backend\\ruoyi-360\\src\\main\\resources\\mapper\\system360\\EvaluationTemplateMapper.xml";
        try (BufferedReader reader = new BufferedReader(new FileReader(mapperFile))) {
            String line;
            System.out.println("Mapper XML字段引用检查:");
            while ((line = reader.readLine()) != null) {
                if (line.contains("templateId") || line.contains("templateName") ||
                    line.contains("tenantId") || line.contains("createTime") || 
                    line.contains("#{templateId}") || line.contains("#{templateName}") ||
                    line.contains("#{tenantId}") || line.contains("#{createTime}")) {
                    System.out.println("  " + line.trim());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ 无法读取Mapper文件: " + e.getMessage());
        }
    }
    
    static void generateFieldMappingReport(Connection conn) throws SQLException {
        System.out.println("\n🎯 字段映射一致性检查结果:");
        System.out.println("=========================================");
        
        // 检查主键映射
        checkPrimaryKeyMapping(conn);
        
        // 检查常用字段映射
        checkCommonFieldMapping(conn);
        
        System.out.println("=========================================");
    }
    
    static void checkPrimaryKeyMapping(Connection conn) throws SQLException {
        String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS " +
                    "WHERE TABLE_NAME = 'evaluation_template' AND COLUMN_KEY = 'PRI'";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String pkColumn = rs.getString("COLUMN_NAME");
                System.out.println("主键字段: " + pkColumn);
                
                // 检查实体类主键注解
                checkEntityPrimaryKeyAnnotation(pkColumn);
            }
        }
    }
    
    static void checkEntityPrimaryKeyAnnotation(String expectedPkColumn) {
        String entityFile = "d:\\jxb-system\\360-system\\backend\\ruoyi-360\\src\\main\\java\\com\\ruoyi\\system360\\domain\\EvaluationTemplate.java";
        try (BufferedReader reader = new BufferedReader(new FileReader(entityFile))) {
            String line;
            boolean foundPkAnnotation = false;
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("@TableId")) {
                    foundPkAnnotation = true;
                    String annotationValue = extractAnnotationValue(line);
                    System.out.println("实体类主键注解: @" + annotationValue);
                    
                    if (annotationValue.contains(expectedPkColumn)) {
                        System.out.println("✅ 主键映射一致");
                    } else {
                        System.err.println("❌ 主键映射不一致！");
                        System.err.println("   数据库: " + expectedPkColumn);
                        System.err.println("   实体类: " + annotationValue);
                    }
                    break;
                }
            }
            
            if (!foundPkAnnotation) {
                System.err.println("❌ 未找到主键注解！");
            }
            
        } catch (Exception e) {
            System.err.println("❌ 检查主键注解失败: " + e.getMessage());
        }
    }
    
    static void checkCommonFieldMapping(Connection conn) throws SQLException {
        String[] commonFields = {"templateName", "status", "createTime", "tenantId"};
        
        for (String field : commonFields) {
            checkFieldConsistency(conn, field);
        }
    }
    
    static void checkFieldConsistency(Connection conn, String dbField) throws SQLException {
        // 检查数据库字段是否存在
        String checkSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                         "WHERE TABLE_NAME = 'evaluation_template' AND COLUMN_NAME = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
            stmt.setString(1, dbField);
            ResultSet rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("\n检查字段: " + dbField);
                checkEntityFieldAnnotation(dbField);
            }
        }
    }
    
    static void checkEntityFieldAnnotation(String dbField) {
        String entityFile = "d:\\jxb-system\\360-system\\backend\\ruoyi-360\\src\\main\\java\\com\\ruoyi\\system360\\domain\\EvaluationTemplate.java";
        try (BufferedReader reader = new BufferedReader(new FileReader(entityFile))) {
            String line;
            boolean foundAnnotation = false;
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("@TableField") && line.contains(dbField)) {
                    foundAnnotation = true;
                    System.out.println("  ✅ 实体类映射正确: " + line.trim());
                    break;
                }
            }
            
            if (!foundAnnotation) {
                System.err.println("  ❌ 实体类缺少字段映射: " + dbField);
            }
            
        } catch (Exception e) {
            System.err.println("❌ 检查字段注解失败: " + e.getMessage());
        }
    }
    
    static String extractAnnotationValue(String line) {
        // 简单提取注解值
        int start = line.indexOf("@TableId");
        if (start == -1) start = line.indexOf("@TableField");
        
        if (start != -1) {
            int end = line.indexOf(")", start);
            if (end != -1) {
                return line.substring(start, end + 1);
            }
        }
        return line;
    }
}