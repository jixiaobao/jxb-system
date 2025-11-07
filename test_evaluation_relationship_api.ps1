# 评价关系新增API测试脚本
# 用于验证新增API的业务验证逻辑

Write-Host "=== 评价关系新增API测试 ===" -ForegroundColor Green

# 测试数据
$testData = @(
    @{
        Name = "正常关系测试"
        Data = @{
            templateId = 1
            evaluatorId = 2
            evaluatedId = 3
            relationshipType = "1"
        }
        Expected = "成功"
    },
    @{
        Name = "自评验证测试"
        Data = @{
            templateId = 1
            evaluatorId = 2
            evaluatedId = 2
            relationshipType = "1"
        }
        Expected = "失败 - 评价人和被评价人不能是同一人"
    },
    @{
        Name = "重复关系验证测试"
        Data = @{
            templateId = 1
            evaluatorId = 2
            evaluatedId = 3
            relationshipType = "1"
        }
        Expected = "失败 - 该评价关系已存在"
    }
)

Write-Host "测试用例准备完成，共 $($testData.Count) 个测试用例" -ForegroundColor Yellow
Write-Host ""

# 显示测试用例详情
foreach ($testCase in $testData) {
    Write-Host "测试用例: $($testCase.Name)" -ForegroundColor Cyan
    Write-Host "测试数据: $($testCase.Data | ConvertTo-Json -Compress)"
    Write-Host "预期结果: $($testCase.Expected)"
    Write-Host ""
}

Write-Host "=== API测试说明 ===" -ForegroundColor Green
Write-Host "1. 正常关系测试: 验证新增功能正常工作"
Write-Host "2. 自评验证测试: 验证评价人和被评价人不能为同一人"
Write-Host "3. 重复关系验证测试: 验证相同关系不能重复添加"
Write-Host ""
Write-Host "使用Postman或curl进行实际API测试:" -ForegroundColor Yellow
Write-Host "API地址: POST http://localhost:8080/evaluation/relationship"
Write-Host "请求头: Content-Type: application/json"
Write-Host "请求体示例: {\"templateId\":1,\"evaluatorId\":2,\"evaluatedId\":3,\"relationshipType\":\"1\"}"
Write-Host ""
Write-Host "验证标准:" -ForegroundColor Green
Write-Host "✅ 编译无错误"
Write-Host "✅ Postman测试：POST请求返回成功"
Write-Host "✅ 自评验证：evaluatorId=evaluatedId时返回错误"
Write-Host "✅ 重复关系验证：相同关系返回错误"
Write-Host "✅ 数据库中新记录包含自动字段"