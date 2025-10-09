import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.sql.*;
import java.util.*;
import java.util.regex.*;

public class FieldConsistencyCheck {
    // 数据库配置 - 使用项目实际配置
    private static String DB_URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static String DB_USER = "root";
    private static String DB_PASSWORD = "dianjisoft";
    
    // 项目配置 - 支持多模块结构
    private static final String PROJECT_DIR = "d:\jxb-system";
    private static final String[] BACKEND_DIRS = {
        PROJECT_DIR + "\360-system\backend\ruoyi-360",
        PROJECT_DIR + "\jxb-backend",
        PROJECT_DIR + "\ruoyi-system"
    };
    private static List<String> ENTITY_DIRS = new ArrayList<>();
    private static List<String> MAPPER_DIRS = new ArrayList<>();
    
    // 配置选项
    private static boolean CHECK_ALL_TABLES = true; // 检查所有表
    private static boolean AUTO_FIND_MAPPINGS = true; // 自动查找实体类与表的映射
    private static boolean VERBOSE = false; // 详细输出模式
    
    public static void main(String[] args) {
        System.out.println("🔍 字段一致性检查工具 (增强版)");
        
        // 处理命令行参数
        processCommandLineArgs(args);
        
        // 初始化模块路径
        initializeModulePaths();
        
        System.out.println("======================================");
        System.out.println("配置信息:");
        System.out.println("- 数据库: " + DB_URL);
        System.out.println("- 检查范围: " + (CHECK_ALL_TABLES ? "所有表" : "特定表"));
        System.out.println("- 自动映射: " + (AUTO_FIND_MAPPINGS ? "已启用" : "已禁用"));
        System.out.println("- 实体类目录: " + ENTITY_DIRS.size() + " 个");
        System.out.println("- 运行模式: " + (VERBOSE ? "详细模式" : "标准模式"));
        System.out.println("======================================\n");
        
        try {
            // 统计信息
            int totalTables = 0;
            int mappedTables = 0;
            int fieldMismatches = 0;
            int namingIssues = 0;
            Map<String, Integer> issueTypeStats = new HashMap<>(); // 问题类型统计
            List<TableCheckResult> checkResults = new ArrayList<>(); // 表检查结果
            
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                System.out.println("✅ 成功连接到数据库");
                
                // 获取表列表
                List<String> tables = CHECK_ALL_TABLES ? getAllTables(conn) : Arrays.asList("evaluation_template");
                totalTables = tables.size();
                
                // 收集实体类信息
                Map<String, EntityInfo> entityMap = collectEntityInfoFromDirectories(ENTITY_DIRS);
                
                // 对每个表进行检查
                for (String tableName : tables) {
                    System.out.println("\n======================================");
                    System.out.println("📊 检查数据库表: " + tableName);
                    System.out.println("======================================");
                    
                    // 获取表结构
                    List<DatabaseField> dbFields = getTableStructure(conn, tableName);
                    
                    // 查找对应的实体类
                    EntityInfo entityInfo = findEntityForTable(entityMap, tableName);
                    
                    TableCheckResult tableResult = new TableCheckResult(tableName, entityInfo != null ? entityInfo.getClassName() : null);
                    checkResults.add(tableResult);
                    
                    if (entityInfo != null) {
                        mappedTables++;
                        System.out.println("✅ 找到对应的实体类: " + entityInfo.getClassName());
                        
                        // 执行一致性检查
                        ConsistencyResult result = checkFieldConsistency(dbFields, entityInfo, issueTypeStats);
                        fieldMismatches += result.getMismatchCount();
                        namingIssues += result.getNamingIssues().size();
                        
                        // 记录检查结果
                        tableResult.setConsistencyResult(result);
                        
                        // 打印详细结果
                        printConsistencyResult(result, tableName, entityInfo.getClassName());
                    } else {
                        System.out.println("❌ 未找到对应的实体类");
                        tableResult.setNoMapping(true);
                        
                        // 仅检查数据库表字段命名
                        for (DatabaseField field : dbFields) {
                            if (!isValidDatabaseNaming(field.getName())) {
                                System.out.println("  ⚠️  数据库字段命名问题: " + field.getName());
                                namingIssues++;
                                incrementIssueType(issueTypeStats, "数据库字段命名不规范");
                            }
                        }
                    }
                }
            }
            
            // 生成增强版报告
            System.out.println("\n======================================");
            System.out.println("检查完成！");
            System.out.println("======================================");
            
            generateEnhancedReport(totalTables, mappedTables, fieldMismatches, namingIssues, issueTypeStats, checkResults);
            
        } catch (SQLException e) {
            System.err.println("❌ 数据库操作失败: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ 检查过程中出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 处理命令行参数
     */
    private static void processCommandLineArgs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if ("--verbose".equals(args[i]) || "-v".equals(args[i])) {
                VERBOSE = true;
            } else if ("--help".equals(args[i]) || "-h".equals(args[i])) {
                printHelp();
                System.exit(0);
            } else if ("--single-table".equals(args[i]) && i + 1 < args.length) {
                CHECK_ALL_TABLES = false;
                // 可以在这里设置特定表，但当前代码未实现
            } else if ("--db-url".equals(args[i]) && i + 1 < args.length) {
                DB_URL = args[++i];
            } else if ("--db-user".equals(args[i]) && i + 1 < args.length) {
                DB_USER = args[++i];
            } else if ("--db-password".equals(args[i]) && i + 1 < args.length) {
                DB_PASSWORD = args[++i];
            }
        }
    }
    
