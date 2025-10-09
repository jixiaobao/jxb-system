import java.io.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * 数据库一致性检查工具（增强版）
 * 专门解决命名不一致问题（templateId vs template_id）
 * 提供自动检测和修复功能，支持多模块结构
 */
public class DatabaseConsistencyCheck {
    // 数据库连接信息
    private static String URL = "jdbc:mysql://localhost:3306/360?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static String USER = "root";
    private static String PASSWORD = "dianjisoft";
    
    // 项目配置 - 支持多模块结构
    private static final String PROJECT_DIR = "d:\\jxb-system";
    private static final String[] BACKEND_DIRS = {
        PROJECT_DIR + "\\360-system\\backend\\ruoyi-360",
        PROJECT_DIR + "\\jxb-backend",
        PROJECT_DIR + "\\ruoyi-system"
    };
    private static List<String> ENTITY_DIRS = new ArrayList<>();
    private static List<String> MAPPER_DIRS = new ArrayList<>();
    
    // 要检查的表 - 可以通过命令行参数修改
    private static String[] TABLES_TO_CHECK = {"evaluation_template"};
    
    // 运行模式配置
    private static boolean VERBOSE = false; // 详细输出模式
    private static boolean CHECK_ALL_TABLES = false; // 是否检查所有表
    private static boolean AUTO_FIX = true; // 是否自动修复
    
    // 命名规范模式
    private static final String CAMEL_CASE_PATTERN = "[a-z][a-zA-Z0-9]*";
    private static final String SNAKE_CASE_PATTERN = "[a-z][a-z0-9_]*";
    
    // 字段映射字典 - 强制使用驼峰命名
    private static final Map<String, String> FIELD_MAPPING_DICT = new HashMap<>();
    
    static {
        // 初始化字段映射字典 - 强制使用驼峰命名
        FIELD_MAPPING_DICT.put("template_id", "templateId");
        FIELD_MAPPING_DICT.put("template_name", "templateName");
        FIELD_MAPPING_DICT.put("tenant_id", "tenantId");
        FIELD_MAPPING_DICT.put("create_time", "createTime");
        FIELD_MAPPING_DICT.put("update_time", "updateTime");
    }
    
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("🔍 数据库一致性强制检查工具（增强版）");
        System.out.println("🚀 专门解决命名不一致问题，支持多模块结构");
        System.out.println("=========================================");
        
        // 加载MySQL驱动
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            if (VERBOSE) {
                System.out.println("✅ MySQL驱动加载成功");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ 找不到MySQL驱动，请确保MySQL驱动JAR文件在类路径中");
            System.err.println("   建议: java -cp .;mysql-connector-java-x.x.x.jar DatabaseConsistencyCheck");
            System.exit(1);
        }
        
        // 处理命令行参数
        processCommandLineArgs(args);
        
        // 初始化模块路径
        initializeModulePaths();
        
        // 显示配置信息
        System.out.println("\n📋 配置信息:");
        System.out.println("-----------------------------------------");
        System.out.println("- 数据库: " + URL);
        System.out.println("- 实体类目录数: " + ENTITY_DIRS.size());
        System.out.println("- Mapper目录数: " + MAPPER_DIRS.size());
        System.out.println("- 检查表模式: " + (CHECK_ALL_TABLES ? "所有表" : "特定表: " + String.join(", ", TABLES_TO_CHECK)));
        System.out.println("- 自动修复: " + (AUTO_FIX ? "已启用" : "已禁用"));
        System.out.println("- 运行模式: " + (VERBOSE ? "详细模式" : "标准模式"));
        
        boolean hasErrors = false;
        Map<String, Integer> issueTypeStats = new HashMap<>(); // 问题类型统计
        List<ConsistencyCheckResult> checkResults = new ArrayList<>(); // 一致性检查结果
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("✅ 成功连接到数据库");
            
            // 获取要检查的表列表
            String[] tablesToCheck = CHECK_ALL_TABLES ? getAllTables(conn) : TABLES_TO_CHECK;
            
            System.out.println("\n📊 表检查概览: 共 " + tablesToCheck.length + " 个表需要检查");
            
            // 1. 检查数据库表字段
            System.out.println("\n📊 1. 数据库表字段检查");
            System.out.println("-----------------------------------------");
            Map<String, List<String>> tableFields = checkDatabaseFields(conn, tablesToCheck, issueTypeStats);
            
