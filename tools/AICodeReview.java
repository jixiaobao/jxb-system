import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AICodeReview {
    // 项目路径配置
    private static final String PROJECT_ROOT = "d:\\jxb-system";
    private static final String ENTITY_DIR = PROJECT_ROOT + "\\src\\main\\java\\com\\example\\jxb\\domain";
    private static final String MAPPER_DIR = PROJECT_ROOT + "\\src\\main\\java\\com\\example\\jxb\\mapper";
    private static final String MAPPER_XML_DIR = PROJECT_ROOT + "\\src\\main\\resources\\mapper";
    private static final String SERVICE_DIR = PROJECT_ROOT + "\\src\\main\\java\\com\\example\\jxb\\service";
    private static final String CONTROLLER_DIR = PROJECT_ROOT + "\\src\\main\\java\\com\\example\\jxb\\controller";
    
    // 命名规范模式
    private static final Pattern CAMEL_CASE_PATTERN = Pattern.compile("[a-z][a-zA-Z0-9]*");
    private static final Pattern SNAKE_CASE_PATTERN = Pattern.compile("[a-z][a-z0-9_]*[a-z0-9]");
    
    // 统计信息
    private static int totalFilesScanned = 0;
    private static int filesWithIssues = 0;
    private static int totalIssues = 0;
    
    public static void main(String[] args) {
        System.out.println("🤖 AI代码审查 - 全面质量检查工具\n");
        
        try {
            // 执行全项目扫描
            scanProject();
            
            // 生成检查清单
            printEnhancedChecklist();
            
            // 输出总结报告
            printSummaryReport();
            
        } catch (Exception e) {
            System.err.println("❌ 审查过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void scanProject() throws IOException {
        System.out.println("🔍 开始全项目代码扫描...\n");
        
        // 扫描不同类型的文件
        scanDirectory(ENTITY_DIR, ".java", "实体类");
        scanDirectory(MAPPER_DIR, ".java", "Mapper接口");
        scanDirectory(MAPPER_XML_DIR, ".xml", "Mapper XML");
        scanDirectory(SERVICE_DIR, ".java", "Service类");
        scanDirectory(CONTROLLER_DIR, ".java", "Controller类");
        
        System.out.println("\n✅ 扫描完成！\n");
    }
    
    private static void scanDirectory(String directoryPath, String extension, String fileType) throws IOException {
        File dir = new File(directoryPath);
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("⚠️  目录不存在或无法访问: " + directoryPath);
            return;
        }
        
        List<String> files = findFiles(dir, extension);
        System.out.println("📁 扫描 " + fileType + " 文件 (" + files.size() + " 个文件)");
        
        for (String filePath : files) {
            reviewFile(filePath, fileType);
        }
    }
    
    private static List<String> findFiles(File directory, String extension) throws IOException {
        List<String> fileList = new ArrayList<>();
        Files.walk(Paths.get(directory.getAbsolutePath()))
             .filter(path -> path.toString().endsWith(extension))
             .forEach(path -> fileList.add(path.toString()));
        return fileList;
    }
    
    private static void reviewFile(String filePath, String fileType) throws IOException {
        totalFilesScanned++;
        String content = new String(Files.readAllBytes(Paths.get(filePath)));
        File file = new File(filePath);
        String fileName = file.getName();
        
        List<String> issues = new ArrayList<>();
        
        // 根据文件类型执行不同的检查
        switch (fileType) {
            case "实体类":
                checkEntityClass(content, issues);
                break;
            case "Mapper接口":
                checkMapperInterface(content, issues);
                break;
            case "Mapper XML":
                checkMapperXml(content, issues);
                break;
            case "Service类":
            case "Controller类":
                checkJavaClass(content, issues);
                break;
        }
        
        // 输出问题
        if (!issues.isEmpty()) {
            filesWithIssues++;
            totalIssues += issues.size();
            System.out.println("\n❌ 发现问题 - " + fileName + " (" + fileType + ")");
            for (String issue : issues) {
                System.out.println("   - " + issue);
            }
        }
    }
    
    private static void checkEntityClass(String content, List<String> issues) {
        // 检查类名规范
        Matcher classMatcher = Pattern.compile("public\s+class\s+(\w+)").matcher(content);
        if (classMatcher.find()) {
            String className = classMatcher.group(1);
            if (!className.matches("[A-Z][a-zA-Z0-9]*")) {
                issues.add("类名不规范: " + className + " (应使用大驼峰命名)");
            }
        }
        
        // 检查字段命名
        Matcher fieldMatcher = Pattern.compile("private\s+\w+\s+(\w+);").matcher(content);
        while (fieldMatcher.find()) {
            String fieldName = fieldMatcher.group(1);
            if (!CAMEL_CASE_PATTERN.matcher(fieldName).matches()) {
                issues.add("字段命名不规范: " + fieldName + " (应使用小驼峰命名)");
            }
        }
        
        // 检查TableField注解
        Matcher annotationMatcher = Pattern.compile("@TableField\\(\"([^\"]+)\"\\)").matcher(content);
        while (annotationMatcher.find()) {
            String columnName = annotationMatcher.group(1);
            if (SNAKE_CASE_PATTERN.matcher(columnName).matches()) {
                issues.add("@TableField注解值使用下划线命名: " + columnName + " (应使用驼峰命名)");
            }
        }
        
        // 检查getter/setter命名
        Matcher methodMatcher = Pattern.compile("public\s+\w+\s+(get|set)(\w+)").matcher(content);
        while (methodMatcher.find()) {
            String prefix = methodMatcher.group(1);
            String methodName = prefix + methodMatcher.group(2);
            if (!methodName.matches("(get|set)[A-Z][a-zA-Z0-9]*")) {
                issues.add("getter/setter命名不规范: " + methodName);
            }
        }
    }
    
    private static void checkMapperInterface(String content, List<String> issues) {
        // 检查接口命名
        Matcher interfaceMatcher = Pattern.compile("public\s+interface\s+(\w+)").matcher(content);
        if (interfaceMatcher.find()) {
            String interfaceName = interfaceMatcher.group(1);
            if (!interfaceName.endsWith("Mapper") || !interfaceName.matches("[A-Z][a-zA-Z0-9]*")) {
                issues.add("Mapper接口命名不规范: " + interfaceName + " (应以Mapper结尾且使用大驼峰命名)");
            }
        }
        
        // 检查方法参数命名
        Matcher paramMatcher = Pattern.compile("\(.*?(\w+)\s+\w+\s*\)").matcher(content);
        while (paramMatcher.find()) {
            String paramName = paramMatcher.group(1);
            if (!CAMEL_CASE_PATTERN.matcher(paramName).matches()) {
                issues.add("参数命名不规范: " + paramName + " (应使用小驼峰命名)");
            }
        }
        
        // 检查注解中的值
        checkAnnotationValues(content, issues);
    }
    
    private static void checkMapperXml(String content, List<String> issues) {
        // 检查id属性命名
        Matcher idMatcher = Pattern.compile("id=\"([^\"]+)\"").matcher(content);
        while (idMatcher.find()) {
            String idValue = idMatcher.group(1);
            if (!CAMEL_CASE_PATTERN.matcher(idValue).matches()) {
                issues.add("XML id属性不规范: " + idValue + " (应使用小驼峰命名)");
            }
        }
        
        // 检查column属性
        Matcher columnMatcher = Pattern.compile("column=\"([^\"]+)\"").matcher(content);
        while (columnMatcher.find()) {
            String columnValue = columnMatcher.group(1);
            if (SNAKE_CASE_PATTERN.matcher(columnValue).matches()) {
                issues.add("XML column属性使用下划线命名: " + columnValue + " (应使用驼峰命名)");
            }
        }
        
        // 检查property属性
        Matcher propertyMatcher = Pattern.compile("property=\"([^\"]+)\"").matcher(content);
        while (propertyMatcher.find()) {
            String propertyValue = propertyMatcher.group(1);
            if (!CAMEL_CASE_PATTERN.matcher(propertyValue).matches()) {
                issues.add("XML property属性不规范: " + propertyValue + " (应使用小驼峰命名)");
            }
        }
        
        // 检查#{}参数引用
        Matcher paramMatcher = Pattern.compile("#\\{([^}]+)\}").matcher(content);
        while (paramMatcher.find()) {
            String paramValue = paramMatcher.group(1);
            if (SNAKE_CASE_PATTERN.matcher(paramValue).matches()) {
                issues.add("MyBatis参数使用下划线命名: " + paramValue + " (应使用驼峰命名)");
            }
        }
    }
    
    private static void checkJavaClass(String content, List<String> issues) {
        // 检查类名
        Matcher classMatcher = Pattern.compile("public\s+class\s+(\w+)").matcher(content);
        if (classMatcher.find()) {
            String className = classMatcher.group(1);
            if (!className.matches("[A-Z][a-zA-Z0-9]*")) {
                issues.add("类名不规范: " + className + " (应使用大驼峰命名)");
            }
        }
        
        // 检查方法名
        Matcher methodMatcher = Pattern.compile("public\s+\w+\s+(\w+)\s*\(").matcher(content);
        while (methodMatcher.find()) {
            String methodName = methodMatcher.group(1);
            if (!CAMEL_CASE_PATTERN.matcher(methodName).matches()) {
                issues.add("方法名不规范: " + methodName + " (应使用小驼峰命名)");
            }
        }
        
        // 检查变量名
        Matcher varMatcher = Pattern.compile("(\w+)\s*=\s*").matcher(content);
        while (varMatcher.find()) {
            String varName = varMatcher.group(1);
            if (!varName.matches("(this\\.)?[a-z][a-zA-Z0-9]*") && !varName.contains(".") && 
                !varName.equals("public") && !varName.equals("private") && !varName.equals("protected") &&
                !varName.equals("static") && !varName.equals("final")) {
                issues.add("变量名不规范: " + varName + " (应使用小驼峰命名)");
            }
        }
        
        // 检查注解中的值
        checkAnnotationValues(content, issues);
    }
    
    private static void checkAnnotationValues(String content, List<String> issues) {
        // 检查所有注解中的字符串值
        Matcher annotationMatcher = Pattern.compile("@\w+\\(\"([^\"]+)\"\\)").matcher(content);
        while (annotationMatcher.find()) {
            String value = annotationMatcher.group(1);
            if (SNAKE_CASE_PATTERN.matcher(value).matches()) {
                issues.add("注解值使用下划线命名: " + value + " (应使用驼峰命名)");
            }
        }
    }
    
    private static void printEnhancedChecklist() {
        System.out.println("\n🎯 增强版AI代码生成强制检查清单:");
        System.out.println("============================================");
        System.out.println("在生成代码前，必须确认以下事项：");
        System.out.println();
        System.out.println("1. 🔍 全项目字段命名一致性检查");
        System.out.println("   - 数据库字段: 统一使用驼峰命名 (templateId)");
        System.out.println("   - 实体类字段: 统一使用小驼峰命名 (templateId)");
        System.out.println("   - 实体类注解: @TableField(\"templateId\")");
        System.out.println("   - MyBatis参数: #{templateId}");
        System.out.println("   - XML column属性: column=\"templateId\"");
        System.out.println("   - XML property属性: property=\"templateId\"");
        System.out.println();
        System.out.println("2. ❌ 严格禁止使用的模式");
        System.out.println("   - 任何地方使用下划线命名 (template_id)");
        System.out.println("   - 不一致的命名风格");
        System.out.println("   - 方法名不使用小驼峰命名");
        System.out.println("   - 类名不使用大驼峰命名");
        System.out.println();
        System.out.println("3. ✅ 必须遵循的代码规范");
        System.out.println("   - 类名: 大驼峰命名 (UserController)");
        System.out.println("   - 方法名: 小驼峰命名 (getUserInfo)");
        System.out.println("   - 变量名: 小驼峰命名 (userId)");
        System.out.println("   - 常量名: 全大写加下划线 (MAX_SIZE)");
        System.out.println("   - Mapper接口: 以Mapper结尾 (UserMapper)");
        System.out.println();
        System.out.println("4. 🔄 完整验证流程");
        System.out.println("   - 运行 FieldNamingValidator 验证命名一致性");
        System.out.println("   - 运行 EntityFieldCheck 验证实体类注解规范");
        System.out.println("   - 运行 FieldConsistencyCheck 验证数据库映射");
        System.out.println("   - 运行 AICodeReview 进行全面代码审查");
        System.out.println("   - 使用 FieldNamingFixer 修复发现的问题");
        System.out.println("   - 编译并运行测试确保无错误");
        System.out.println("============================================");
    }
    
    private static void printSummaryReport() {
        System.out.println("\n📊 代码审查总结报告:");
        System.out.println("============================================");
        System.out.println("🔍 扫描文件总数: " + totalFilesScanned);
        System.out.println("❌ 存在问题的文件数: " + filesWithIssues);
        System.out.println("⚠️  发现的问题总数: " + totalIssues);
        System.out.println("📈 问题文件比例: " + String.format("%.2f%%", (double)filesWithIssues / totalFilesScanned * 100));
        System.out.println("============================================");
        System.out.println("\n💡 建议操作:");
        System.out.println("1. 优先修复实体类和Mapper文件中的命名不一致问题");
        System.out.println("2. 确保所有注解值使用统一的驼峰命名格式");
        System.out.println("3. 修复MyBatis XML文件中的参数引用和属性命名");
        System.out.println("4. 运行FieldNamingFixer自动修复部分问题");
        System.out.println("5. 修复后再次运行本工具验证");
    }
}