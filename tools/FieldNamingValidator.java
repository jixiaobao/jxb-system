import java.sql.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.*;

public class FieldNamingValidator {
    // 项目配置 - 支持多模块结构
    private static final String PROJECT_DIR = "d:\\jxb-system";
    private static final String[] BACKEND_DIRS = {
        PROJECT_DIR + "\\360-system\\backend\\ruoyi-360",
        PROJECT_DIR + "\\jxb-backend",
        PROJECT_DIR + "\\other-modules\\backend"
    };
    private static List<String> ENTITY_DIRS = new ArrayList<>();
    private static List<String> MAPPER_DIRS = new ArrayList<>();
    
    // 数据库配置 - 支持命令行参数覆盖
    private static String DB_URL = "jdbc:mysql://localhost:3306/360?useSSL=false&characterEncoding=utf-8&allowPublicKeyRetrieval=true";
    private static String DB_USER = "root";
    private static String DB_PASSWORD = "dianjisoft";
    
    // 命名规范配置 - 统一使用驼峰命名
    private static final boolean USE_CAMEL_CASE = true; // 使用驼峰命名
    private static final boolean USE_SNAKE_CASE = false; // 不使用下划线命名
    
    public static void main(String[] args) {
        System.out.println("🔍 字段命名强制检查工具 (增强版)\n");
        
        // 加载MySQL驱动
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL驱动加载失败，请确保mysql-connector-java.jar在classpath中");
            System.err.println("   请使用以下命令运行: java -cp .;../mysql-connector-java-8.0.30.jar FieldNamingValidator");
            e.printStackTrace();
            return;
        }
        
        // 命令行参数处理
        processCommandLineArgs(args);
        
        // 初始化模块路径
        initializeModulePaths();
        
        System.out.println("=========================================");
        System.out.println("配置信息:");
        System.out.println("- 命名规范: " + (USE_CAMEL_CASE ? "驼峰命名 (camelCase)" : "下划线命名 (snake_case)"));
        System.out.println("- 扫描范围: " + ENTITY_DIRS.size() + " 个实体类目录, " + MAPPER_DIRS.size() + " 个Mapper目录");
        System.out.println("- 数据库: " + DB_URL);
        System.out.println("=========================================\n");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("✅ 数据库连接成功");
            
            // 获取所有实体类文件
            List<File> entityFiles = findJavaFilesFromDirectories(ENTITY_DIRS);
            System.out.println("📄 发现 " + entityFiles.size() + " 个实体类文件\n");
            
            // 获取所有Mapper XML文件
            List<File> mapperFiles = findXmlFilesFromDirectories(MAPPER_DIRS);
            System.out.println("📝 发现 " + mapperFiles.size() + " 个Mapper XML文件\n");
            
            // 统计信息
            int totalFiles = entityFiles.size() + mapperFiles.size();
            int problematicFiles = 0;
            int fixedIssues = 0;
            
            // 详细问题统计
            Map<String, Integer> issueTypes = new HashMap<>();
            Map<String, List<String>> fileIssues = new HashMap<>();
            
            // 检查每个实体类和对应的Mapper
            for (File entityFile : entityFiles) {
                String entityName = getFileNameWithoutExtension(entityFile);
                String tableName = entityName2TableName(entityName);
                
                System.out.println("🔍 开始检查: " + entityName);
                System.out.println("   表名: " + tableName);
                System.out.println("   文件: " + entityFile.getPath());
                
                // 获取表字段信息
                Map<String, String> tableColumns = getTableColumns(conn, tableName);
                if (tableColumns.isEmpty()) {
                    System.err.println("⚠️  警告: 未找到表 " + tableName + " 或表中无字段");
                    
                    // 记录问题
                    String issue = "表未找到或无字段: " + tableName;
                    fileIssues.computeIfAbsent(entityFile.getPath(), k -> new ArrayList<>()).add(issue);
                    issueTypes.put("表缺失", issueTypes.getOrDefault("表缺失", 0) + 1);
                    
                    problematicFiles++;
                    fixedIssues++;
                    System.out.println();
                    continue;
                }
                
                // 检查实体类字段映射
                Map<String, String> entityFields = parseEntityFields(entityFile);
                
                // 找到对应的Mapper文件
                File mapperFile = findMapperFile(mapperFiles, entityName);
                
                // 执行一致性检查
                Map<String, Integer> fileIssueCounts = new HashMap<>();
                int issuesFound = checkFieldConsistency(entityFile, mapperFile, tableColumns, entityFields, fileIssueCounts, fileIssues);
                
                // 更新统计信息
                if (issuesFound > 0) {
                    problematicFiles++;
                    fixedIssues += issuesFound;
                    
                    // 更新问题类型统计
                    for (Map.Entry<String, Integer> entry : fileIssueCounts.entrySet()) {
                        issueTypes.put(entry.getKey(), issueTypes.getOrDefault(entry.getKey(), 0) + entry.getValue());
                    }
                }
                
                System.out.println();
            }
            
