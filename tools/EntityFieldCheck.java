import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.*;

public class EntityFieldCheck {
    // 项目配置 - 支持多模块结构
    private static final String PROJECT_DIR = "d:\\jxb-system";
    private static final String[] BACKEND_DIRS = {
        PROJECT_DIR + "\\360-system\\backend\\ruoyi-360",
        PROJECT_DIR + "\\jxb-backend",
        PROJECT_DIR + "\\other-modules\\backend"
    };
    private static List<String> ENTITY_DIRS = new ArrayList<>();
    
    // 常用注解配置
    private static final String[] SUPPORTED_ANNOTATIONS = {
        "@TableField", "@TableId", "@TableLogic", "@Transient", "@DateTimeFormat", "@JsonFormat"
    };
    
    // 命名规范配置
    private static final Pattern CAMEL_CASE_PATTERN = Pattern.compile("^[a-z][a-zA-Z0-9]*$");
    private static final Pattern SNAKE_CASE_PATTERN = Pattern.compile("^[a-z][a-z0-9_]*[a-z0-9]$");
    
    // 运行模式配置
    private static boolean VERBOSE = false; // 详细输出模式
    
    public static void main(String[] args) {
        System.out.println("🔍 实体类字段映射检查工具 (增强版)");
        
        // 处理命令行参数
        processCommandLineArgs(args);
        
        // 初始化模块路径
        initializeModulePaths();
        
        System.out.println("======================================");
        System.out.println("配置信息:");
        System.out.println("- 扫描目录: " + ENTITY_DIRS.size() + " 个实体类目录");
        System.out.println("- 检查范围: 实体类字段、注解、命名规范一致性");
        System.out.println("- 支持注解: " + String.join(", ", SUPPORTED_ANNOTATIONS));
        System.out.println("- 运行模式: " + (VERBOSE ? "详细模式" : "标准模式"));
        System.out.println("======================================\n");
        
        try {
            // 统计信息
            int totalEntities = 0;
            int validFields = 0;
            int invalidFields = 0;
            int issues = 0;
            Map<String, Integer> issueTypeStats = new HashMap<>(); // 问题类型统计
            
            // 查找所有实体类文件
            List<File> entityFiles = findEntityFilesFromDirectories(ENTITY_DIRS);
            
            if (entityFiles.isEmpty()) {
                System.out.println("❌ 未找到实体类文件");
                return;
            }
            
            System.out.println("扫描到 " + entityFiles.size() + " 个实体类文件，开始检查...\n");
            
            // 实体类检查结果
            List<EntityCheckResult> checkResults = new ArrayList<>();
            
            for (File file : entityFiles) {
                totalEntities++;
                System.out.println("检查实体类: " + file.getName());
                
                EntityCheckResult result = checkEntityFile(file, issueTypeStats);
                checkResults.add(result);
                
                validFields += result.getValidFields();
                invalidFields += result.getInvalidFields();
                issues += result.getIssueCount();
                
                if (result.hasIssues() && VERBOSE) {
                    System.out.println("  发现问题: " + result.getIssueCount() + " 个");
                    for (String issue : result.getIssues()) {
                        System.out.println("    - " + issue);
                    }
                }
            }
            
            System.out.println("\n======================================");
            System.out.println("检查完成！");
            System.out.println("======================================");
            
            // 生成增强版报告
            generateEnhancedReport(totalEntities, validFields, invalidFields, issues, issueTypeStats, checkResults);
            
        } catch (Exception e) {
            System.err.println("检查过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理命令行参数
     */
    private static void processCommandLineArgs(String[] args) {
        for (String arg : args) {
            if (arg.equals("--verbose") || arg.equals("-v")) {
                VERBOSE = true;
            } else if (arg.equals("--help") || arg.equals("-h")) {
                printHelp();
                System.exit(0);
            }
        }
    }
    
    /**
     * 打印帮助信息
     */
    private static void printHelp() {
        System.out.println("实体类字段映射检查工具使用说明：");
        System.out.println("  --verbose, -v    详细输出模式");
        System.out.println("  --help, -h       显示此帮助信息");
    }
    
    /**
     * 初始化模块路径
     */
    private static void initializeModulePaths() {
        for (String backendDir : BACKEND_DIRS) {
            // 标准结构的实体类目录
            String entityDir = backendDir + "\\src\\main\\java\\com\\ruoyi\\system360\\domain";
            File entityDirFile = new File(entityDir);
            if (entityDirFile.exists() && entityDirFile.isDirectory()) {
                ENTITY_DIRS.add(entityDir);
            }
            
            // 尝试查找其他可能的实体类目录
            findPossibleEntityDirs(backendDir + "\\src\\main\\java");
        }
        
        // 去重
        ENTITY_DIRS = new ArrayList<>(new HashSet<>(ENTITY_DIRS));
    }
    
    /**
     * 查找可能的实体类目录
     */
    private static void findPossibleEntityDirs(String baseDir) {
        File dir = new File(baseDir);
        if (!dir.exists() || !dir.isDirectory()) return;
        
        File[] subDirs = dir.listFiles(File::isDirectory);
        if (subDirs == null) return;
        
        for (File subDir : subDirs) {
            // 检查是否包含实体类文件（包含@Table注解或@Entity注解）
            try {
                List<File> javaFiles = findJavaFiles(subDir.getPath());
                for (File javaFile : javaFiles) {
                    String content = new String(Files.readAllBytes(javaFile.toPath()));
                    if (content.contains("@Table") || content.contains("@Entity")) {
                        ENTITY_DIRS.add(subDir.getPath());
                        break;
                    }
                }
            } catch (Exception e) {
                // 忽略错误
            }
            
            // 递归搜索
            findPossibleEntityDirs(subDir.getPath());
        }
    }
    
    /**
     * 检查实体类文件
     */
    private static EntityCheckResult checkEntityFile(File entityFile, Map<String, Integer> issueTypeStats) throws IOException {
        String content = new String(Files.readAllBytes(entityFile.toPath()));
        EntityCheckResult result = new EntityCheckResult(entityFile.getName());
        
        // 提取类名
        Pattern classNamePattern = Pattern.compile("public\\s+class\\s+(\\w+)");
        Matcher classNameMatcher = classNamePattern.matcher(content);
        String className = "未知类";
        if (classNameMatcher.find()) {
            className = classNameMatcher.group(1);
        }
        result.setClassName(className);
        
        // 提取字段信息
        Pattern fieldPattern = Pattern.compile("(?:private|protected|public)\\s+(\\w+(?:<[^>]*>)?(?:\\[\\])?)\\s+(\\w+)\\s*;\\s*");
        Matcher fieldMatcher = fieldPattern.matcher(content);
        
        int validFieldsCount = 0;
        int invalidFieldsCount = 0;
        
        while (fieldMatcher.find()) {
            String fieldType = fieldMatcher.group(1);
            String fieldName = fieldMatcher.group(2);
            
            // 获取字段上方的注解
            int fieldStart = fieldMatcher.start();
            String fieldAnnotations = extractAnnotations(content, fieldStart);
            
            // 检查字段命名
            boolean isValidNaming = isValidCamelCase(fieldName);
            if (!isValidNaming) {
                String issue = "字段名不符合驼峰命名规范: " + fieldName;
                result.addIssue(issue);
                incrementIssueType(issueTypeStats, "命名规范问题");
                invalidFieldsCount++;
            }
            
            // 检查注解一致性
            boolean hasAnnotations = !fieldAnnotations.isEmpty();
            boolean hasTableField = fieldAnnotations.contains("@TableField");
            boolean hasTableId = fieldAnnotations.contains("@TableId");
            
            if (hasTableField) {
                checkTableFieldAnnotation(fieldAnnotations, fieldName, result, issueTypeStats);
            }
            
            if (hasTableId) {
                checkTableIdAnnotation(fieldAnnotations, result, issueTypeStats);
            }
            
            // 检查字段类型
            boolean isValidType = isValidFieldType(fieldType);
            if (!isValidType) {
                String issue = "不建议使用的字段类型: " + fieldType;
                result.addIssue(issue);
                incrementIssueType(issueTypeStats, "类型规范问题");
                invalidFieldsCount++;
            }
            
            // 记录字段信息
            result.addField(new FieldInfo(fieldName, fieldType, fieldAnnotations, isValidNaming && isValidType && !result.hasIssues()));
            
            if (isValidNaming && isValidType && !result.hasIssues()) {
                validFieldsCount++;
            } else {
                invalidFieldsCount++;
            }
        }
        
        result.setValidFields(validFieldsCount);
        result.setInvalidFields(invalidFieldsCount);
        
        return result;
    }
    
    /**
     * 提取字段上方的注解
     */
    private static String extractAnnotations(String content, int fieldStart) {
        StringBuilder annotations = new StringBuilder();
        int currentPos = fieldStart;
        
        // 向上查找注解
        while (currentPos > 0) {
            currentPos = content.lastIndexOf("\n", currentPos - 1);
            if (currentPos == -1) break;
            
            String line = content.substring(currentPos + 1, fieldStart).trim();
            if (line.startsWith("@")) {
                annotations.insert(0, line + " ");
                fieldStart = currentPos;
            } else if (!line.isEmpty()) {
                // 遇到非空且非注解的行，停止查找
                break;
            }
        }
        
        return annotations.toString().trim();
    }
    
    /**
     * 检查TableField注解
     */
    private static void checkTableFieldAnnotation(String fieldAnnotations, String fieldName,
                                                EntityCheckResult result, Map<String, Integer> issueTypeStats) {
        Pattern valuePattern = Pattern.compile("@TableField\\(\\s*value\\s*=\\s*\\\"([\\w_]+)\\\"\\s*\\)");
        Matcher valueMatcher = valuePattern.matcher(fieldAnnotations);
        
        if (valueMatcher.find()) {
            String value = valueMatcher.group(1);
            
            if (isSnakeCase(value)) {
                String issue = "字段 '@TableField' 值使用下划线命名: " + value + " (应为驼峰命名)";
                result.addIssue(issue);
                incrementIssueType(issueTypeStats, "@TableField命名不一致");
            } else if (!value.equals(fieldName)) {
                String issue = "@TableField值与字段名不一致: " + value + " != " + fieldName;
                result.addIssue(issue);
                incrementIssueType(issueTypeStats, "注解值不一致");
            }
        } else if (!fieldAnnotations.contains("exist = false")) {
            // 没有value且不是exist=false，可能多余
            String issue = "@TableField可能多余，请检查是否需要";
            result.addIssue(issue);
            incrementIssueType(issueTypeStats, "多余注解建议");
        }
    }
    
    /**
     * 检查TableId注解
     */
    private static void checkTableIdAnnotation(String fieldAnnotations,
                                             EntityCheckResult result, Map<String, Integer> issueTypeStats) {
        Pattern valuePattern = Pattern.compile("@TableId\\s*\\(\\s*value\\s*=\\s*\\\"([\\w_]+)\\\"\\s*\\)", Pattern.DOTALL);
        Matcher valueMatcher = valuePattern.matcher(fieldAnnotations);
        
        if (valueMatcher.find()) {
            String value = valueMatcher.group(1);
            
            if (isSnakeCase(value)) {
                String issue = "@TableId值使用下划线命名: " + value + " (应为驼峰命名)";
                result.addIssue(issue);
                incrementIssueType(issueTypeStats, "@TableId命名不一致");
            }
        }
    }
    
    /**
     * 检查是否为有效的驼峰命名
     */
    private static boolean isValidCamelCase(String str) {
        return CAMEL_CASE_PATTERN.matcher(str).matches() && Character.isLowerCase(str.charAt(0));
    }
    
    /**
     * 检查是否为下划线命名
     */
    private static boolean isSnakeCase(String str) {
        return SNAKE_CASE_PATTERN.matcher(str).matches() && str.contains("_");
    }
    
    /**
     * 检查是否为有效的字段类型
     */
    private static boolean isValidFieldType(String fieldType) {
        // 推荐使用的类型
        Set<String> recommendedTypes = new HashSet<>(Arrays.asList(
            "String", "Long", "Integer", "Boolean", "Double", "BigDecimal",
            "Date", "LocalDate", "LocalDateTime", "LocalTime", "Timestamp",
            "List", "Map", "Set", "byte[]"
        ));
        
        // 移除泛型部分
        String baseType = fieldType;
        if (fieldType.contains("<")) {
            baseType = fieldType.substring(0, fieldType.indexOf("<"));
        }
        
        // 移除数组部分
        baseType = baseType.replace("[]", "");
        
        return recommendedTypes.contains(baseType) || baseType.startsWith("com.ruoyi");
    }
    
    /**
     * 查找Java文件
     */
    private static List<File> findJavaFiles(String directory) throws IOException {
        List<File> javaFiles = new ArrayList<>();
        Path startPath = Paths.get(directory);
        
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) {
                    javaFiles.add(file.toFile());
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return javaFiles;
    }
    
    /**
     * 从多个目录查找实体类文件
     */
    private static List<File> findEntityFilesFromDirectories(List<String> directories) throws IOException {
        List<File> allEntityFiles = new ArrayList<>();
        
        for (String directory : directories) {
            List<File> javaFiles = findJavaFiles(directory);
            // 过滤出实体类文件（包含@Table或@Entity注解）
            for (File javaFile : javaFiles) {
                String content = new String(Files.readAllBytes(javaFile.toPath()));
                if (content.contains("@Table") || content.contains("@Entity")) {
                    allEntityFiles.add(javaFile);
                }
            }
        }
        
        return allEntityFiles;
    }
    
    /**
     * 递增问题类型计数
     */
    private static void incrementIssueType(Map<String, Integer> issueTypeStats, String type) {
        issueTypeStats.put(type, issueTypeStats.getOrDefault(type, 0) + 1);
    }
    
    /**
     * 生成增强版报告
     */
    private static void generateEnhancedReport(int totalEntities, int validFields, int invalidFields,
                                             int totalIssues, Map<String, Integer> issueTypeStats,
                                             List<EntityCheckResult> checkResults) {
        System.out.println("📊 检查统计:");
        System.out.println("- 实体类总数: " + totalEntities);
        System.out.println("- 有效字段数: " + validFields);
        System.out.println("- 无效字段数: " + invalidFields);
        System.out.println("- 发现问题数: " + totalIssues);
        System.out.println("- 字段有效率: " + String.format("%.2f%%", (double)validFields / (validFields + invalidFields) * 100));
        System.out.println();
        
        if (!issueTypeStats.isEmpty()) {
            System.out.println("🔍 问题类型统计:");
            issueTypeStats.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " 个"));
            System.out.println();
        }
        
        // 按问题数量排序结果
        checkResults.sort((r1, r2) -> Integer.compare(r2.getIssueCount(), r1.getIssueCount()));
        
        // 显示问题最多的前几个实体类
        System.out.println("⚠️  问题实体类统计:");
        for (int i = 0; i < Math.min(5, checkResults.size()); i++) {
            EntityCheckResult result = checkResults.get(i);
            if (result.hasIssues()) {
                System.out.println("- " + result.getClassName() + ": " + result.getIssueCount() + " 个问题");
            }
        }
        
        System.out.println();
        System.out.println("💡 建议:");
        if (totalIssues > 0) {
            System.out.println("1. 使用FieldNamingFixer工具修复命名不一致问题");
            System.out.println("2. 检查多余的@TableField注解是否需要");
            System.out.println("3. 确保所有字段使用驼峰命名规范");
        } else {
            System.out.println("1. 实体类字段映射良好，请保持当前规范");
            System.out.println("2. 建议定期运行此工具进行检查");
        }
    }
    
    /**
     * 实体类检查结果
     */
    private static class EntityCheckResult {
        private String fileName;
        private String className;
        private List<String> issues = new ArrayList<>();
        private List<FieldInfo> fields = new ArrayList<>();
        private int validFields;
        private int invalidFields;
        
        public EntityCheckResult(String fileName) {
            this.fileName = fileName;
        }
        
        public String getFileName() {
            return fileName;
        }
        
        public String getClassName() {
            return className;
        }
        
        public void setClassName(String className) {
            this.className = className;
        }
        
        public void addIssue(String issue) {
            issues.add(issue);
        }
        
        public List<String> getIssues() {
            return issues;
        }
        
        public boolean hasIssues() {
            return !issues.isEmpty();
        }
        
        public int getIssueCount() {
            return issues.size();
        }
        
        public void addField(FieldInfo field) {
            fields.add(field);
        }
        
        public List<FieldInfo> getFields() {
            return fields;
        }
        
        public int getValidFields() {
            return validFields;
        }
        
        public void setValidFields(int validFields) {
            this.validFields = validFields;
        }
        
        public int getInvalidFields() {
            return invalidFields;
        }
        
        public void setInvalidFields(int invalidFields) {
            this.invalidFields = invalidFields;
        }
    }
    
    /**
     * 字段信息
     */
    private static class FieldInfo {
        private String name;
        private String type;
        private String annotations;
        private boolean isValid;
        
        public FieldInfo(String name, String type, String annotations, boolean isValid) {
            this.name = name;
            this.type = type;
            this.annotations = annotations;
            this.isValid = isValid;
        }
        
        public String getName() {
            return name;
        }
        
        public String getType() {
            return type;
        }
        
        public String getAnnotations() {
            return annotations;
        }
        
        public boolean isValid() {
            return isValid;
        }
    }
}