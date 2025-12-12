@echo off
setlocal
set APP_NAME=DouyinLiveNotifier
set APP_VERSION=1.0.0
set MAIN_JAR=target\douyin-like-notifier-1.0.0.jar

echo ==========================================
echo      Douyin Live Notifier Packager
echo ==========================================

echo Checking Java version...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Java is NOT installed or not in PATH!
    echo.
    echo You need to install JDK 17 + to package this application.
    echo Download link: https://adoptium.net/temurin/releases/?version=17
    echo.
    echo After installing, please reopen this script.
    goto :end
)
echo Java found.

set SKIP_BUILD=0
if exist "%MAIN_JAR%" (
    echo.
    echo Found existing JAR file: %MAIN_JAR%
    set /p "CHOICE=Do you want to skip the Maven build step? (Y/N) [Y]: "
    if /i "%CHOICE%"=="N" set SKIP_BUILD=0
    if /i "%CHOICE%"=="Y" set SKIP_BUILD=1
    if "%CHOICE%"=="" set SKIP_BUILD=1
)

if "%SKIP_BUILD%"=="1" goto :package

echo.
echo Building project with Maven...

REM Check if mvnw.cmd exists, otherwise try mvn
if exist "mvnw.cmd" (
    echo Found mvnw.cmd...
    call mvnw.cmd clean package -DskipTests
) else (
    echo mvnw.cmd not found. trying global 'mvn'...
    call mvn clean package -DskipTests
)

REM Check build result
if %errorlevel% neq 0 (
    echo.
    echo [WARNING] Maven build failed or Maven not found.
    if exist "%MAIN_JAR%" (
        echo Using previously built JAR file...
    ) else (
        echo.
        echo [ERROR] Build failed and no JAR file found!
        echo You need Maven to build the project.
        goto :end
    )
)

:package
if not exist "%MAIN_JAR%" (
    echo.
    echo [ERROR] JAR file not found at: %MAIN_JAR%
    echo Build may have failed or target path is wrong.
    goto :end
)

echo.
echo Packaging for Windows...

REM Check if jpackage exists
where jpackage >nul 2>nul
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] 'jpackage' command not found!
    echo Please make sure you installed a JDK (not just JRE).
    goto :end
)

REM Clean dist folder
if exist "dist" (
    rmdir /s /q dist
)
mkdir dist

REM Run jpackage
jpackage ^
  --name "%APP_NAME%" ^
  --input target ^
  --main-jar douyin-like-notifier-1.0.0.jar ^
  --type app-image ^
  --dest dist ^
  --java-options "-Dfile.encoding=UTF-8" ^
  --app-version "%APP_VERSION%" ^
  --win-console

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] jpackage failed!
    goto :end
)

echo.
echo ==========================================
echo Packaging complete! 
echo Application location: dist\%APP_NAME%
echo Run dist\%APP_NAME%\%APP_NAME%.exe to start.
echo ==========================================

:end
echo.
echo Press any key to exit...
pause >nul
