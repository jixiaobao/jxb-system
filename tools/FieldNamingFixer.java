import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.*;

public class FieldNamingFixer {
    // 项目配置 - 支持多模块结构
    private static final String PROJECT_DIR = "d:\\jxb-system";
    private static final String[] BACKEND_DIRS = {
        PROJECT_DIR + "\\360-system\\backend\\ruoyi-360",
        PROJECT_DIR + "\\jxb-backend",
        PROJECT_DIR + "\\other-modules\\backend"
    };
    private static List<String> ENTITY_DIRS = new ArrayList<>();
    private static List<String> MAPPER_DIRS = new ArrayList<>();
    
    // 修复配置
    private static boolean BACKUP_ENABLED = true; // 启用备份
    private static final String BACKUP_SUFFIX = ".bak";
    private static boolean DRY_RUN = false; // 演练模式，不实际修改文件
    
    public static void main(String[] args) {
        System.out.println("🔧 字段命名自动修复工具 (增强版)\n");
        
        // 处理命令行参数
        processCommandLineArgs(args);
        
        // 初始化模块路径
        initializeModulePaths();
        
        System.out.println("=========================================");
        System.out.println("配置信息:");
        System.out.println("- 修复方向: 下划线命名 → 驼峰命名");
        System.out.println("- 扫描范围: " + ENTITY_DIRS.size() + " 个实体类目录, " + MAPPER_DIRS.size() + " 个Mapper目录");
        System.out.println("- 备份选项: " + (BACKUP_ENABLED ? "已启用" : "已禁用"));
        System.out.println("- 运行模式: " + (DRY_RUN ? "演练模式 (不实际修改文件)" : "实际修复模式"));
        System.out.println("=========================================\n");
        
        try {
            // 统计信息
            int totalFiles = 0;
            int fixedFiles = 0;
            int fixedIssues = 0;
            Map<String, Integer> fixTypeStats = new HashMap<>(); // 修复类型统计
            
            // 修复实体类文件
            System.out.println("📄 开始修复实体类文件...\n");
            List<File> entityFiles = findJavaFilesFromDirectories(ENTITY_DIRS);
            totalFiles += entityFiles.size();
            
            for (File entityFile : entityFiles) {
                Map<String, Integer> fileFixStats = new HashMap<>();
                int issues = fixEntityFile(entityFile, fileFixStats);
                if (issues > 0) {
                    fixedFiles++;
                    fixedIssues += issues;
                    
                    // 更新修复类型统计
                    for (Map.Entry<String, Integer> entry : fileFixStats.entrySet()) {
                        fixTypeStats.put(entry.getKey(), fixTypeStats.getOrDefault(entry.getKey(), 0) + entry.getValue());
                    }
                }
            }
            
            // 修复Mapper XML文件
            System.out.println("\n📝 开始修复Mapper XML文件...\n");
            List<File> mapperFiles = findXmlFilesFromDirectories(MAPPER_DIRS);
            totalFiles += mapperFiles.size();
            
            for (File mapperFile : mapperFiles) {
                Map<String, Integer> fileFixStats = new HashMap<>();
                int issues = fixMapperFile(mapperFile, fileFixStats);
                if (issues > 0) {
                    fixedFiles++;
                    fixedIssues += issues;
                    
                    // 更新修复类型统计
                    for (Map.Entry<String, Integer> entry : fileFixStats.entrySet()) {
                        fixTypeStats.put(entry.getKey(), fixTypeStats.getOrDefault(entry.getKey(), 0) + entry.getValue());
                    }
                }
            }
            
            // 生成增强版修复报告
            generateEnhancedReport(totalFiles, fixedFiles, fixedIssues, fixTypeStats);
            
        } catch (Exception e) {
            System.err.println("❌ 修复过程中出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // 修复实体类文件 - 增强版
    private static int fixEntityFile(File entityFile, Map<String, Integer> fileFixStats) {
        try {
            String content = new String(Files.readAllBytes(entityFile.toPath()));
            String fixedContent = content;
            int issuesFixed = 0;
            
            System.out.println("🔧 修复实体类: " + entityFile.getName());
            
            // 修复@TableField注解中的下划线命名
            Pattern tableFieldPattern = Pattern.compile("@TableField\\([\"']?([\\w_]+)[\"']?\\)");
            Matcher tableFieldMatcher = tableFieldPattern.matcher(content);
            StringBuilder sb = new StringBuilder();
            int lastEnd = 0;
            
            while (tableFieldMatcher.find()) {
                String fullMatch = tableFieldMatcher.group(0);
                String fieldValue = tableFieldMatcher.group(1);
                
                if (isSnakeCase(fieldValue)) {
                    String camelCaseValue = snakeToCamel(fieldValue);
                    String newMatch = fullMatch.replace(fieldValue, camelCaseValue);
                    
                    sb.append(content.substring(lastEnd, tableFieldMatcher.start()));
                    sb.append(newMatch);
                    
                    System.out.println("  ✅ 修复@TableField: " + fieldValue + " → " + camelCaseValue);
                    issuesFixed++;
                    fileFixStats.put("@TableField注解", fileFixStats.getOrDefault("@TableField注解", 0) + 1);
                } else {
                    sb.append(content.substring(lastEnd, tableFieldMatcher.end()));
                }
                
                lastEnd = tableFieldMatcher.end();
            }
            
            sb.append(content.substring(lastEnd));
            fixedContent = sb.toString();
            
            // 修复@TableId注解中的下划线命名
            Pattern tableIdPattern = Pattern.compile("(@TableId\\([^)]*value\\s*=\\s*[\"']?)([\\w_]+)([\"']?[^)]*\\))");
            Matcher tableIdMatcher = tableIdPattern.matcher(fixedContent);
            sb = new StringBuilder();
            lastEnd = 0;
            
            while (tableIdMatcher.find()) {
                String prefix = tableIdMatcher.group(1);
                String fieldValue = tableIdMatcher.group(2);
                String suffix = tableIdMatcher.group(3);
                
                if (isSnakeCase(fieldValue)) {
                    String camelCaseValue = snakeToCamel(fieldValue);
                    
                    sb.append(fixedContent.substring(lastEnd, tableIdMatcher.start()));
                    sb.append(prefix).append(camelCaseValue).append(suffix);
                    
                    System.out.println("  ✅ 修复@TableId: " + fieldValue + " → " + camelCaseValue);
                    issuesFixed++;
                    fileFixStats.put("@TableId注解", fileFixStats.getOrDefault("@TableId注解", 0) + 1);
                } else {
                    sb.append(fixedContent.substring(lastEnd, tableIdMatcher.end()));
                }
                
                lastEnd = tableIdMatcher.end();
            }
            
            sb.append(fixedContent.substring(lastEnd));
            fixedContent = sb.toString();
            
            // 修复实体类字段名（如果需要）
            fixedContent = fixEntityFieldNames(fixedContent, fileFixStats);
            
            // 如果有修改，写入文件
            if (!fixedContent.equals(content)) {
                // 备份原文件
                if (BACKUP_ENABLED && !DRY_RUN) {
                    Files.copy(entityFile.toPath(), Paths.get(entityFile.getPath() + BACKUP_SUFFIX), 
                               StandardCopyOption.REPLACE_EXISTING);
                }
                
                // 写入修改后的内容
                if (!DRY_RUN) {
                    Files.write(entityFile.toPath(), fixedContent.getBytes());
                    System.out.println("  📝 已保存修改后的文件");
                } else {
                    System.out.println("  📝 [演练模式] 不会保存修改后的文件");
                }
            } else {
                System.out.println("  ✓ 无需修复，文件已符合命名规范");
            }
            
            return issuesFixed;
            
        } catch (Exception e) {
            System.err.println("❌ 修复实体类文件失败: " + e.getMessage());
            return 0;
        }
    }

    // 修复Mapper XML文件 - 增强版
    private static int fixMapperFile(File mapperFile, Map<String, Integer> fileFixStats) {
        try {
            String content = new String(Files.readAllBytes(mapperFile.toPath()));
            String fixedContent = content;
            int issuesFixed = 0;
            
            System.out.println("🔧 修复Mapper: " + mapperFile.getName());
            
            // 修复MyBatis参数引用 #{field_name}
            Pattern paramPattern = Pattern.compile("#\\{([\\w_]+)\\}");
            Matcher paramMatcher = paramPattern.matcher(content);
            StringBuilder sb = new StringBuilder();
            int lastEnd = 0;
            
            while (paramMatcher.find()) {
                String fullMatch = paramMatcher.group(0);
                String paramName = paramMatcher.group(1);
                
                if (isSnakeCase(paramName)) {
                    String camelCaseName = snakeToCamel(paramName);
                    String newMatch = fullMatch.replace(paramName, camelCaseName);
                    
                    sb.append(content.substring(lastEnd, paramMatcher.start()));
                    sb.append(newMatch);
                    
                    System.out.println("  ✅ 修复参数引用: " + paramName + " → " + camelCaseName);
                    issuesFixed++;
                    fileFixStats.put("MyBatis参数", fileFixStats.getOrDefault("MyBatis参数", 0) + 1);
                } else {
                    sb.append(content.substring(lastEnd, paramMatcher.end()));
                }
                
                lastEnd = paramMatcher.end();
            }
            
            sb.append(content.substring(lastEnd));
            fixedContent = sb.toString();
            
            // 修复XML中的列名引用
            Pattern columnPattern = Pattern.compile("((?:column|property)=['\"])([\\w_]+)(['\"])");
            Matcher columnMatcher = columnPattern.matcher(fixedContent);
            sb = new StringBuilder();
            lastEnd = 0;
            
            while (columnMatcher.find()) {
                String prefix = columnMatcher.group(1);
                String columnName = columnMatcher.group(2);
                String suffix = columnMatcher.group(3);
                
                if (isSnakeCase(columnName)) {
                    String camelCaseName = snakeToCamel(columnName);
                    
                    sb.append(fixedContent.substring(lastEnd, columnMatcher.start()));
                    sb.append(prefix).append(camelCaseName).append(suffix);
                    
                    System.out.println("  ✅ 修复列名引用: " + columnName + " → " + camelCaseName);
                    issuesFixed++;
                    fileFixStats.put("XML列名引用", fileFixStats.getOrDefault("XML列名引用", 0) + 1);
                } else {
                    sb.append(fixedContent.substring(lastEnd, columnMatcher.end()));
                }
                
                lastEnd = columnMatcher.end();
            }
            
            sb.append(fixedContent.substring(lastEnd));
            fixedContent = sb.toString();
            
            // 如果有修改，写入文件
            if (!fixedContent.equals(content)) {
                // 备份原文件
                if (BACKUP_ENABLED && !DRY_RUN) {
                    Files.copy(mapperFile.toPath(), Paths.get(mapperFile.getPath() + BACKUP_SUFFIX), 
                               StandardCopyOption.REPLACE_EXISTING);
                }
                
                // 写入修改后的内容
                if (!DRY_RUN) {
                    Files.write(mapperFile.toPath(), fixedContent.getBytes());
                    System.out.println("  📝 已保存修改后的文件");
                } else {
                    System.out.println("  📝 [演练模式] 不会保存修改后的文件");
                }
            } else {
                System.out.println("  ✓ 无需修复，文件已符合命名规范");
            }
            
            return issuesFixed;
            
        } catch (Exception e) {
            System.err.println("❌ 修复Mapper文件失败: " + e.getMessage());
            return 0;
        }
    }
    
    // 修复实体类字段名
    private static String fixEntityFieldNames(String content, Map<String, Integer> fileFixStats) {
        // 这里可以实现字段名的自动修复逻辑
        // 默认不修改字段名，只修改注解中的值
        return content;
    }
    
    // 处理命令行参数
    private static void processCommandLineArgs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--no-backup")) {
                BACKUP_ENABLED = false;
            } else if (args[i].equals("--dry-run")) {
                DRY_RUN = true;
            } else if (args[i].equals("--help") || args[i].equals("-h")) {
                printHelp();
                System.exit(0);
            }
        }
    }
    