            // 2. 检查实体类字段（支持多目录）
            System.out.println("\n📋 2. 实体类字段检查");
            System.out.println("-----------------------------------------");
            Map<String, List<String>> entityFields = checkEntityFieldsFromDirectories(ENTITY_DIRS);
            
            // 3. 检查Mapper XML文件（支持多目录）
            System.out.println("\n📄 3. Mapper XML文件检查");
            System.out.println("-----------------------------------------");
            Map<String, List<String>> mapperFields = checkMapperXMLFilesFromDirectories(MAPPER_DIRS);
            
            // 4. 综合一致性检查
            System.out.println("\n🔄 4. 综合一致性检查");
            System.out.println("-----------------------------------------");
            ConsistencyResult result = performConsistencyCheck(tableFields, entityFields, mapperFields, issueTypeStats, checkResults);
            hasErrors = result.hasErrors();
            
            // 5. 自动修复
            if (hasErrors && AUTO_FIX) {
                System.out.println("\n🛠️ 5. 自动修复模式已启动");
                System.out.println("-----------------------------------------");
                boolean fixSuccess = fixAllInconsistencies(checkResults, MAPPER_DIRS, ENTITY_DIRS);
                
                if (fixSuccess) {
                    System.out.println("✅ 所有命名不一致问题已修复！");
                    // 再次检查确认
                    System.out.println("\n🔍 最终验证检查");
                    System.out.println("-----------------------------------------");
                    runFinalVerification(conn, tablesToCheck);
                }
            }
            
