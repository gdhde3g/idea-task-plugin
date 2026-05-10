$ideaHome = "C:\AvirturalCPan\work\idea\IntelliJ IDEA 2024.1"
$javaHome = "C:\Users\fgz\.jdks\corretto-17.0.6"
$projectDir = Get-Location
$outDir = "$projectDir\out\production\fgz-task-manager"
$jarDir = "$projectDir\out\artifacts\fgz_task_manager_jar"

New-Item -ItemType Directory -Force -Path $outDir | Out-Null
New-Item -ItemType Directory -Force -Path $jarDir | Out-Null

$ideaLibs = Get-ChildItem -Path "$ideaHome\lib\*.jar" | ForEach-Object { $_.FullName }
$classpath = $ideaLibs -join ";"

Write-Host "Compiling Java files..."

$javaFiles = @(
    "$projectDir\src\main\java\com\fgz\taskmanager\model\TaskPriority.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\model\TaskUrgency.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\model\Task.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\storage\TaskStorage.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\storage\TaskStorageService.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\ui\TaskDialog.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\ui\TaskPanel.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\ui\TaskManagerToolWindowFactory.java",
    "$projectDir\src\main\java\com\fgz\taskmanager\action\ToggleTaskPanelAction.java"
)

& "$javaHome\bin\javac.exe" -d $outDir -cp $classpath -encoding UTF-8 @javaFiles

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "Copying resources..."
Copy-Item -Path "$projectDir\src\main\resources\*" -Destination $outDir -Recurse -Force

Write-Host "Creating JAR file..."
& "$javaHome\bin\jar.exe" cf "$jarDir\fgz-task-manager-1.0.0.jar" -C $outDir .

if ($LASTEXITCODE -ne 0) {
    Write-Host "JAR creation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "Build completed successfully!" -ForegroundColor Green
Write-Host "JAR file: $jarDir\fgz-task-manager-1.0.0.jar"