@echo off
REM 抖音直播点赞感谢系统启动脚本 (Windows)

echo ========================================
echo 启动抖音直播点赞感谢系统...
echo ========================================

REM 检查Java
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo 错误: 未找到Java！
    echo 请先安装Java 17或更高版本
    echo 下载地址: https://adoptium.net/
    pause
    exit /b 1
)

echo Java检查通过

REM 检查Maven Wrapper
if not exist "mvnw.cmd" (
    echo 错误: 未找到Maven Wrapper！
    echo 请确保项目包含mvnw.cmd文件
    pause
    exit /b 1
)

REM 编译打包
echo.
echo 正在编译打包...
call mvnw.cmd clean package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo 编译失败！
    pause
    exit /b 1
)

echo 编译完成
echo.

REM 运行应用
echo ========================================
echo 启动应用...
echo ========================================
java -jar target\douyin-like-notifier-1.0.0.jar

pause
