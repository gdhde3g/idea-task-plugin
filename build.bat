@echo off
setlocal enabledelayedexpansion

set IDEA_HOME=C:\AvirturalCPan\work\idea\IntelliJ IDEA 2024.1
set JAVA_HOME=C:\Users\fgz\.jdks\corretto-17.0.6
set PROJECT_DIR=%cd%

set OUT_DIR=%PROJECT_DIR%\out\production\fgz-task-manager
set JAR_DIR=%PROJECT_DIR%\out\artifacts\fgz_task_manager_jar

mkdir "%OUT_DIR%" 2>nul
mkdir "%JAR_DIR%" 2>nul

set CLASSPATH=
for %%f in ("%IDEA_HOME%\lib\*.jar") do (
    set CLASSPATH=!CLASSPATH!;"%%f"
)
set CLASSPATH=!CLASSPATH!;"%PROJECT_DIR%\src\main\resources"

echo Compiling Java files...
"%JAVA_HOME%\bin\javac.exe" ^
    -d "%OUT_DIR%" ^
    -cp %CLASSPATH% ^
    -sourcepath "%PROJECT_DIR%\src\main\java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\model\Task.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\model\TaskPriority.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\model\TaskUrgency.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\storage\TaskStorage.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\storage\TaskStorageService.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\ui\TaskDialog.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\ui\TaskPanel.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\ui\TaskManagerToolWindowFactory.java" ^
    "%PROJECT_DIR%\src\main\java\com\fgz\taskmanager\action\ToggleTaskPanelAction.java"

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Copying resources...
xcopy /s /y "%PROJECT_DIR%\src\main\resources" "%OUT_DIR%" 2>nul

echo Creating JAR file...
cd "%OUT_DIR%"
"%JAVA_HOME%\bin\jar.exe" cf "%JAR_DIR%\fgz-task-manager-1.0.0.jar" *

if %errorlevel% neq 0 (
    echo JAR creation failed!
    pause
    exit /b 1
)

echo Build completed successfully!
echo JAR file: %JAR_DIR%\fgz-task-manager-1.0.0.jar
pause