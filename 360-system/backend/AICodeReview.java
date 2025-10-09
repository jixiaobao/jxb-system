import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class AICodeReview {
    public static void main(String[] args) {
        System.out.println("🤖 AI代码审查 - 字段命名检查\n");
        
        // 检查常见的AI错误模式
        checkForCommonAIMistakes();
        
        System.out.println("\n📋 给AI的强制检查清单:");
        printAIChecklist();
    }
    
    static void checkForCommonAIMistakes() {
        String[] mistakePatterns = {
            "template_id",   // 下划线命名
            "create_time",
            "update_time",
            "tenant_id",
            "column\\s*=\\s*\"[a-z_]*\"",  // 数据库字段引用
            "#\\{[a-z_]*\\}"               // MyBatis参数引用
        };
        
        String[] correctPatterns = {
            "templateId",    // 驼峰命名
            "createTime",
            "updateTime",
            "tenantId",
            "column\\s*=\\s*\"[a-zA-Z]*\"",
            "#\\{[a-zA-Z]*\\}"
        };
        
        System.out.println("常见AI错误模式检查:");
        for (int i = 0; i < mistakePatterns.length; i++) {
            System.out.println((i + 1) + ". ❌ 错误: " + mistakePatterns[i]);
            System.out.println("   ✅ 正确: " + correctPatterns[i]);
        }
    }
    
    static void printAIChecklist() {
        System.out.println("\n🎯 给AI的强制检查清单（复制这段给AI）:");
        System.out.println("==========================================");
        System.out.println("在生成代码前，必须确认以下事项：");
        System.out.println();
        System.out.println("1. 🔍 字段命名一致性检查");
        System.out.println("   - 数据库字段: templateId (驼峰)");
        System.out.println("   - 实体类注解: @TableField(\"templateId\")");
        System.out.println("   - MyBatis参数: #{templateId}");
        System.out.println("   - XML列名: templateId");
        System.out.println();
        System.out.println("2. ❌ 禁止使用的模式");
        System.out.println("   - template_id (下划线)");
        System.out.println("   - create_time (下划线)");
        System.out.println("   - tenant_id (下划线)");
        System.out.println();
        System.out.println("3. ✅ 必须使用的模式");
        System.out.println("   - templateId (驼峰)");
        System.out.println("   - createTime (驼峰)");
        System.out.println("   - tenantId (驼峰)");
        System.out.println();
        System.out.println("4. 🔄 验证步骤");
        System.out.println("   - 运行 FieldNamingValidator 验证一致性");
        System.out.println("   - 编译测试通过后再提交");
        System.out.println("==========================================");
    }
}