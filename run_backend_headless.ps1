
$ErrorActionPreference = "Stop"
$ScriptDir = Get-Location

# Paths
$JdkPath = Join-Path $ScriptDir "jdk-17"
$BackendDir = Join-Path $ScriptDir "backend"
$MavenVersion = "3.9.6"
$MavenBin = Join-Path $BackendDir "apache-maven-$MavenVersion\bin"

# Env
$env:JAVA_HOME = $JdkPath
$env:PATH = "$JdkPath\bin;$MavenBin;$env:PATH"
$env:MAVEN_OPTS = "-Dfile.encoding=UTF-8"

Write-Host "Starting Backend (Headless)..."
cd $BackendDir
# Run directly, do not use Start-Process.
# Capture stdout/stderr? run_command will handle it.
mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Dfile.encoding=UTF-8"
