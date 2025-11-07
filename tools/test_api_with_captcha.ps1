# 改进的API测试脚本 - 支持验证码输入
Write-Host "===== RuoYiCRM API测试脚本（支持验证码） ====="

# 登录配置
$tenant = "tenant1"
$username = "admin"
$password = "admin123"

# 获取验证码
Write-Host "[1/4] 获取验证码..."
try {
    $captchaResponse = Invoke-RestMethod -Uri 'http://localhost:8080/captchaImage' -Method Get
    $captchaUuid = $captchaResponse.uuid
    Write-Host "验证码UUID: $captchaUuid"
    
    # 显示验证码图片信息
    if ($captchaResponse.img) {
        Write-Host "验证码图片已生成 (Base64编码)"
        Write-Host "提示: 验证码图片需要在前端页面查看，或者使用以下方法:"
        Write-Host "1. 访问 http://localhost:80"
        Write-Host "2. 在登录页面查看验证码图片"
        Write-Host "3. 输入正确的验证码"
    }
} catch {
    Write-Host "获取验证码失败: $_"
    exit 1
}

# 获取用户输入的验证码
Write-Host "[2/4] 请输入验证码 (从登录页面查看):"
$code = Read-Host

if ([string]::IsNullOrEmpty($code)) {
    Write-Host "验证码不能为空"
    exit 1
}

# 执行登录请求
Write-Host "[3/4] 执行登录请求..."
$loginBody = New-Object PSObject -Property @{
    username = $username
    password = $password
    code = $code
    uuid = $captchaUuid
    tenant = $tenant
}

$loginHeaders = @{
    "Content-Type" = "application/json"
    "tenant" = $tenant
}

$token = $null
try {
    $jsonBody = $loginBody | ConvertTo-Json
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method Post -Headers $loginHeaders -Body $jsonBody
    
    if ($loginResponse.code -eq 200) {
        Write-Host "登录成功! 用户名: $username, 租户: $tenant"
        $token = $loginResponse.token
    } else {
        Write-Host "登录失败: $($loginResponse.msg)"
        Write-Host "提示: 验证码可能错误，请重新运行脚本并输入正确的验证码"
        exit 1
    }
} catch {
    Write-Host "登录请求异常: $_"
    exit 1
}

# 测试评价关系管理接口
if ($token) {
    Write-Host "[4/4] 测试评价关系管理接口..."
    
    $authHeaders = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
        "tenant" = $tenant
    }
    
    try {
        # 测试 /evaluation/relationship/list 接口
        Write-Host "测试接口: GET /evaluation/relationship/list"
        $response = Invoke-RestMethod -Uri "http://localhost:8080/evaluation/relationship/list" -Method Get -Headers $authHeaders
        
        if ($response.code -eq 200) {
            Write-Host "接口访问成功!"
            Write-Host "返回数据条数: $($response.total)"
            
            # 检查数据字段
            if ($response.rows.Count -gt 0) {
                $firstItem = $response.rows[0]
                Write-Host "第一条数据检查:"
                Write-Host "- 模板名称 (templateName): $($firstItem.templateName)"
                Write-Host "- 评价人 (evaluatorName): $($firstItem.evaluatorName)"
                Write-Host "- 被评价人 (evaluatedName): $($firstItem.evaluatedName)"
                Write-Host "- 关系类型 (relationshipType): $($firstItem.relationshipType)"
                
                # 检查字段是否完整
                if ([string]::IsNullOrEmpty($firstItem.templateName)) {
                    Write-Host "模板名称字段为空"
                }
                if ([string]::IsNullOrEmpty($firstItem.evaluatorName)) {
                    Write-Host "评价人姓名字段为空"
                }
                if ([string]::IsNullOrEmpty($firstItem.evaluatedName)) {
                    Write-Host "被评价人姓名字段为空"
                }
            } else {
                Write-Host "返回数据为空"
            }
        } else {
            Write-Host "接口返回错误: $($response.msg)"
        }
    } catch {
        Write-Host "访问接口失败: $_"
    }
}

Write-Host "测试完成"