    /**
     * 打印帮助信息
     */
    private static void printHelp() {
        System.out.println("字段一致性检查工具 (增强版)");
        System.out.println("用法: java FieldConsistencyCheck [选项]");
        System.out.println("选项:");
        System.out.println("  --verbose, -v       详细输出模式");
        System.out.println("  --help, -h          显示此帮助信息");
        System.out.println("  --single-table 表名  只检查指定的表");
        System.out.println("  --db-url URL        指定数据库连接URL");
        System.out.println("  --db-user 用户      指定数据库用户名");
        System.out.println("  --db-password 密码   指定数据库密码");
    }
    
    /**
     * 初始化模块路径
     */
    private static void initializeModulePaths() {
        for (String backendDir : BACKEND_DIRS) {
            List<String> entityDirs = findPossibleEntityDirs(backendDir);
            List<String> mapperDirs = findPossibleMapperDirs(backendDir);
            
            ENTITY_DIRS.addAll(entityDirs);
            MAPPER_DIRS.addAll(mapperDirs);
        }
        
        // 移除不存在的目录
        ENTITY_DIRS.removeIf(dir -> !new File(dir).exists());
        MAPPER_DIRS.removeIf(dir -> !new File(dir).exists());
    }
    
    /**
     * 查找可能的实体类目录
     */
    private static List<String> findPossibleEntityDirs(String backendDir) {
        List<String> dirs = new ArrayList<>();
        String[] possibleStructures = {
            "\src\main\java\com\ruoyi\system360\domain",
            "\src\main\java\com\ruoyi\domain",
            "\src\main\java\domain"
        };
        
        for (String structure : possibleStructures) {
            String dirPath = backendDir + structure;
            if (new File(dirPath).exists()) {
                dirs.add(dirPath);
            }
        }
        
        return dirs;
    }
    
    /**
     * 查找可能的Mapper目录
     */
    private static List<String> findPossibleMapperDirs(String backendDir) {
        List<String> dirs = new ArrayList<>();
        String[] possibleStructures = {
            "\src\main\resources\mapper\system360",
            "\src\main\resources\mapper",
            "\src\main\resources\mybatis\mapper"
        };
        
        for (String structure : possibleStructures) {
            String dirPath = backendDir + structure;
            if (new File(dirPath).exists()) {
                dirs.add(dirPath);
            }
        }
        
        return dirs;
    }
    
    /**
     * 增加问题类型统计
     */
    private static void incrementIssueType(Map<String, Integer> issueTypeStats, String issueType) {
        issueTypeStats.put(issueType, issueTypeStats.getOrDefault(issueType, 0) + 1);
    }
    