            // 生成增强版最终报告
            generateEnhancedReport(totalFiles, problematicFiles, fixedIssues, issueTypes, fileIssues);
            
        } catch (Exception e) {
            System.err.println("❌ 检查失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // 获取表的所有列信息
    private static Map<String, String> getTableColumns(Connection conn, String tableName) throws SQLException {
        Map<String, String> columns = new HashMap<>();
        String sql = "SELECT COLUMN_NAME, DATA_TYPE, COLUMN_KEY " +
                    "FROM INFORMATION_SCHEMA.COLUMNS " +
                    "WHERE TABLE_NAME = ? AND TABLE_SCHEMA = DATABASE()";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tableName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String columnName = rs.getString("COLUMN_NAME");
                    String dataType = rs.getString("DATA_TYPE");
                    String columnKey = rs.getString("COLUMN_KEY");
                    columns.put(columnName, dataType + (columnKey.equals("PRI") ? " (主键)" : ""));
                }
            }
        }
        return columns;
    }
    
    // 解析实体类字段信息
    private static Map<String, String> parseEntityFields(File entityFile) {
        Map<String, String> fields = new HashMap<>();
        Pattern fieldPattern = Pattern.compile("private\\s+(\\w+)\\s+(\\w+);");
        Pattern tableFieldPattern = Pattern.compile("@TableField\\([\"']?([\\w_]+)[\"']?\\)");
        Pattern tableIdPattern = Pattern.compile("@TableId\\([^)]*value\\s*=\\s*[\"']?([\\w_]+)[\"']?[^)]*\\)");
        
        try (BufferedReader reader = new BufferedReader(new FileReader(entityFile))) {
            String line;
            String currentField = null;
            String currentAnnotation = null;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                // 查找注解
                Matcher tableIdMatcher = tableIdPattern.matcher(line);
                Matcher tableFieldMatcher = tableFieldPattern.matcher(line);
                
                if (tableIdMatcher.find()) {
                    currentAnnotation = tableIdMatcher.group(1);
                } else if (tableFieldMatcher.find()) {
                    currentAnnotation = tableFieldMatcher.group(1);
                }
                
                // 查找字段定义
                Matcher fieldMatcher = fieldPattern.matcher(line);
                if (fieldMatcher.find()) {
                    String fieldName = fieldMatcher.group(2);
                    fields.put(fieldName, currentAnnotation != null ? currentAnnotation : fieldName);
                    currentField = fieldName;
                    currentAnnotation = null;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ 解析实体类失败: " + e.getMessage());
        }
        
        return fields;
    }
    
    // 检查字段一致性 - 增强版
    private static int checkFieldConsistency(File entityFile, File mapperFile, 
                                           Map<String, String> tableColumns, 
                                           Map<String, String> entityFields,
                                           Map<String, Integer> fileIssueCounts,
                                           Map<String, List<String>> fileIssues) {
        int issuesFound = 0;
        
        // 检查实体类与表的映射
        System.out.println("   📋 字段映射检查:");
        for (Map.Entry<String, String> entry : entityFields.entrySet()) {
            String fieldName = entry.getKey();
            String annotationValue = entry.getValue();
            
            // 验证命名一致性
            if (USE_CAMEL_CASE) {
                // 检查实体类注解是否使用驼峰命名
                if (!isCamelCase(annotationValue)) {
                    String issue = "实体类字段 "+fieldName+" 的注解值使用了非驼峰命名: " + annotationValue;
                    System.err.println("   ❌ " + issue);
                    issuesFound++;
                    fileIssueCounts.put("实体类命名不一致", fileIssueCounts.getOrDefault("实体类命名不一致", 0) + 1);
                    fileIssues.computeIfAbsent(entityFile.getPath(), k -> new ArrayList<>()).add(issue);
                }
                
                // 检查字段名本身是否符合驼峰命名
                if (!isCamelCase(fieldName)) {
                    String issue = "实体类字段名 "+fieldName+" 不符合驼峰命名规范";
                    System.err.println("   ❌ " + issue);
                    issuesFound++;
                    fileIssueCounts.put("字段名命名不一致", fileIssueCounts.getOrDefault("字段名命名不一致", 0) + 1);
                    fileIssues.computeIfAbsent(entityFile.getPath(), k -> new ArrayList<>()).add(issue);
                }
            }
            
            // 检查表字段是否存在
            if (!tableColumns.containsKey(annotationValue) && !tableColumns.containsKey(snakeToCamel(annotationValue))) {
                String issue = "实体类字段 "+fieldName+" 引用了不存在的表字段: " + annotationValue;
                System.err.println("   ⚠️ " + issue);
                issuesFound++;
                fileIssueCounts.put("字段引用错误", fileIssueCounts.getOrDefault("字段引用错误", 0) + 1);
                fileIssues.computeIfAbsent(entityFile.getPath(), k -> new ArrayList<>()).add(issue);
            }
        }
        
        // 检查Mapper文件中的字段引用
        if (mapperFile != null && mapperFile.exists()) {
            try {
                String content = new String(Files.readAllBytes(mapperFile.toPath()));
                
                // 检查MyBatis参数引用 #{fieldName}
                Pattern paramPattern = Pattern.compile("#\\{([\\w_]+)\\}");
                Matcher paramMatcher = paramPattern.matcher(content);
                
                System.out.println("   📝 Mapper参数引用检查:");
                while (paramMatcher.find()) {
                    String paramName = paramMatcher.group(1);
                    if (USE_CAMEL_CASE && !isCamelCase(paramName)) {
                        String issue = "Mapper中发现非驼峰命名参数: " + paramName;
                        System.err.println("   ❌ " + issue);
                        issuesFound++;
                        fileIssueCounts.put("Mapper参数命名不一致", fileIssueCounts.getOrDefault("Mapper参数命名不一致", 0) + 1);
                        fileIssues.computeIfAbsent(mapperFile.getPath(), k -> new ArrayList<>()).add(issue);
                    }
                }
                
                // 检查XML中的列名引用
                Pattern columnPattern = Pattern.compile("(?:column|property)=['\"]([\\w_]+)['\"]");
                Matcher columnMatcher = columnPattern.matcher(content);
                
                System.out.println("   📊 Mapper列名引用检查:");
                while (columnMatcher.find()) {
                    String columnName = columnMatcher.group(1);
                    if (USE_CAMEL_CASE && !isCamelCase(columnName)) {
                        String issue = "Mapper中发现非驼峰命名列名: " + columnName;
                        System.err.println("   ❌ " + issue);
                        issuesFound++;
                        fileIssueCounts.put("Mapper列名命名不一致", fileIssueCounts.getOrDefault("Mapper列名命名不一致", 0) + 1);
                        fileIssues.computeIfAbsent(mapperFile.getPath(), k -> new ArrayList<>()).add(issue);
                    }
                }
                
            } catch (Exception e) {
                String errorMsg = "解析Mapper文件失败: " + e.getMessage();
                System.err.println("❌ " + errorMsg);
                fileIssueCounts.put("文件解析错误", fileIssueCounts.getOrDefault("文件解析错误", 0) + 1);
                fileIssues.computeIfAbsent(mapperFile.getPath(), k -> new ArrayList<>()).add(errorMsg);
            }
        } else {
            System.out.println("   ⚠️  未找到对应的Mapper文件");
            String issue = "未找到对应的Mapper文件";
            fileIssues.computeIfAbsent(entityFile.getPath(), k -> new ArrayList<>()).add(issue);
        }
        
        if (issuesFound == 0) {
            System.out.println("   ✅ 未发现命名一致性问题");
        }
        
        return issuesFound;
    }
    
    // 辅助方法: 查找Java文件
    private static List<File> findJavaFiles(String directory) throws IOException {
        List<File> javaFiles = new ArrayList<>();
        Path dirPath = Paths.get(directory);
        
        if (Files.exists(dirPath) && Files.isDirectory(dirPath)) {
            Files.walkFileTree(dirPath, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (file.toString().endsWith(".java")) {
                        javaFiles.add(file.toFile());
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        
        return javaFiles;
    }
    
    // 辅助方法: 查找XML文件
    private static List<File> findXmlFiles(String directory) throws IOException {
        List<File> xmlFiles = new ArrayList<>();
        Path dirPath = Paths.get(directory);
        
        if (Files.exists(dirPath) && Files.isDirectory(dirPath)) {
            Files.walkFileTree(dirPath, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (file.toString().endsWith(".xml")) {
                        xmlFiles.add(file.toFile());
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        
        return xmlFiles;
    }
    
    // 辅助方法: 根据实体类名查找对应的Mapper文件
    private static File findMapperFile(List<File> mapperFiles, String entityName) {
        String mapperFileName = entityName + "Mapper.xml";
        for (File mapperFile : mapperFiles) {
            if (mapperFile.getName().equals(mapperFileName)) {
                return mapperFile;
            }
        }
        return null;
    }
    
    // 辅助方法: 获取文件名（不含扩展名）
    private static String getFileNameWithoutExtension(File file) {
        String name = file.getName();
        int lastDotIndex = name.lastIndexOf(".");
        return lastDotIndex > 0 ? name.substring(0, lastDotIndex) : name;
    }
    
    // 辅助方法: 实体类名转表名（驼峰转下划线）
    private static String entityName2TableName(String entityName) {
        StringBuilder tableName = new StringBuilder();
        for (int i = 0; i < entityName.length(); i++) {
            char c = entityName.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                tableName.append('_');
            }
            tableName.append(Character.toLowerCase(c));
        }
        return tableName.toString();
    }
    
    // 辅助方法: 检查是否为驼峰命名
    private static boolean isCamelCase(String str) {
        // 驼峰命名规则: 第一个字符小写，后续单词首字母大写，不含下划线
        if (str == null || str.isEmpty()) return false;
        if (!Character.isLowerCase(str.charAt(0))) return false;
        if (str.contains("_")) return false;
        return true;
    }
    
    // 辅助方法: 检查是否为下划线命名
    private static boolean isSnakeCase(String str) {
        // 下划线命名规则: 全小写，单词之间用下划线分隔
        if (str == null || str.isEmpty()) return false;
        if (!str.equals(str.toLowerCase())) return false;
        return true;
    }
    
    // 辅助方法: 处理命令行参数
    private static void processCommandLineArgs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--db-url":
                    if (i + 1 < args.length) DB_URL = args[++i];
                    break;
                case "--db-user":
                    if (i + 1 < args.length) DB_USER = args[++i];
                    break;
                case "--db-password":
                    if (i + 1 < args.length) DB_PASSWORD = args[++i];
                    break;
                case "--help":
                    printHelp();
                    System.exit(0);
                    break;
            }
        }
    }
    
    // 打印帮助信息
    private static void printHelp() {
        System.out.println("字段命名检查工具使用说明:");
        System.out.println("  java FieldNamingValidator [选项]");
        System.out.println("选项:");
        System.out.println("  --db-url <url>      数据库连接URL");
        System.out.println("  --db-user <user>    数据库用户名");
        System.out.println("  --db-password <pwd> 数据库密码");
        System.out.println("  --help              显示帮助信息");
    }
    
    // 初始化模块路径
    private static void initializeModulePaths() {
        for (String backendDir : BACKEND_DIRS) {
            // 标准结构的实体类目录
            String entityDir = backendDir + "\\src\\main\\java\\com\\ruoyi\\system360\\domain";
            File entityDirFile = new File(entityDir);
            if (entityDirFile.exists() && entityDirFile.isDirectory()) {
                ENTITY_DIRS.add(entityDir);
            }
            
            // 标准结构的Mapper目录
            String mapperDir = backendDir + "\\src\\main\\resources\\mapper\\system360";
            File mapperDirFile = new File(mapperDir);
            if (mapperDirFile.exists() && mapperDirFile.isDirectory()) {
                MAPPER_DIRS.add(mapperDir);
            }
            
            // 尝试查找其他可能的实体类目录
            findPossibleEntityDirs(backendDir + "\\src\\main\\java");
            
            // 尝试查找其他可能的Mapper目录
            findPossibleMapperDirs(backendDir + "\\src\\main\\resources");
        }
        
        // 去重
        ENTITY_DIRS = new ArrayList<>(new HashSet<>(ENTITY_DIRS));
        MAPPER_DIRS = new ArrayList<>(new HashSet<>(MAPPER_DIRS));
    }
    
    // 查找可能的实体类目录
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
    
    // 查找可能的Mapper目录
    private static void findPossibleMapperDirs(String baseDir) {
        File dir = new File(baseDir);
        if (!dir.exists() || !dir.isDirectory()) return;
        
        File[] subDirs = dir.listFiles(File::isDirectory);
        if (subDirs == null) return;
        
        for (File subDir : subDirs) {
            // 检查是否包含Mapper XML文件
            try {
                List<File> xmlFiles = findXmlFiles(subDir.getPath());
                boolean hasMapperXml = xmlFiles.stream().anyMatch(f -> f.getName().contains("Mapper") || 
                                                                     f.getName().contains("mapper"));
                if (hasMapperXml) {
                    MAPPER_DIRS.add(subDir.getPath());
                }
            } catch (Exception e) {
                // 忽略错误
            }
            
            // 递归搜索
            findPossibleMapperDirs(subDir.getPath());
        }
    }
    // 从多个目录查找Java文件
    private static List<File> findJavaFilesFromDirectories(List<String> directories) {
        List<File> allJavaFiles = new ArrayList<>();
        for (String directory : directories) {
            try {
                allJavaFiles.addAll(findJavaFiles(directory));
            } catch (Exception e) {
                System.err.println("⚠️  搜索目录失败: " + directory + " - " + e.getMessage());
            }
        }
        return allJavaFiles;
    }
    
    // 从多个目录查找XML文件
    private static List<File> findXmlFilesFromDirectories(List<String> directories) {
        List<File> allXmlFiles = new ArrayList<>();
        for (String directory : directories) {
            try {
                allXmlFiles.addAll(findXmlFiles(directory));
            } catch (Exception e) {
                System.err.println("⚠️  搜索目录失败: " + directory + " - " + e.getMessage());
            }
        }
        return allXmlFiles;
    }
    
    // 下划线转驼峰
    private static String snakeToCamel(String str) {
        if (str == null) return null;
        StringBuilder result = new StringBuilder();
        boolean nextUpper = false;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '_') {
                nextUpper = true;
            } else {
                if (nextUpper) {
                    result.append(Character.toUpperCase(c));
                    nextUpper = false;
                } else {
                    result.append(c);
                }
            }
        }
        return result.toString();
    }
    
    // 驼峰转下划线
    private static String camelToSnake(String str) {
        if (str == null) return null;
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                result.append('_');
            }
            result.append(Character.toLowerCase(c));
        }
        return result.toString();
    }
    
    // 生成增强版报告
    private static void generateEnhancedReport(int totalFiles, int problematicFiles, int fixedIssues,
                                             Map<String, Integer> issueTypes, Map<String, List<String>> fileIssues) {
        System.out.println("=========================================");
        System.out.println("📊 检查完成报告:");
        System.out.println("- 扫描文件总数: " + totalFiles);
        System.out.println("- 存在问题文件数: " + problematicFiles);
        System.out.println("- 发现问题总数: " + fixedIssues);
        
        // 输出问题类型统计
        if (!issueTypes.isEmpty()) {
            System.out.println("\n🔍 问题类型统计:");
            issueTypes.entrySet().stream()
                     .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                     .forEach(entry -> System.out.println("  - " + entry.getKey() + ": " + entry.getValue() + " 个"));
        }
        
        // 输出每个文件的问题详情
        if (!fileIssues.isEmpty()) {
            System.out.println("\n📋 问题文件详情:");
            fileIssues.forEach((filePath, issues) -> {
                System.out.println("\n  文件: " + filePath);
                issues.forEach(issue -> System.out.println("    - " + issue));
            });
        }
        
        // 输出建议操作
        System.out.println("\n💡 建议操作:");
        if (problematicFiles > 0) {
            System.out.println("  - 运行 FieldNamingFixer 进行修复");
            System.out.println("  - 优先修复: " + issueTypes.entrySet().stream()
                              .max(Map.Entry.comparingByValue())
                              .map(Map.Entry::getKey)
                              .orElse("无") + " 类型问题");
        } else {
            System.out.println("  - 无需修复，一切正常");
        }
        
        System.out.println("=========================================");
    }
}