@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
echo Compiling project...
"C:\Users\Aarav\Java\oracleJdk-25\bin\javac.exe" -cp "lib/gson-2.10.1.jar" -d bin src/taskmanager/Task.java src/taskmanager/TaskManager.java src/taskmanager/StorageManager.java src/taskmanager/CommandHandler.java src/taskmanager/Main.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)
echo Compilation successful!
pause
