import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class FieldNamingFixer {
    public static void main(String[] args) {
        System.out.println("🔧 开始自动修复字段命名问题...\n");
        
        // 修复Mapper XML文件
        fixMapperXML();
        
        // 修复实体类文件
        fixEntityClass();
        
        System.out.println("\n✅ 修复完成！请重新运行 FieldNamingValidator 验证修复结果。");
    }
    
    static void fixMapperXML() {
        String mapperFile = "d:\\jxb-system\\360-system\\backend\\ruoyi-360\\src\\main\\resources\\mapper\\system360\\EvaluationTemplateMapper.xml";
        File file = new File(mapperFile);
        
        if (!file.exists()) {
            System.err.println("❌ Mapper文件不存在: " + mapperFile);
            return;
        }
        
        try {
            // 读取文件内容
            String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
            
            // 记录修改前的状态
            System.out.println("修复前检查:");
            checkForCommonIssues(content);
            
            // 执行修复
            String fixedContent = performFixes(content);
            
            // 写入修复后的内容
            try (PrintWriter out = new PrintWriter(new FileWriter(mapperFile))) {
                out.print(fixedContent);
            }
            
            System.out.println("✅ Mapper XML修复完成");
            
        } catch (Exception e) {
            System.err.println("❌ 修复失败: " + e.getMessage());
        }
    }
    
    static void checkForCommonIssues(String content) {
        // 检查常见问题模式
        String[] issuePatterns = {
            "template_id", "create_time", "update_time", "tenant_id"
        };
        
        for (String pattern : issuePatterns) {
            if (content.contains(pattern)) {
                System.err.println("❌ 发现下划线命名: " + pattern);
            }
        }
        
        // 检查正确的模式
        String[] correctPatterns = {
            "templateId", "createTime", "updateTime", "tenantId"  
        };
        
        for (String pattern : correctPatterns) {
            if (content.contains(pattern)) {
                System.out.println("✅ 正确命名: " + pattern);
            }
        }
    }
    
    static String performFixes(String content) {
        System.out.println("\n执行修复:");
        
        // 定义修复映射 - 根据数据库实际使用的下划线命名规则
        String[][] fixes = {
            // 驼峰命名 → 下划线命名（与数据库保持一致）
            {"templateId", "template_id"},
            {"createTime", "create_time"},
            {"updateTime", "update_time"},
            {"tenantId", "tenant_id"},
            {"templateName", "template_name"}
        };
        
        String fixedContent = content;
        
        for (String[] fix : fixes) {
            String oldPattern = fix[0];
            String newPattern = fix[1];
            
            if (fixedContent.contains(oldPattern)) {
                fixedContent = fixedContent.replaceAll(oldPattern, newPattern);
                System.out.println("  🔄 " + oldPattern + " → " + newPattern);
            }
        }
        
        return fixedContent;
    }
    
    static void fixEntityClass() {
        String entityFile = "d:\\jxb-system\\360-system\\backend\\ruoyi-360\\src\\main\\java\\com\\ruoyi\\system360\\domain\\EvaluationTemplate.java";
        File file = new File(entityFile);
        
        if (!file.exists()) {
            System.err.println("❌ 实体类文件不存在: " + entityFile);
            return;
        }
        
        try {
            List<String> lines = new ArrayList<>();
            boolean hasImportTableField = false;
            int fieldStartIndex = -1;
            int fieldEndIndex = -1;
            
            // 读取文件内容并分析
            try (BufferedReader reader = new BufferedReader(new FileReader(entityFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                    
                    // 检查是否已导入@TableField
                    if (line.contains("import com.baomidou.mybatisplus.annotation.TableField")) {
                        hasImportTableField = true;
                    }
                    
                    // 找到字段定义的开始位置（在类声明之后）
                    if (line.contains("public class EvaluationTemplate")) {
                        fieldStartIndex = lines.size();
                    }
                    
                    // 找到字段定义的结束位置（在第一个方法定义之前）
                    if (fieldStartIndex > 0 && line.contains("public ") && line.contains(") {")) {
                        fieldEndIndex = lines.size() - 1;
                        break;
                    }
                }
            }
            
            // 如果没有导入TableField，则添加导入
            if (!hasImportTableField) {
                int importIndex = -1;
                for (int i = 0; i < lines.size(); i++) {
                    if (lines.get(i).contains("import com.baomidou.mybatisplus.annotation.TableId")) {
                        importIndex = i + 1;
                        break;
                    }
                }
                if (importIndex > 0) {
                    lines.add(importIndex, "import com.baomidou.mybatisplus.annotation.TableField;");
                    System.out.println("\n📝 添加TableField注解导入");
                }
            }
            
            // 定义需要添加的字段映射
            String[][] fieldMappings = {
                {"template_name", "private String templateName;"},
                {"status", "private String status;"},
                {"create_time", "private Date createTime;"},
                {"tenant_id", "private Long tenantId;"}
            };
            
            // 检查并添加缺少的字段映射
            List<String> newFields = new ArrayList<>();
            for (String[] mapping : fieldMappings) {
                String dbField = mapping[0];
                String javaField = mapping[1];
                boolean fieldExists = false;
                
                // 检查是否已经存在该字段
                for (String line : lines) {
                    if (line.trim().contains(javaField.substring(0, javaField.lastIndexOf(";")))) {
                        fieldExists = true;
                        break;
                    }
                }
                
                if (!fieldExists) {
                    newFields.add("    @TableField(\"" + dbField + "\")");
                    newFields.add("    " + javaField);
                    System.out.println("  ➕ 添加字段映射: " + dbField + " -> " + javaField);
                }
            }
            
            // 添加新字段到适当位置
            if (!newFields.isEmpty()) {
                // 找到合适的插入位置（在现有字段之后，第一个方法之前）
                if (fieldEndIndex == -1) {
                    fieldEndIndex = lines.size() - 1;
                }
                
                // 在最后一个字段后插入新字段
                int insertIndex = fieldEndIndex;
                while (insertIndex < lines.size() && !lines.get(insertIndex).trim().startsWith("private ")) {
                    insertIndex++;
                }
                if (insertIndex < lines.size() && lines.get(insertIndex).trim().startsWith("private ")) {
                    // 找到最后一个private字段的位置
                    while (insertIndex < lines.size() && lines.get(insertIndex).trim().startsWith("private ")) {
                        insertIndex++;
                    }
                }
                
                // 插入新字段
                for (int i = newFields.size() - 1; i >= 0; i--) {
                    lines.add(insertIndex, newFields.get(i));
                }
                lines.add(insertIndex, ""); // 添加空行
            }
            
            // 检查是否需要导入Date类
            boolean hasImportDate = false;
            for (String line : lines) {
                if (line.contains("import java.util.Date")) {
                    hasImportDate = true;
                    break;
                }
            }
            
            if (!hasImportDate) {
                int importIndex = -1;
                for (int i = 0; i < lines.size(); i++) {
                    if (lines.get(i).startsWith("import ") && lines.get(i).contains("java.util")) {
                        importIndex = i + 1;
                    } else if (lines.get(i).startsWith("package ")) {
                        importIndex = i + 2;
                    }
                }
                if (importIndex > 0) {
                    lines.add(importIndex, "import java.util.Date;");
                    System.out.println("  ➕ 添加Date类导入");
                }
            }
            
            // 写入修复后的内容
            try (PrintWriter out = new PrintWriter(new FileWriter(entityFile))) {
                for (String line : lines) {
                    out.println(line);
                }
            }
            
            System.out.println("✅ 实体类修复完成");
            
        } catch (Exception e) {
            System.err.println("❌ 修复实体类失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}