# RuoYiCRM登录测试脚本 - PowerShell 5兼容版本

Write-Host "===== RuoYiCRM 登录测试开始 ====="

# 获取验证码
Write-Host "\n获取验证码..."
try {
    $captchaResponse = Invoke-RestMethod -Uri 'http://localhost:8080/captchaImage' -Method Get
    $captchaUuid = $captchaResponse.uuid
    Write-Host "验证码UUID: $captchaUuid"
} catch {
    Write-Host "获取验证码失败: $_"
    exit 1
}

# 登录参数
$tenant = "tenant1"
$username = "admin"
$password = "admin123"
$code = "1234"

# 执行登录请求
Write-Host "\n执行登录请求..."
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
    }
} catch {
    Write-Host "登录请求异常: $_"
}

# 测试认证接口 - evaluation/template/list
if ($token) {
    Write-Host "\n测试认证接口访问..."
    $authHeaders = @{}
    $authHeaders.Add("Authorization", "Bearer $token")
    $authHeaders.Add("tenant", $tenant)
    
    try {
        $result = Invoke-RestMethod -Uri "http://localhost:8080/evaluation/template/list" -Method Get -Headers $authHeaders
        Write-Host "成功访问 /evaluation/template/list 接口"
        # 验证返回的JSON格式
        Write-Host "返回结果:"
        $result | ConvertTo-Json -Depth 10
    } catch {
        Write-Host "访问接口失败: $_"
    }
}

Write-Host "\n===== 测试完成 ====="