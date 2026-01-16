
$ErrorActionPreference = "Stop"
$ScriptDir = Get-Location

# Paths to portable tools
$JdkPath = Join-Path $ScriptDir "jdk-17"
$NodePath = Join-Path $ScriptDir "node-20"
$BackendDir = Join-Path $ScriptDir "backend"

# Set Environment Variables
$env:JAVA_HOME = $JdkPath
$env:PATH = "$JdkPath\bin;$NodePath;$env:PATH"

Write-Host "--- Debug Information ---"
Write-Host "JAVA_HOME: $env:JAVA_HOME"
java -version

Write-Host "--- Starting Backend ---"
cd $BackendDir
.\mvnw.cmd spring-boot:run > ..\backend.log 2>&1
