# 步骤3.10：前后端联调验证测试脚本
# 用于验证评价关系新增功能的完整流程

Write-Host "=== 评价关系管理 - 前后端联调验证测试 ===" -ForegroundColor Green
Write-Host "测试时间: $(Get-Date)" -ForegroundColor Yellow
Write-Host ""

# 测试数据准备
$baseUrl = "http://localhost:8080"
$apiPath = "/evaluation/relationship"

# 测试用例1：正常关系测试
Write-Host "测试用例1：正常关系保存测试" -ForegroundColor Cyan
$testData1 = @{
    templateId = 1
    evaluatorId = 2
    evaluatedId = 3
    relationshipType = "peer"
}

Write-Host "测试数据: $($testData1 | ConvertTo-Json)" -ForegroundColor Gray
Write-Host "预期结果: 保存成功，返回成功信息" -ForegroundColor Gray
Write-Host ""

# 测试用例2：自评验证测试
Write-Host "测试用例2：自评验证测试" -ForegroundColor Cyan
$testData2 = @{
    templateId = 1
    evaluatorId = 1
    evaluatedId = 1
    relationshipType = "peer"
}

Write-Host "测试数据: $($testData2 | ConvertTo-Json)" -ForegroundColor Gray
Write-Host "预期结果: 验证失败，提示'评价人和被评价人不能是同一人'" -ForegroundColor Gray
Write-Host ""

# 测试用例3：重复关系验证测试
Write-Host "测试用例3：重复关系验证测试" -ForegroundColor Cyan
$testData3 = @{
    templateId = 1
    evaluatorId = 2
    evaluatedId = 3
    relationshipType = "peer"
}

Write-Host "测试数据: $($testData3 | ConvertTo-Json)" -ForegroundColor Gray
Write-Host "预期结果: 验证失败，提示'该评价关系已存在，请勿重复添加'" -ForegroundColor Gray
Write-Host ""

# API测试函数
function Test-AddEvaluationRelationship {
    param(
        [Parameter(Mandatory=$true)]
        [object]$TestData,
        [Parameter(Mandatory=$true)]
        [string]$TestCaseName
    )
    
    try {
        Write-Host "执行测试: $TestCaseName" -ForegroundColor Magenta
        
        # 发送POST请求
        $response = Invoke-RestMethod -Uri "$baseUrl$apiPath" -Method Post -Body ($TestData | ConvertTo-Json) -ContentType "application/json"
        
        Write-Host "响应结果: $($response | ConvertTo-Json -Depth 3)" -ForegroundColor Green
        
        if ($response.code -eq 200) {
            Write-Host "✅ 测试通过: $TestCaseName" -ForegroundColor Green
        } else {
            Write-Host "❌ 测试失败: $TestCaseName - $($response.msg)" -ForegroundColor Red
        }
        
    } catch {
        Write-Host "❌ 请求异常: $TestCaseName - $($_.Exception.Message)" -ForegroundColor Red
        if ($_.Exception.Response) {
            $streamReader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $errorResponse = $streamReader.ReadToEnd()
            Write-Host "错误详情: $errorResponse" -ForegroundColor Red
        }
    }
    
    Write-Host ""
}

# 执行测试
Write-Host "开始执行API测试..." -ForegroundColor Yellow
Write-Host ""

# 注意：由于需要手动在前端界面操作，这里主要提供测试用例说明
# 实际测试需要在前端界面手动执行

Write-Host "=== 前端界面操作指南 ===" -ForegroundColor Green
Write-Host "1. 打开浏览器访问: http://localhost:80/evaluation/relationship" -ForegroundColor White
Write-Host "2. 点击'新增'按钮打开表单" -ForegroundColor White
Write-Host "3. 按照以下测试用例逐一验证:" -ForegroundColor White
Write-Host ""

Write-Host "测试用例执行顺序:" -ForegroundColor Cyan
Write-Host "1. 正常关系测试 - 应该成功" -ForegroundColor White
Write-Host "2. 自评验证测试 - 应该失败并显示友好提示" -ForegroundColor White  
Write-Host "3. 重复关系测试 - 应该失败并显示友好提示" -ForegroundColor White
Write-Host ""

Write-Host "验证要点:" -ForegroundColor Cyan
Write-Host "- 表单字段是否正常显示和选择" -ForegroundColor White
Write-Host "- 错误提示信息是否友好清晰" -ForegroundColor White
Write-Host "- 成功操作后列表是否自动刷新" -ForegroundColor White
Write-Host "- 是否有任何JavaScript错误" -ForegroundColor White
Write-Host ""

Write-Host "=== 验证结果记录区域 ===" -ForegroundColor Green
Write-Host "请在下方记录实际测试结果:" -ForegroundColor Yellow
Write-Host ""

Write-Host "测试用例1 - 正常关系保存:" -ForegroundColor Cyan
Write-Host "执行时间: ________" -ForegroundColor Gray
Write-Host "结果: □ 成功 □ 失败" -ForegroundColor Gray
Write-Host "问题描述: ________________________________" -ForegroundColor Gray
Write-Host ""

Write-Host "测试用例2 - 自评验证:" -ForegroundColor Cyan
Write-Host "执行时间: ________" -ForegroundColor Gray
Write-Host "结果: □ 成功 □ 失败" -ForegroundColor Gray
Write-Host "问题描述: ________________________________" -ForegroundColor Gray
Write-Host ""

Write-Host "测试用例3 - 重复关系验证:" -ForegroundColor Cyan
Write-Host "执行时间: ________" -ForegroundColor Gray
Write-Host "结果: □ 成功 □ 失败" -ForegroundColor Gray
Write-Host "问题描述: ________________________________" -ForegroundColor Gray
Write-Host ""

Write-Host "=== 验证完成标准检查 ===" -ForegroundColor Green
Write-Host "请确认以下项目是否全部满足:" -ForegroundColor Yellow
Write-Host ""

$validationItems = @(
    "✅ 前端表单提交成功",
    "✅ 后端API接收数据正确", 
    "✅ 自评验证前端提示友好",
    "✅ 重复关系验证前端提示友好",
    "✅ 正常关系保存成功",
    "✅ 列表自动刷新显示新数据",
    "✅ 无任何错误信息"
)

foreach ($item in $validationItems) {
    Write-Host "$item □" -ForegroundColor White
}

Write-Host ""
Write-Host "=== 测试脚本执行完成 ===" -ForegroundColor Green
Write-Host "请根据上述指南在前端界面进行手动验证" -ForegroundColor Yellow