    // 打印帮助信息
    private static void printHelp() {
        System.out.println("字段命名自动修复工具使用说明：");
        System.out.println("  --no-backup     禁用文件备份");
        System.out.println("  --dry-run       演练模式，不实际修改文件");
        System.out.println("  --help, -h      显示此帮助信息");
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
    
    // 生成增强版修复报告
    private static void generateEnhancedReport(int totalFiles, int fixedFiles, int fixedIssues, Map<String, Integer> fixTypeStats) {
        System.out.println("\n=========================================");
        System.out.println("🎯 修复完成报告");
        System.out.println("=========================================");
        System.out.println("📊 统计信息:");
        System.out.println("- 扫描文件数: " + totalFiles);
        System.out.println("- 修复文件数: " + fixedFiles);
        System.out.println("- 修复问题数: " + fixedIssues);
        System.out.println("- 成功率: " + String.format("%.2f%%", fixedFiles > 0 ? (double)fixedFiles / totalFiles * 100 : 0));
        System.out.println();
        
        if (!fixTypeStats.isEmpty()) {
            System.out.println("🔍 修复类型统计:");
            for (Map.Entry<String, Integer> entry : fixTypeStats.entrySet()) {
                System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " 处");
            }
            System.out.println();
        }
        
        System.out.println("💡 建议:");
        System.out.println("1. 运行完成后建议重新编译项目，确保没有引入新的错误");
        System.out.println("2. 检查修复后的文件，确保命名符合项目规范");
        System.out.println("3. 备份文件位于原文件同目录，后缀为.bak");
        System.out.println("=========================================\n");
    }
    
