
$ErrorActionPreference = "Stop"
$ScriptDir = Get-Location

# Paths
$JdkPath = Join-Path $ScriptDir "jdk-17"
$NodePath = Join-Path $ScriptDir "node-20"
$BackendDir = Join-Path $ScriptDir "backend"
$MavenVersion = "3.9.6"
$MavenPath = Join-Path $BackendDir "apache-maven-$MavenVersion"
$MavenBin = Join-Path $MavenPath "bin"

# Env
$env:JAVA_HOME = $JdkPath
$env:PATH = "$JdkPath\bin;$NodePath;$MavenBin;$env:PATH"
$env:MAVEN_OPTS = "-Dfile.encoding=UTF-8"

Write-Host "Starting Backend..."
Set-Location $BackendDir
mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Dfile.encoding=UTF-8"