            // 生成增强版报告
            generateEnhancedReport(result, issueTypeStats, checkResults);
            
        } catch (Exception e) {
            System.err.println("❌ 检查过程出错: " + e.getMessage());
            if (VERBOSE) {
                e.printStackTrace();
            }
        }
        
        System.out.println("\n=========================================");
        System.out.println("🔍 数据库一致性检查完成");
        System.out.println("=========================================");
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
            } else if ("--all-tables".equals(args[i]) || "-a".equals(args[i])) {
                CHECK_ALL_TABLES = true;
            } else if ("--no-fix".equals(args[i]) || "-n".equals(args[i])) {
                AUTO_FIX = false;
            } else if ("--db-url".equals(args[i]) && i + 1 < args.length) {
                URL = args[++i];
            } else if ("--db-user".equals(args[i]) && i + 1 < args.length) {
                USER = args[++i];
            } else if ("--db-password".equals(args[i]) && i + 1 < args.length) {
                PASSWORD = args[++i];
            } else if ("--tables".equals(args[i]) && i + 1 < args.length) {
                TABLES_TO_CHECK = args[++i].split(",");
                CHECK_ALL_TABLES = false;
            }
        }
    }
    
    /**
     * 打印帮助信息
     */
    private static void printHelp() {
        System.out.println("数据库一致性检查工具（增强版）");
        System.out.println("用法: java DatabaseConsistencyCheck [选项]");
        System.out.println("选项:");
        System.out.println("  --verbose, -v        详细输出模式");
        System.out.println("  --help, -h           显示此帮助信息");
        System.out.println("  --all-tables, -a     检查所有表");
        System.out.println("  --no-fix, -n         禁用自动修复功能");
        System.out.println("  --db-url URL         指定数据库连接URL");
        System.out.println("  --db-user 用户       指定数据库用户名");
        System.out.println("  --db-password 密码    指定数据库密码");
        System.out.println("  --tables 表1,表2,...  指定要检查的表（逗号分隔）");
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
            "\\src\\main\\java\\com\\ruoyi\\system360\\domain",
            "\\src\\main\\java\\com\\ruoyi\\domain",
            "\\src\\main\\java\\domain"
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
            "\\src\\main\\resources\\mapper\\system360",
            "\\src\\main\\resources\\mapper",
            "\\src\\main\\resources\\mybatis\\mapper"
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
     * 获取数据库中所有表名
     */
    private static String[] getAllTables(Connection conn) throws SQLException {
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
        
        return tables.toArray(new String[0]);
    }
    
    /**
     * 增加问题类型统计
     */
    private static void incrementIssueType(Map<String, Integer> issueTypeStats, String issueType) {
        issueTypeStats.put(issueType, issueTypeStats.getOrDefault(issueType, 0) + 1);
    }
    
    /**
     * 检查数据库表字段
     */
    private static Map<String, List<String>> checkDatabaseFields(Connection conn, String[] tables, Map<String, Integer> issueTypeStats) throws SQLException {
        Map<String, List<String>> tableFields = new HashMap<>();
        
        for (String tableName : tables) {
            if (tableName == null || tableName.trim().isEmpty()) {
                continue;
            }
            
            List<String> fields = new ArrayList<>();
            PreparedStatement stmt = conn.prepareStatement("SHOW COLUMNS FROM " + tableName);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String fieldName = rs.getString("Field");
                fields.add(fieldName);
                
                // 检查命名规范
                if (!isValidDatabaseNaming(fieldName)) {
                    incrementIssueType(issueTypeStats, "数据库字段命名不规范");
                    if (VERBOSE) {
                        System.out.println("❌ 表: " + tableName + ", 字段: " + fieldName + " 命名不规范（应使用下划线命名法）");
                    }
                }
            }
            
            tableFields.put(tableName, fields);
            if (VERBOSE) {
                System.out.println("📝 表 " + tableName + " 共有 " + fields.size() + " 个字段");
            }
        }
        
        return tableFields;
    }
    
    /**
     * 检查实体类字段（支持多目录）
     */
    private static Map<String, List<String>> checkEntityFieldsFromDirectories(List<String> entityDirs) {
        Map<String, List<String>> entityFields = new HashMap<>();
        
        for (String entityDir : entityDirs) {
            File dir = new File(entityDir);
            if (!dir.exists() || !dir.isDirectory()) {
                continue;
            }
            
            if (VERBOSE) {
                System.out.println("🔍 扫描实体类目录: " + entityDir);
            }
            
            List<File> entityFiles = findJavaFiles(entityDir);
            for (File entityFile : entityFiles) {
                parseEntityFile(entityFile, entityFields);
            }
        }
        
        return entityFields;
    }
    
    /**
     * 检查Mapper XML文件（支持多目录）
     */
    private static Map<String, List<String>> checkMapperXMLFilesFromDirectories(List<String> mapperDirs) {
        Map<String, List<String>> mapperFields = new HashMap<>();
        
        for (String mapperDir : mapperDirs) {
            File dir = new File(mapperDir);
            if (!dir.exists() || !dir.isDirectory()) {
                continue;
            }
            
            if (VERBOSE) {
                System.out.println("🔍 扫描Mapper目录: " + mapperDir);
            }
            
            List<File> xmlFiles = findXmlFiles(mapperDir);
            for (File xmlFile : xmlFiles) {
                try {
                    String xmlContent = new String(Files.readAllBytes(xmlFile.toPath()), StandardCharsets.UTF_8);
                    String tableName = extractTableNameFromMapper(xmlContent);
                    
                    if (tableName != null && !tableName.isEmpty()) {
                        List<String> fields = new ArrayList<>();
                        // 提取resultMap字段
                        Pattern resultMapPattern = Pattern.compile("<result property=\"([^\"]+)\"[^>]*>");
                        Matcher resultMapMatcher = resultMapPattern.matcher(xmlContent);
                        while (resultMapMatcher.find()) {
                            fields.add(resultMapMatcher.group(1));
                        }
                        
                        mapperFields.put(tableName, fields);
                        if (VERBOSE) {
                            System.out.println("📝 Mapper文件 " + xmlFile.getName() + " 对应表 " + tableName + "，共 " + fields.size() + " 个字段映射");
                        }
                    }
                } catch (IOException e) {
                    System.err.println("❌ 读取Mapper文件失败: " + xmlFile.getPath());
                }
            }
        }
        
        return mapperFields;
    }
    
    /**
     * 综合一致性检查
     */
    private static ConsistencyResult performConsistencyCheck(Map<String, List<String>> tableFields, 
                                                           Map<String, List<String>> entityFields, 
                                                           Map<String, List<String>> mapperFields, 
                                                           Map<String, Integer> issueTypeStats, 
                                                           List<ConsistencyCheckResult> checkResults) {
        boolean hasErrors = false;
        ConsistencyResult result = new ConsistencyResult();
        
        for (String tableName : tableFields.keySet()) {
            ConsistencyCheckResult tableResult = new ConsistencyCheckResult(tableName);
            
            // 检查实体类是否存在
            if (!entityFields.containsKey(tableName)) {
                incrementIssueType(issueTypeStats, "表缺少对应实体类");
                tableResult.addMissingEntity();
                hasErrors = true;
                if (VERBOSE) {
                    System.out.println("❌ 表: " + tableName + " 缺少对应的实体类");
                }
            }
            
            // 检查Mapper是否存在
            if (!mapperFields.containsKey(tableName)) {
                incrementIssueType(issueTypeStats, "表缺少对应Mapper");
                tableResult.addMissingMapper();
                hasErrors = true;
                if (VERBOSE) {
                    System.out.println("❌ 表: " + tableName + " 缺少对应的Mapper文件");
                }
            }
            
            // 字段映射一致性检查
            if (entityFields.containsKey(tableName) && mapperFields.containsKey(tableName)) {
                List<String> dbFields = tableFields.get(tableName);
                List<String> entityClassFields = entityFields.get(tableName);
                List<String> mapperXmlFields = mapperFields.get(tableName);
                
                // 检查数据库字段与实体类字段的映射
                for (String dbField : dbFields) {
                    String camelField = snakeToCamel(dbField);
                    if (!entityClassFields.contains(camelField)) {
                        incrementIssueType(issueTypeStats, "数据库字段缺少实体类映射");
                        tableResult.addFieldMappingIssue(dbField, "数据库字段缺少实体类映射");
                        hasErrors = true;
                        if (VERBOSE) {
                            System.out.println("❌ 表: " + tableName + ", 数据库字段: " + dbField + " 缺少实体类映射: " + camelField);
                        }
                    }
                }
                
                // 检查实体类字段与Mapper字段的映射
                for (String entityField : entityClassFields) {
                    if (!mapperXmlFields.contains(entityField)) {
                        incrementIssueType(issueTypeStats, "实体类字段缺少Mapper映射");
                        tableResult.addFieldMappingIssue(entityField, "实体类字段缺少Mapper映射");
                        hasErrors = true;
                        if (VERBOSE) {
                            System.out.println("❌ 表: " + tableName + ", 实体类字段: " + entityField + " 缺少Mapper映射");
                        }
                    }
                }
            }
            
            if (tableResult.hasIssues()) {
                checkResults.add(tableResult);
            }
        }
        
        result.setHasErrors(hasErrors);
        return result;
    }
    
    /**
     * 自动修复所有不一致问题
     */
    private static boolean fixAllInconsistencies(List<ConsistencyCheckResult> checkResults, 
                                               List<String> mapperDirs, 
                                               List<String> entityDirs) {
        boolean allFixed = true;
        int totalFixedIssues = 0;
        
        System.out.println("\n🔧 开始自动修复不一致问题...");
        
        for (ConsistencyCheckResult result : checkResults) {
            String tableName = result.getTableName();
            System.out.println("\n🛠️ 正在修复表: " + tableName + " 的问题...");
            int tableIssuesFixed = 0;
            
            // 修复Mapper XML中的字段映射问题
            for (String mapperDir : mapperDirs) {
                List<File> xmlFiles = findXmlFiles(mapperDir);
                for (File xmlFile : xmlFiles) {
                    try {
                        boolean fixed = fixMapperXML(xmlFile, result);
                        if (fixed) {
                            tableIssuesFixed++;
                            totalFixedIssues++;
                            System.out.println("✅ 已修复Mapper文件: " + xmlFile.getName());
                        }
                    } catch (Exception e) {
                        System.err.println("❌ 修复Mapper文件失败: " + xmlFile.getPath() + ", 错误: " + e.getMessage());
                        allFixed = false;
                        if (VERBOSE) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            
            System.out.println("📊 表 " + tableName + " 修复了 " + tableIssuesFixed + " 个问题");
        }
        
        System.out.println("\n✅ 自动修复完成，共修复 " + totalFixedIssues + " 个问题");
        return allFixed;
    }
    
    /**
     * 修复单个Mapper XML文件
     */
    private static boolean fixMapperXML(File xmlFile, ConsistencyCheckResult result) throws IOException {
        String xmlContent = new String(Files.readAllBytes(xmlFile.toPath()), StandardCharsets.UTF_8);
        String originalContent = xmlContent;
        int changesMade = 0;
        
        // 检查文件是否包含表名相关内容
        if (!xmlContent.contains(result.getTableName())) {
            if (VERBOSE) {
                System.out.println("ℹ️ 文件 " + xmlFile.getName() + " 不包含表 " + result.getTableName() + " 的映射，跳过修复");
            }
            return false;
        }
        
        // 修复字段映射问题
        for (FieldMappingIssue issue : result.getFieldMappingIssues()) {
            String fieldName = issue.getFieldName();
            
            // 根据问题类型实现不同的修复逻辑
            if (issue.getIssueType().contains("缺少Mapper映射")) {
                // 在resultMap中添加缺少的字段映射
                String snakeField = camelToSnake(fieldName);
                
                // 查找resultMap节点
                Pattern resultMapPattern = Pattern.compile("(<resultMap[^>]+>)([\\s\\S]*?)(</resultMap>)");
                Matcher resultMapMatcher = resultMapPattern.matcher(xmlContent);
                
                if (resultMapMatcher.find()) {
                    String newResultMapping = "\t\t<result property=\"" + fieldName + "\" column=\"" + snakeField + "\" />\n";
                    String updatedResultMap = resultMapMatcher.group(1) + resultMapMatcher.group(2) + newResultMapping + "\t" + resultMapMatcher.group(3);
                    xmlContent = xmlContent.replace(resultMapMatcher.group(0), updatedResultMap);
                    changesMade++;
                    
                    if (VERBOSE) {
                        System.out.println("➕ 为字段 " + fieldName + " 添加了映射配置");
                    }
                }
            } else if (issue.getIssueType().contains("命名不规范")) {
                // 修复命名不规范的字段
                String correctName = FIELD_MAPPING_DICT.getOrDefault(fieldName, snakeToCamel(fieldName));
                xmlContent = xmlContent.replace("property=\"" + fieldName + "\"", "property=\"" + correctName + "\"");
                changesMade++;
                
                if (VERBOSE) {
                    System.out.println("✏️ 修复了字段命名: " + fieldName + " -> " + correctName);
                }
            }
        }
        
        // 保存修复后的文件
        if (!xmlContent.equals(originalContent)) {
            Files.write(xmlFile.toPath(), xmlContent.getBytes(StandardCharsets.UTF_8));
            System.out.println("📝 已保存修复后的文件: " + xmlFile.getName() + " (变更数: " + changesMade + ")");
            return true;
        }
        return false;
    }
    
    /**
     * 运行最终验证检查
     */
    private static void runFinalVerification(Connection conn, String[] tablesToCheck) throws SQLException {
        Map<String, Integer> finalIssueStats = new HashMap<>();
        Map<String, List<String>> tableFields = checkDatabaseFields(conn, tablesToCheck, finalIssueStats);
        Map<String, List<String>> entityFields = checkEntityFieldsFromDirectories(ENTITY_DIRS);
        Map<String, List<String>> mapperFields = checkMapperXMLFilesFromDirectories(MAPPER_DIRS);
        
        List<ConsistencyCheckResult> finalResults = new ArrayList<>();
        ConsistencyResult result = performConsistencyCheck(tableFields, entityFields, mapperFields, finalIssueStats, finalResults);
        
        if (result.hasErrors()) {
            System.out.println("⚠️ 最终验证仍出现问题：");
            generateEnhancedReport(result, finalIssueStats, finalResults);
        } else {
            System.out.println("✅ 最终验证通过，所有问题已修复！");
        }
    }
    
    /**
     * 生成增强版报告
     */
    private static void generateEnhancedReport(ConsistencyResult result, 
                                             Map<String, Integer> issueTypeStats, 
                                             List<ConsistencyCheckResult> checkResults) {
        System.out.println("\n📊 一致性检查报告");
        System.out.println("=========================================");
        
        if (!result.hasErrors()) {
            System.out.println("🎉 恭喜！所有命名一致，没有发现错误。");
            return;
        }
        
        System.out.println("⚠️ 发现 " + checkResults.size() + " 个表存在问题");
        System.out.println("\n🔍 问题类型统计:");
        System.out.println("-----------------------------------------");
        
        issueTypeStats.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(entry -> System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " 个"));
        
        System.out.println("\n📋 详细问题列表:");
        System.out.println("-----------------------------------------");
        
        for (ConsistencyCheckResult checkResult : checkResults) {
            System.out.println("\n表: " + checkResult.getTableName());
            
            if (checkResult.isMissingEntity()) {
                System.out.println("  ⚠️ 缺少对应的实体类");
            }
            
            if (checkResult.isMissingMapper()) {
                System.out.println("  ⚠️ 缺少对应的Mapper文件");
            }
            
            for (FieldMappingIssue issue : checkResult.getFieldMappingIssues()) {
                System.out.println("  ⚠️ 字段: " + issue.getFieldName() + ", 问题: " + issue.getIssueType());
            }
        }
        
        if (AUTO_FIX) {
            System.out.println("\n🛠️ 修复建议:");
            System.out.println("-----------------------------------------");
            System.out.println("1. 为缺少实体类的表创建对应的实体类");
            System.out.println("2. 为缺少Mapper的表创建对应的Mapper文件");
            System.out.println("3. 修复字段映射不一致问题");
        }
    }
    
    /**
     * 解析实体类文件
     */
    private static void parseEntityFile(File entityFile, Map<String, List<String>> entityFields) {
        try {
            String content = new String(Files.readAllBytes(entityFile.toPath()), StandardCharsets.UTF_8);
            
            // 提取表名（从@TableName注解）
            Pattern tableNamePattern = Pattern.compile("@TableName\\(\\\"([^\\\"]+)\\\"");
            Matcher tableNameMatcher = tableNamePattern.matcher(content);
            String tableName = null;
            
            if (tableNameMatcher.find()) {
                tableName = tableNameMatcher.group(1);
            } else {
                // 如果没有@TableName注解，尝试从类名推断
                Pattern classNamePattern = Pattern.compile("public\\s+class\\s+(\\w+)\\s*");
                Matcher classNameMatcher = classNamePattern.matcher(content);
                if (classNameMatcher.find()) {
                    String className = classNameMatcher.group(1);
                    // 简单转换：UserInfo -> user_info
                    tableName = camelToSnake(className);
                }
            }
            
            if (tableName != null) {
                List<String> fields = new ArrayList<>();
                
                // 提取字段名（private修饰的变量）
                Pattern fieldPattern = Pattern.compile("private\\s+\\w+\\s+(\\w+);");
                Matcher fieldMatcher = fieldPattern.matcher(content);
                
                while (fieldMatcher.find()) {
                    String fieldName = fieldMatcher.group(1);
                    fields.add(fieldName);
                }
                
                entityFields.put(tableName, fields);
                if (VERBOSE) {
                    System.out.println("✅ 解析实体类: " + entityFile.getName() + " -> 表: " + tableName + ", 字段数: " + fields.size());
                }
            }
        } catch (IOException e) {
            System.err.println("❌ 解析实体类文件失败: " + entityFile.getPath() + ", 错误: " + e.getMessage());
            if (VERBOSE) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 查找Java文件
     */
    private static List<File> findJavaFiles(String directory) {
        List<File> javaFiles = new ArrayList<>();
        File dir = new File(directory);
        
        if (dir.exists() && dir.isDirectory()) {
            if (VERBOSE) {
                System.out.println("📂 开始在目录: " + directory + " 中查找Java文件");
            }
            findJavaFilesRecursive(dir, javaFiles);
        } else {
            if (VERBOSE) {
                System.out.println("⚠️ 目录不存在或不是目录: " + directory);
            }
        }
        
        if (VERBOSE) {
            System.out.println("📄 在目录: " + directory + " 中找到 " + javaFiles.size() + " 个Java文件");
        }
        
        return javaFiles;
    }
    
    /**
     * 递归查找Java文件
     */
    private static void findJavaFilesRecursive(File dir, List<File> javaFiles) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    findJavaFilesRecursive(file, javaFiles);
                } else if (file.getName().endsWith(".java")) {
                    javaFiles.add(file);
                }
            }
        }
    }
    
    /**
     * 查找XML文件
     */
    private static List<File> findXmlFiles(String directory) {
        List<File> xmlFiles = new ArrayList<>();
        File dir = new File(directory);
        
        if (dir.exists() && dir.isDirectory()) {
            if (VERBOSE) {
                System.out.println("📂 开始在目录: " + directory + " 中查找XML文件");
            }
            findXmlFilesRecursive(dir, xmlFiles);
        } else {
            if (VERBOSE) {
                System.out.println("⚠️ 目录不存在或不是目录: " + directory);
            }
        }
        
        if (VERBOSE) {
            System.out.println("📄 在目录: " + directory + " 中找到 " + xmlFiles.size() + " 个XML文件");
        }
        
        return xmlFiles;
    }
    
    /**
     * 递归查找XML文件
     */
    private static void findXmlFilesRecursive(File dir, List<File> xmlFiles) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    findXmlFilesRecursive(file, xmlFiles);
                } else if (file.getName().endsWith(".xml")) {
                    xmlFiles.add(file);
                }
            }
        }
    }
    
    /**
     * 从Mapper XML中提取表名
     */
    private static String extractTableNameFromMapper(String xmlContent) {
        // 从select、insert等语句中提取表名
        Pattern tablePattern = Pattern.compile("from\\s+(\\w+)|insert\\s+into\\s+(\\w+)|update\\s+(\\w+)", Pattern.CASE_INSENSITIVE);
        Matcher tableMatcher = tablePattern.matcher(xmlContent);
        
        if (tableMatcher.find()) {
            for (int i = 1; i <= tableMatcher.groupCount(); i++) {
                if (tableMatcher.group(i) != null) {
                    return tableMatcher.group(i);
                }
            }
        }
        return null;
    }
    
    /**
     * 驼峰命名转换为下划线命名
     */
    private static String camelToSnake(String camelCase) {
        return camelCase.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }
    
    /**
     * 一致性检查结果类
     */
    private static class ConsistencyResult {
        private boolean hasErrors;
        
        public boolean hasErrors() {
            return hasErrors;
        }
        
        public void setHasErrors(boolean hasErrors) {
            this.hasErrors = hasErrors;
        }
    }
    
    /**
     * 表一致性检查结果类
     */
    private static class ConsistencyCheckResult {
        private String tableName;
        private boolean missingEntity;
        private boolean missingMapper;
        private List<FieldMappingIssue> fieldMappingIssues;
        
        public ConsistencyCheckResult(String tableName) {
            this.tableName = tableName;
            this.fieldMappingIssues = new ArrayList<>();
        }
        
        public String getTableName() {
            return tableName;
        }
        
        public boolean isMissingEntity() {
            return missingEntity;
        }
        
        public void addMissingEntity() {
            this.missingEntity = true;
        }
        
        public boolean isMissingMapper() {
            return missingMapper;
        }
        
        public void addMissingMapper() {
            this.missingMapper = true;
        }
        
        public List<FieldMappingIssue> getFieldMappingIssues() {
            return fieldMappingIssues;
        }
        
        public void addFieldMappingIssue(String fieldName, String issueType) {
            this.fieldMappingIssues.add(new FieldMappingIssue(fieldName, issueType));
        }
        
        public boolean hasIssues() {
            return missingEntity || missingMapper || !fieldMappingIssues.isEmpty();
        }
        
        public int getTotalIssues() {
            int count = 0;
            if (missingEntity) count++;
            if (missingMapper) count++;
            count += fieldMappingIssues.size();
            return count;
        }
    }
    
    /**
     * 字段映射问题类
     */
    private static class FieldMappingIssue {
        private String fieldName;
        private String issueType;
        
        public FieldMappingIssue(String fieldName, String issueType) {
            this.fieldName = fieldName;
            this.issueType = issueType;
        }
        
        public String getFieldName() {
            return fieldName;
        }
        
        public String getIssueType() {
            return issueType;
        }
    }
    
    /**
     * 检查数据库字段命名是否规范
     */
    private static boolean isValidDatabaseNaming(String fieldName) {
        // 数据库字段应使用下划线命名法
        return fieldName.matches(SNAKE_CASE_PATTERN);
    }
    
    /**
     * 检查Java字段命名是否规范
     */
    private static boolean isValidJavaNaming(String fieldName) {
        // Java字段应使用驼峰命名法
        return fieldName.matches(CAMEL_CASE_PATTERN);
    }
    
    /**
     * 下划线命名转换为驼峰命名
     */
    private static String snakeToCamel(String snakeCase) {
        StringBuilder camelCase = new StringBuilder();
        boolean nextUpperCase = false;
        
        for (int i = 0; i < snakeCase.length(); i++) {
            char c = snakeCase.charAt(i);
            
            if (c == '_') {
                nextUpperCase = true;
            } else {
                if (nextUpperCase) {
                    camelCase.append(Character.toUpperCase(c));
                    nextUpperCase = false;
                } else {
                    camelCase.append(c);
                }
            }
        }
        
        return camelCase.toString();
    }
}