    // 判断是否为下划线命名
    private static boolean isSnakeCase(String str) {
        return str.contains("_") && !str.equals(str.toLowerCase());
    }
    
    // 下划线命名转驼峰命名
    private static String snakeToCamel(String str) {
        StringBuilder result = new StringBuilder();
        boolean toUpper = false;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '_') {
                toUpper = true;
            } else {
                if (toUpper) {
                    result.append(Character.toUpperCase(c));
                    toUpper = false;
                } else {
                    result.append(c);
                }
            }
        }
        return result.toString();
    }
    
    // 驼峰命名转下划线命名
    private static String camelToSnake(String str) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                result.append('_');
                result.append(Character.toLowerCase(c));
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }
    
    // 查找Java文件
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
    
    // 查找XML文件
    private static List<File> findXmlFiles(String directory) throws IOException {
        List<File> xmlFiles = new ArrayList<>();
        Path startPath = Paths.get(directory);
        
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".xml")) {
                    xmlFiles.add(file.toFile());
                }
                return FileVisitResult.CONTINUE;
            }
        });
        
        return xmlFiles;
    }
    
    // 从多个目录查找Java文件
    private static List<File> findJavaFilesFromDirectories(List<String> directories) throws IOException {
        List<File> allJavaFiles = new ArrayList<>();
        for (String directory : directories) {
            allJavaFiles.addAll(findJavaFiles(directory));
        }
        return allJavaFiles;
    }
    
    // 从多个目录查找XML文件
    private static List<File> findXmlFilesFromDirectories(List<String> directories) throws IOException {
        List<File> allXmlFiles = new ArrayList<>();
        for (String directory : directories) {
            allXmlFiles.addAll(findXmlFiles(directory));
        }
        return allXmlFiles;
    }
}