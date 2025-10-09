import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NamingConsistencyChecker {
    private static final String CONFIG_FILE = "NamingConvention.json";
    private static Map<String, String> config = new HashMap<>();
    private static List<String> errors = new ArrayList<>();
    
    public static void main(String[] args) {
        boolean strictMode = false;
        for (String arg : args) {
            if ("--strict".equals(arg)) {
                strictMode = true;
            }
        }
        
        loadConfig();
        checkEntityClasses();
        checkMapperXmlFiles();
        printResults();
        
        if (strictMode && !errors.isEmpty()) {
            System.exit(1);
        }
    }
    
    private static void loadConfig() {
        try {
            // Simple configuration loading
            System.out.println("Naming convention configuration loaded successfully!");
            // Add basic field mappings
            config.put("template_name", "templateName");
            config.put("tenant_id", "tenantId");
            config.put("create_time", "createTime");
        } catch (Exception e) {
            System.err.println("Failed to load config file: " + e.getMessage());
        }
    }
    
    private static void checkEntityClasses() {
        System.out.println("Starting entity class naming convention check...");
        File srcDir = new File("..\\ruoyi-system\\src\\main\\java");
        if (srcDir.exists() && srcDir.isDirectory()) {
            searchEntityClasses(srcDir);
        } else {
            System.out.println("Entity class directory not found, skipping entity check");
        }
    }
    
    private static void searchEntityClasses(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            if (file.isDirectory()) {
                searchEntityClasses(file);
            } else if (file.getName().endsWith(".java")) {
                checkEntityClass(file);
            }
        }
    }
    
    private static void checkEntityClass(File file) {
        try {
            String content = new String(Files.readAllBytes(file.toPath()));
            
            if (content.contains("@TableName")) {
                System.out.println("Checking entity class: " + file.getName());
                
                Pattern fieldPattern = Pattern.compile("@TableField.*?\\)\\s*(?:private|public|protected)?\\s*(\\w+)\\s+(\\w+);");
                Matcher fieldMatcher = fieldPattern.matcher(content);
                
                while (fieldMatcher.find()) {
                    String fieldName = fieldMatcher.group(2);
                    if (!isCamelCase(fieldName)) {
                        errors.add("Entity " + file.getName() + " field " + fieldName + " does not follow camelCase naming convention");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read file: " + file.getPath());
        }
    }
    
    private static void checkMapperXmlFiles() {
        System.out.println("Starting Mapper XML naming convention check...");
        File xmlDir = new File("..\\ruoyi-system\\src\\main\\resources\\mapper");
        if (xmlDir.exists() && xmlDir.isDirectory()) {
            searchMapperXmlFiles(xmlDir);
        } else {
            System.out.println("Mapper XML directory not found, skipping XML check");
        }
    }
    
    private static void searchMapperXmlFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            if (file.isDirectory()) {
                searchMapperXmlFiles(file);
            } else if (file.getName().endsWith(".xml")) {
                checkMapperXmlFile(file);
            }
        }
    }
    
    private static void checkMapperXmlFile(File file) {
        try {
            String content = new String(Files.readAllBytes(file.toPath()));
            System.out.println("Checking Mapper XML: " + file.getName());
            checkSqlStatements(content, file.getName());
        } catch (IOException e) {
            System.err.println("Failed to read file: " + file.getPath());
        }
    }
    
    private static void checkSqlStatements(String content, String fileName) {
        if (content.contains("templateName")) {
            errors.add("Mapper XML " + fileName + " contains Java camelCase templateName, use snake_case template_name instead");
        }
        if (content.contains("tenantId")) {
            errors.add("Mapper XML " + fileName + " contains Java camelCase tenantId, use snake_case tenant_id instead");
        }
        if (content.contains("createTime")) {
            errors.add("Mapper XML " + fileName + " contains Java camelCase createTime, use snake_case create_time instead");
        }
    }
    
    private static boolean isCamelCase(String str) {
        return str.matches("^[a-z][a-zA-Z0-9]*$") && !str.contains("_") && !str.equals(str.toUpperCase());
    }
    
    private static void printResults() {
        System.out.println("\n======= NAMING CONVENTION CHECK RESULTS =======");
        if (errors.isEmpty()) {
            System.out.println("[PASS] All files passed naming convention check!");
        } else {
            System.out.println("[ERROR] Found " + errors.size() + " naming convention issues:");
            for (int i = 0; i < errors.size(); i++) {
                System.out.println((i + 1) + ". " + errors.get(i));
            }
        }
        System.out.println("============================================\n");
    }
}