@echo off
echo Compiling Java source files...
powershell -Command "Get-ChildItem -Recurse -Filter *.java | Resolve-Path -Relative | ForEach-Object { $_.ToString().Replace('\', '/') } | Out-File -Encoding ASCII sources.txt"
javac -encoding UTF-8 @sources.txt

if %ERRORLEVEL% neq 0 (
    echo.
    echo Compilation failed. Please check your code for errors.
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful! Launching the application...
java gestion.pfe.main.Main

pause
