@echo off

echo =================================================
echo         自动命名一致性检查工具
           JXB-System
=================================================
echo.

REM 设置错误日志文件
set LOG_FILE="%~dp0\naming_check_results.log"

REM 清空之前的日志文件
echo > %LOG_FILE%

REM 运行命名一致性检查器
echo 正在运行: Naming Consistency Checker
echo ------------------------------------
echo 正在运行: Naming Consistency Checker >> %LOG_FILE%
echo ------------------------------------ >> %LOG_FILE%
java NamingConsistencyChecker >> %LOG_FILE% 2>&1
set checker_status=%errorlevel%
echo 检查完成，结果已保存到日志文件。
echo.

REM 运行命名强制检查器（仅检查）
echo 正在运行: Naming Enforcer (检查模式)
echo ------------------------------------
echo 正在运行: Naming Enforcer (检查模式) >> %LOG_FILE%
echo ------------------------------------ >> %LOG_FILE%
java NamingEnforcer >> %LOG_FILE% 2>&1
set enforcer_status=%errorlevel%
echo 检查完成，结果已保存到日志文件。
echo.

REM 运行字段一致性检查
echo 正在运行: Field Consistency Check
echo ------------------------------------
echo 正在运行: Field Consistency Check >> %LOG_FILE%
echo ------------------------------------ >> %LOG_FILE%
java FieldConsistencyCheck >> %LOG_FILE% 2>&1
set field_consistency_status=%errorlevel%
echo 检查完成，结果已保存到日志文件。
echo.

REM 运行实体字段检查
echo 正在运行: Entity Field Check
echo ------------------------------------
echo 正在运行: Entity Field Check >> %LOG_FILE%
echo ------------------------------------ >> %LOG_FILE%
java EntityFieldCheck >> %LOG_FILE% 2>&1
set entity_field_status=%errorlevel%
echo 检查完成，结果已保存到日志文件。
echo.

REM 运行字段命名验证
echo 正在运行: Field Naming Validator
echo ------------------------------------
echo 正在运行: Field Naming Validator >> %LOG_FILE%
echo ------------------------------------ >> %LOG_FILE%
java FieldNamingValidator >> %LOG_FILE% 2>&1
set validator_status=%errorlevel%
echo 检查完成，结果已保存到日志文件。
echo.

REM 运行字段命名修复器（仅检查模式）
echo 正在运行: Field Naming Fixer (检查模式)
echo ------------------------------------
echo 正在运行: Field Naming Fixer (检查模式) >> %LOG_FILE%
echo ------------------------------------ >> %LOG_FILE%
java FieldNamingFixer --check >> %LOG_FILE% 2>&1
set fixer_status=%errorlevel%
echo 检查完成，结果已保存到日志文件。
echo.

REM 显示总结
echo =================================================
echo 检查工具运行完成！
echo 所有结果已保存到: %LOG_FILE%
echo =================================================
echo.
echo 检查工具运行状态:
echo - Naming Consistency Checker: %checker_status%
echo - Naming Enforcer: %enforcer_status%
echo - Field Consistency Check: %field_consistency_status%
echo - Entity Field Check: %entity_field_status%
echo - Field Naming Validator: %validator_status%
echo - Field Naming Fixer: %fixer_status%
echo.
echo 请查看日志文件了解详细检查结果。
echo 如需修复发现的问题，请运行特定工具并使用--fix参数。
echo =================================================

pause