    /**
     * 从多个目录收集实体类信息
     */
    private static Map<String, EntityInfo> collectEntityInfoFromDirectories(List<String> directories) throws IOException {
        Map<String, EntityInfo> entityMap = new HashMap<>();
        
        for (String dir : directories) {
            List<File> entityFiles = findJavaFiles(dir);
            
            for (File entityFile : entityFiles) {
                EntityInfo entityInfo = parseEntityFile(entityFile);
                if (entityInfo != null && entityInfo.getTableName() != null) {
                    entityMap.put(entityInfo.getTableName().toLowerCase(), entityInfo);
                }
            }
        }
        
        return entityMap;
    }
    
    /**
     * 生成增强版报告
     */
    private static void generateEnhancedReport(int totalTables, int mappedTables, int fieldMismatches, 
                                             int namingIssues, Map<String, Integer> issueTypeStats, 
                                             List<TableCheckResult> checkResults) {
        System.out.println("总览:");
        System.out.println("- 数据库表总数: " + totalTables);
        System.out.println("- 找到映射实体类: " + mappedTables);
        System.out.println("- 未映射表数: " + (totalTables - mappedTables));
        System.out.println("- 字段不匹配数: " + fieldMismatches);
        System.out.println("- 命名问题数: " + namingIssues);
        
        if (!issueTypeStats.isEmpty()) {
            System.out.println("\n问题类型统计:");
            issueTypeStats.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " 个"));
        }
        
        // 找出问题最多的表
        checkResults.stream()
            .filter(result -> result.hasIssues())
            .sorted(Comparator.comparingInt(TableCheckResult::getTotalIssues).reversed())
            .limit(5)
            .forEach(result -> {
                System.out.println("\n问题表: " + result.getTableName());
                System.out.println("  实体类: " + (result.getClassName() != null ? result.getClassName() : "未映射"));
                System.out.println("  问题数: " + result.getTotalIssues());
            });
        
        if (fieldMismatches > 0 || namingIssues > 0) {
            System.out.println("\n💡 建议操作: 运行 FieldNamingValidator 和 FieldNamingFixer 修复问题");
        } else {
            System.out.println("\n✅ 所有检查通过，命名一致且映射正确");
        }
    }
    
    /**
     * 检查字段一致性（增强版）
     */
    private static ConsistencyResult checkFieldConsistency(List<DatabaseField> dbFields, EntityInfo entityInfo, 
                                                          Map<String, Integer> issueTypeStats) {
        ConsistencyResult result = new ConsistencyResult();
        
        // 记录数据库字段和实体类字段
        Set<String> dbFieldNames = new HashSet<>();
        for (DatabaseField field : dbFields) {
            dbFieldNames.add(field.getName());
        }
        
        Set<String> entityFieldNames = new HashSet<>(entityInfo.getFields());
        
        // 检查数据库字段命名
        for (DatabaseField field : dbFields) {
            if (!isValidDatabaseNaming(field.getName())) {
                result.addNamingIssue(field.getName(), "数据库字段命名不规范，应使用下划线命名法");
                incrementIssueType(issueTypeStats, "数据库字段命名不规范");
            }
        }
        
        // 检查实体类字段命名
        for (String entityField : entityFieldNames) {
            if (!isValidJavaNaming(entityField)) {
                result.addNamingIssue(entityField, "实体类字段命名不规范，应使用驼峰命名法");
                incrementIssueType(issueTypeStats, "实体类字段命名不规范");
            }
        }
        
        // 检查字段映射
        System.out.println("\n字段映射一致性检查:");
        System.out.println("-----------------------------------------------------------------");
        System.out.println("数据库字段\t\t实体类字段\t\t状态");
        System.out.println("-----------------------------------------------------------------");
        
        for (DatabaseField dbField : dbFields) {
            // 主键特殊处理
            if ("PRI".equals(dbField.getKey())) {
                boolean found = false;
                String expectedEntityField = "id";
                
                if (dbField.getName().contains("_id")) {
                    // 处理如 template_id 这样的主键
                    expectedEntityField = snakeToCamel(dbField.getName());
                }
                
                if (entityFieldNames.contains(expectedEntityField)) {
                    System.out.printf("%-20s %-20s ✅ 匹配\n", dbField.getName(), expectedEntityField);
                    found = true;
                } else if (entityFieldNames.contains("id")) {
                    System.out.printf("%-20s %-20s ✅ 匹配\n", dbField.getName(), "id");
                    found = true;
                }
                
                if (!found) {
                    System.out.printf("%-20s %-20s ❌ 未找到匹配的实体类字段\n", dbField.getName(), "");
                    result.incrementMismatchCount();
                    incrementIssueType(issueTypeStats, "主键字段未映射");
                }
            } else {
                // 常规字段映射检查：下划线转驼峰
                String expectedEntityField = snakeToCamel(dbField.getName());
                if (entityFieldNames.contains(expectedEntityField)) {
                    System.out.printf("%-20s %-20s ✅ 匹配\n", dbField.getName(), expectedEntityField);
                } else {
                    // 尝试直接匹配
                    boolean directMatch = entityFieldNames.contains(dbField.getName());
                    if (directMatch) {
                        System.out.printf("%-20s %-20s ⚠️  直接匹配，但命名不规范\n", dbField.getName(), dbField.getName());
                        result.addNamingIssue(dbField.getName(), "字段命名不一致：数据库和实体类应使用不同的命名规范");
                        incrementIssueType(issueTypeStats, "命名规范不一致");
                    } else {
                        System.out.printf("%-20s %-20s ❌ 未找到匹配的实体类字段\n", dbField.getName(), expectedEntityField);
                        result.incrementMismatchCount();
                        incrementIssueType(issueTypeStats, "普通字段未映射");
                    }
                }
            }
        }
        
        // 检查实体类中是否有数据库不存在的字段（可能是@Transient或@TableField(exist=false)）
        for (String entityField : entityFieldNames) {
            boolean foundInDb = false;
            
            // 检查是否有对应的数据库字段
            for (DatabaseField dbField : dbFields) {
                if (entityField.equals(dbField.getName()) || entityField.equals(snakeToCamel(dbField.getName()))) {
                    foundInDb = true;
                    break;
                }
            }
            
            if (!foundInDb) {
                // 这些字段可能是临时字段，需要通过注解标记
                System.out.printf("%-20s %-20s ⚠️  实体类字段不存在于数据库\n", "", entityField);
                if (VERBOSE) {
                    incrementIssueType(issueTypeStats, "实体类临时字段");
                }
            }
        }
        
        return result;
    }
    
    // 打印一致性检查结果
    private static void printConsistencyResult(ConsistencyResult result, String tableName, String className) {
        System.out.println("\n一致性检查摘要:");
        System.out.println("- 表名: " + tableName);
        System.out.println("- 实体类: " + className);
        System.out.println("- 字段不匹配数: " + result.getMismatchCount());
        
        if (!result.getNamingIssues().isEmpty()) {
            System.out.println("- 命名问题:");
            for (NamingIssue issue : result.getNamingIssues()) {
                System.out.println("  - " + issue.getField() + ": " + issue.getDescription());
            }
        }
    }
    
    // 检查数据库字段命名是否规范（下划线命名）
    private static boolean isValidDatabaseNaming(String fieldName) {
        return fieldName.equals(fieldName.toLowerCase()) && !fieldName.contains(" ") && !fieldName.contains("-");
    }
    
    // 检查Java字段命名是否规范（驼峰命名）
    private static boolean isValidJavaNaming(String fieldName) {
        return Character.isLowerCase(fieldName.charAt(0)) && !fieldName.contains("_") && !fieldName.contains(" ");
    }
    
    // 下划线命名转驼峰命名
    private static String snakeToCamel(String snakeCase) {
        StringBuilder camelCase = new StringBuilder();
        boolean nextUpper = false;
        
        for (int i = 0; i < snakeCase.length(); i++) {
            char c = snakeCase.charAt(i);
            
            if (c == '_') {
                nextUpper = true;
            } else {
                if (nextUpper) {
                    camelCase.append(Character.toUpperCase(c));
                    nextUpper = false;
                } else {
                    camelCase.append(Character.toLowerCase(c));
                }
            }
        }
        
        return camelCase.toString();
    }
    
    // 查找Java文件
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
    
    // 数据库字段类
    private static class DatabaseField {
        private String name;
        private String type;
        private String nullAble;
        private String key;
        
        public DatabaseField(String name, String type, String nullAble, String key) {
            this.name = name;
            this.type = type;
            this.nullAble = nullAble;
            this.key = key;
        }
        
        public String getName() {
            return name;
        }
        
        public String getType() {
            return type;
        }
        
        public String getNullAble() {
            return nullAble;
        }
        
        public String getKey() {
            return key;
        }
    }
    
    // 实体类信息类
    private static class EntityInfo {
        private String className;
        private String tableName;
        private List<String> fields;
        
        public EntityInfo(String className, String tableName) {
            this.className = className;
            this.tableName = tableName;
            this.fields = new ArrayList<>();
        }
        
        public void addField(String field) {
            this.fields.add(field);
        }
        
        public String getClassName() {
            return className;
        }
        
        public String getTableName() {
            return tableName;
        }
        
        public List<String> getFields() {
            return fields;
        }
    }
    
    // 一致性检查结果类
    private static class ConsistencyResult {
        private int mismatchCount;
        private List<NamingIssue> namingIssues;
        
        public ConsistencyResult() {
            this.mismatchCount = 0;
            this.namingIssues = new ArrayList<>();
        }
        
        public void incrementMismatchCount() {
            this.mismatchCount++;
        }
        
        public void addNamingIssue(String field, String description) {
            this.namingIssues.add(new NamingIssue(field, description));
        }
        
        public int getMismatchCount() {
            return mismatchCount;
        }
        
        public List<NamingIssue> getNamingIssues() {
            return namingIssues;
        }
    }
    
    // 命名问题类
    private static class NamingIssue {
        private String field;
        private String description;
        
        public NamingIssue(String field, String description) {
            this.field = field;
            this.description = description;
        }
        
        public String getField() {
            return field;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 表检查结果类
    private static class TableCheckResult {
        private String tableName;
        private String className;
        private ConsistencyResult consistencyResult;
        private boolean noMapping;
        
        public TableCheckResult(String tableName, String className) {
            this.tableName = tableName;
            this.className = className;
            this.noMapping = false;
        }
        
        public void setConsistencyResult(ConsistencyResult consistencyResult) {
            this.consistencyResult = consistencyResult;
        }
        
        public void setNoMapping(boolean noMapping) {
            this.noMapping = noMapping;
        }
        
        public String getTableName() {
            return tableName;
        }
        
        public String getClassName() {
            return className;
        }
        
        public boolean hasIssues() {
            if (noMapping) {
                return true;
            }
            if (consistencyResult != null) {
                return consistencyResult.getMismatchCount() > 0 || !consistencyResult.getNamingIssues().isEmpty();
            }
            return false;
        }
        
        public int getTotalIssues() {
            if (noMapping) {
                return 1; // 未映射算1个问题
            }
            if (consistencyResult != null) {
                return consistencyResult.getMismatchCount() + consistencyResult.getNamingIssues().size();
            }
            return 0;
        }
    }
    
    /**
     * 获取数据库中所有表名
     */
    private static List<String> getAllTables(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        DatabaseMetaData metaData = conn.getMetaData();
        ResultSet rs = metaData.getTables(null, null, null, new String[] {"TABLE"});
        
        while (rs.next()) {
            String tableName = rs.getString("TABLE_NAME");
            // 排除系统表
            if (!tableName.startsWith("sys_") && !tableName.startsWith("information_schema")) {
                tables.add(tableName);
            }
        }
        
        return tables;
    }
    
    /**
     * 获取表的结构信息
     */
    private static List<DatabaseField> getTableStructure(Connection conn, String tableName) throws SQLException {
        List<DatabaseField> fields = new ArrayList<>();
        ResultSet rs = conn.getMetaData().getColumns(null, null, tableName, null);
        
        // 先获取字段信息
        Map<String, DatabaseField> fieldMap = new HashMap<>();
        while (rs.next()) {
            String columnName = rs.getString("COLUMN_NAME");
            String columnType = rs.getString("TYPE_NAME");
            String nullable = rs.getString("IS_NULLABLE");
            DatabaseField field = new DatabaseField(columnName, columnType, nullable, "");
            fieldMap.put(columnName, field);
        }
        
        // 再获取主键信息
        rs = conn.getMetaData().getPrimaryKeys(null, null, tableName);
        while (rs.next()) {
            String columnName = rs.getString("COLUMN_NAME");
            if (fieldMap.containsKey(columnName)) {
                DatabaseField field = fieldMap.get(columnName);
                // 创建新的字段对象，因为原来的对象是不可变的
                field = new DatabaseField(field.getName(), field.getType(), field.getNullAble(), "PRI");
                fieldMap.put(columnName, field);
            }
        }
        
        fields.addAll(fieldMap.values());
        return fields;
    }
    
    /**
     * 根据表名查找对应的实体类
     */
    private static EntityInfo findEntityForTable(Map<String, EntityInfo> entityMap, String tableName) {
        // 直接匹配
        EntityInfo entityInfo = entityMap.get(tableName.toLowerCase());
        if (entityInfo != null) {
            return entityInfo;
        }
        
        // 尝试各种可能的命名转换匹配
        // 1. 去掉表前缀
        String[] prefixes = {"t_", "sys_", "tbl_"};
        for (String prefix : prefixes) {
            if (tableName.startsWith(prefix)) {
                String nameWithoutPrefix = tableName.substring(prefix.length());
                entityInfo = entityMap.get(nameWithoutPrefix.toLowerCase());
                if (entityInfo != null) {
                    return entityInfo;
                }
            }
        }
        
        return null;
    }
    
    /**
     * 解析实体类文件，提取表名和字段信息
     */
    private static EntityInfo parseEntityFile(File file) {
        try {
            String content = new String(Files.readAllBytes(file.toPath()));
            String className = extractClassName(content, file.getName());
            String tableName = extractTableName(content);
            
            if (tableName == null) {
                return null;
            }
            
            EntityInfo entityInfo = new EntityInfo(className, tableName);
            List<String> fields = extractFields(content);
            for (String field : fields) {
                entityInfo.addField(field);
            }
            
            return entityInfo;
        } catch (IOException e) {
            if (VERBOSE) {
                System.err.println("❌ 解析文件失败: " + file.getPath() + " - " + e.getMessage());
            }
            return null;
        }
    }
    
    /**
     * 从文件内容中提取类名
     */
    private static String extractClassName(String content, String fileName) {
        // 从文件名直接获取类名
        return fileName.replace(".java", "");
    }
    
    /**
     * 从实体类中提取表名
     */
    private static String extractTableName(String content) {
        // 匹配 @TableName 注解
        Pattern pattern = Pattern.compile("@TableName\s*\(\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        // 尝试匹配 @Table 注解
        pattern = Pattern.compile("@Table\s*\(\s*name\s*=\s*\"([^\"]+)\"");
        matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        // 尝试匹配 @Table 注解的另一种形式
        pattern = Pattern.compile("@Table\s*\(\s*\"([^\"]+)\"");
        matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        return null;
    }
    
    /**
     * 从实体类中提取字段名
     */
    private static List<String> extractFields(String content) {
        List<String> fields = new ArrayList<>();
        
        // 匹配类成员变量
        Pattern pattern = Pattern.compile("(?:private|protected|public)\s+(?:final\s+)?(?:static\s+)?[\w<>\[\]]+\s+(\w+)\s*[=;]");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String fieldName = matcher.group(1);
            // 排除静态常量和特殊字段
            if (!fieldName.equals("serialVersionUID") && 
                !Pattern.matches("[A-Z_]+", fieldName)) {
                fields.add(fieldName);
            }
        }
        
        return fields;
    }
}