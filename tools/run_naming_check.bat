@echo off

:MENU
cls
echo =================================================
echo           Naming Convention Enforcement Tool
           JXB-System
=================================================
echo.
echo 1. Run Naming Consistency Checker
echo 2. Run Naming Enforcer (Check only)
echo 3. Run Naming Enforcer with Auto-Fix
echo 4. Exit

set /p choice=Please select an option (1-4): 

if "%choice%"=="1" goto RUN_CHECKER
if "%choice%"=="2" goto RUN_ENFORCER
if "%choice%"=="3" goto RUN_ENFORCER_FIX
if "%choice%"=="4" goto EXIT

echo Invalid choice, please try again.
pause
goto MENU

:RUN_CHECKER
echo Running Naming Consistency Checker...
echo ------------------------------------
java NamingConsistencyChecker
pause
goto MENU

:RUN_ENFORCER
echo Running Naming Enforcer (Check only)...
echo ------------------------------------
java NamingEnforcer
pause
goto MENU

:RUN_ENFORCER_FIX
echo WARNING: This will automatically modify files to fix naming issues!
echo Do you want to continue? (Y/N)
set /p confirm= 

if /i "%confirm%"=="Y" (
    echo Running Naming Enforcer with Auto-Fix...
    echo ------------------------------------
    java NamingEnforcer --fix
) else (
    echo Auto-fix cancelled.
)
pause
goto MENU

:EXIT
echo Thank you for using Naming Convention Enforcement Tool!
echo Press any key to exit...
pause > nul