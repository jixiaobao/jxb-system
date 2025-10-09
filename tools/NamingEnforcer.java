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

public class NamingEnforcer {
    private static final String CONFIG_FILE = "NamingConvention.json";
    private static Map<String, String> config = new HashMap<>();
    private static List<String> errors = new ArrayList<>();
    private static int filesChecked = 0;
    private static int issuesFound = 0;
    
    public static void main(String[] args) {
        boolean fixMode = false;
        for (String arg : args) {
            if ("--fix".equals(arg)) {
                fixMode = true;
            }
        }
        
        if (!checkConfigFileExists()) {
            System.err.println("[ERROR] Configuration file not found: " + CONFIG_FILE);
            System.exit(1);
        }
        
        loadConfig();
        
        // Check entity classes for camelCase
        checkEntityClasses(fixMode);
        
        // Check mapper XML files for snake_case
        checkMapperXmlFiles(fixMode);
        
        // Check Java source files for proper naming
        checkSourceFiles(fixMode);
        
        printSummary();
        
        if (issuesFound > 0 && !fixMode) {
            System.out.println("To automatically fix issues, run: java NamingEnforcer --fix");
        }
    }
    
    private static boolean checkConfigFileExists() {
        File configFile = new File(CONFIG_FILE);
        return configFile.exists() && configFile.isFile();
    }
    
    private static void loadConfig() {
        try {
            // Basic field mappings
            config.put("template_name", "templateName");
            config.put("tenant_id", "tenantId");
            config.put("create_time", "createTime");
            config.put("update_time", "updateTime");
            config.put("delete_time", "deleteTime");
            config.put("user_id", "userId");
            config.put("role_id", "roleId");
            System.out.println("Configuration loaded");
        } catch (Exception e) {
            reportError("Failed to load configuration: " + e.getMessage());
        }
    }
    
    private static void checkEntityClasses(boolean fixMode) {
        System.out.println("[CHECK] Scanning entity classes for naming conventions");
        File srcDir = new File("..\\ruoyi-system\\src\\main\\java");
        if (srcDir.exists() && srcDir.isDirectory()) {
            scanDirectory(srcDir, ".java", fixMode);
        } else {
            System.out.println("[INFO] Entity directory not found, skipping");
        }
    }
    
    private static void checkMapperXmlFiles(boolean fixMode) {
        System.out.println("[CHECK] Scanning mapper XML files for naming conventions");
        File xmlDir = new File("..\\ruoyi-system\\src\\main\\resources\\mapper");
        if (xmlDir.exists() && xmlDir.isDirectory()) {
            scanDirectory(xmlDir, ".xml", fixMode);
        } else {
            System.out.println("[INFO] Mapper XML directory not found, skipping");
        }
    }
    
    private static void checkSourceFiles(boolean fixMode) {
        System.out.println("[CHECK] Scanning all source files for naming conventions");
        File srcDir = new File("..");
        if (srcDir.exists() && srcDir.isDirectory()) {
            scanDirectory(srcDir, ".java", fixMode);
            scanDirectory(srcDir, ".xml", fixMode);
        } else {
            System.out.println("[INFO] Source directory not found, skipping");
        }
    }
    
    private static void scanDirectory(File dir, String extension, boolean fixMode) {
        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, extension, fixMode);
            } else if (file.getName().endsWith(extension)) {
                checkFile(file, fixMode);
            }
        }
    }
    
    private static void checkFile(File file, boolean fixMode) {
        try {
            String content = new String(Files.readAllBytes(file.toPath()));
            boolean hasChanges = false;
            String originalContent = content;
            
            filesChecked++;
            
            // Check for naming inconsistencies
            if (file.getName().endsWith(".java")) {
                // Check for snake_case in Java files (should be camelCase)
                for (Map.Entry<String, String> entry : config.entrySet()) {
                    String snakeCase = entry.getKey();
                    String camelCase = entry.getValue();
                    
                    // Check if snake_case is used in Java file where it shouldn't be
                    if (content.contains(snakeCase) && !content.contains("@TableField(\"value=\"\"" + snakeCase + "\"\"\"") && 
                        !content.contains("\"" + snakeCase + "\"")) {
                        reportError("Java file " + file.getName() + " contains snake_case " + snakeCase + ", should use " + camelCase);
                        if (fixMode) {
                            content = content.replace(snakeCase, camelCase);
                            hasChanges = true;
                        }
                    }
                }
            } else if (file.getName().endsWith(".xml")) {
                // Check for camelCase in XML files (should be snake_case)
                for (Map.Entry<String, String> entry : config.entrySet()) {
                    String snakeCase = entry.getKey();
                    String camelCase = entry.getValue();
                    
                    // Check if camelCase is used in XML file where it shouldn't be
                    if (content.contains(camelCase) && !content.contains("\"" + camelCase + "\"")) {
                        reportError("XML file " + file.getName() + " contains camelCase " + camelCase + ", should use " + snakeCase);
                        if (fixMode) {
                            content = content.replace(camelCase, snakeCase);
                            hasChanges = true;
                        }
                    }
                }
            }
            
            // Save changes if in fix mode and changes were made
            if (fixMode && hasChanges) {
                Files.write(file.toPath(), content.getBytes());
                System.out.println("[FIXED] Applied fixes to " + file.getPath());
            }
        } catch (IOException e) {
            reportError("Failed to process file " + file.getPath() + ": " + e.getMessage());
        }
    }
    
    private static void reportError(String message) {
        issuesFound++;
        System.err.println("[ERROR] " + message);
    }
    
    private static void printSummary() {
        System.out.println("\n===== NAMING ENFORCEMENT SUMMARY =====");
        System.out.println("Files checked: " + filesChecked);
        System.out.println("Issues found: " + issuesFound);
        if (issuesFound == 0) {
            System.out.println("[PASS] All naming conventions are correctly enforced!");
        } else {
            System.out.println("[FAIL] Please fix the naming issues listed above");
        }
        System.out.println("=====================================\n");
    }
}