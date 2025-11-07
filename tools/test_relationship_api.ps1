# 360-评价关系管理API测试脚本 - PowerShell 5兼容版本

Write-Host "===== 360-评价关系管理API测试开始 ====="

# 登录配置
$tenant = "tenant1"
$username = "admin"
$password = "admin123"

# 获取验证码
Write-Host "获取验证码..."
try {
    $captchaResponse = Invoke-RestMethod -Uri 'http://localhost:8080/captchaImage' -Method Get
    $captchaUuid = $captchaResponse.uuid
    Write-Host "验证码UUID: $captchaUuid"
    Write-Host "请输入验证码:"
    $code = Read-Host
} catch {
    Write-Host "获取验证码失败: $_"
    exit 1
}

# 执行登录请求
Write-Host "执行登录请求..."
$loginBody = New-Object PSObject -Property @{username=$username; password=$password; code=$code; uuid=$captchaUuid; tenant=$tenant}
$loginHeaders = @{}
$loginHeaders.Add("Content-Type", "application/json")
$loginHeaders.Add("tenant", $tenant)

$token = $null
try {
    $jsonBody = $loginBody | ConvertTo-Json
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method Post -Headers $loginHeaders -Body $jsonBody
    
    if ($loginResponse.code -eq 200) {
        Write-Host "登录成功! 用户名: $username, 租户: $tenant"
        $token = $loginResponse.token
    } else {
        Write-Host "登录失败: $($loginResponse.msg)"
        exit 1
    }
} catch {
    Write-Host "登录请求异常: $_"
    exit 1
}

# 测试评价关系管理接口 - evaluation/relationship/list
if ($token) {
    Write-Host "测试评价关系管理接口访问..."
    $authHeaders = @{}
    $authHeaders.Add("Authorization", "Bearer $token")
    $authHeaders.Add("tenant", $tenant)
    
    try {
        Write-Host "正在访问 /evaluation/relationship/list 接口..."
        $result = Invoke-RestMethod -Uri "http://localhost:8080/evaluation/relationship/list" -Method Get -Headers $authHeaders
        Write-Host "成功访问 /evaluation/relationship/list 接口"
        
        # 验证返回的JSON格式
        Write-Host "返回结果:" -ForegroundColor Green
        $jsonResult = $result | ConvertTo-Json -Depth 10
        Write-Host $jsonResult
        
        # 验证返回格式是否符合要求
        if ($result.code -eq 200) {
            Write-Host "✅ API返回状态码正确 (200)" -ForegroundColor Green
        } else {
            Write-Host "❌ API返回状态码错误: $($result.code)" -ForegroundColor Red
        }
        
        if ($result.psobject.properties.name -contains "rows") {
            Write-Host "✅ API返回包含rows字段" -ForegroundColor Green
        } else {
            Write-Host "❌ API返回缺少rows字段" -ForegroundColor Red
        }
        
        if ($result.psobject.properties.name -contains "total") {
            Write-Host "✅ API返回包含total字段" -ForegroundColor Green
        } else {
            Write-Host "❌ API返回缺少total字段" -ForegroundColor Red
        }
        
    } catch {
        Write-Host "访问接口失败: $_" -ForegroundColor Red
    }
}

Write-Host "===== 测试完成 ====="