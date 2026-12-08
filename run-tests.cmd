@echo off
REM 一键运行所有单元测试（双击即可）
cd /d "%~dp0"
echo ============================================
echo   Running World-of-Zuul unit tests (mvn test)
echo ============================================
call mvn -B test
pause
