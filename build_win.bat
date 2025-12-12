@echo off
echo ===========================================
echo      Python Douyin Notifier Builder
echo ===========================================

REM Check for PyInstaller
pyinstaller --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] PyInstaller not found.
    echo Please run: pip install pyinstaller
    pause
    exit /b
)

echo Cleaning old builds...
rmdir /s /q build dist 2>nul

echo.
echo Building .exe ...
echo This make take a minute.

REM Build independent executable
REM --noconsole: Don't show terminal
REM --windowed: Same as noconsole
REM --onefile: Bundle everything into one .exe
REM --name: Output name
REM --add-data: Bundle assets if any (syntax: source;dest)

pyinstaller --noconsole --onefile --windowed ^
    --name "DouyinLiveNotifier" ^
    --hidden-import "PyQt6" ^
    --clean ^
    main.py

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Build failed!
    pause
    exit /b
)

echo.
echo ===========================================
echo Build Complete!
echo File located at: dist\DouyinLiveNotifier.exe
echo ===========================================
pause
