
$ErrorActionPreference = "Stop"
$ScriptDir = Get-Location

# Paths to portable tools
$JdkPath = Join-Path $ScriptDir "jdk-17"
$NodePath = Join-Path $ScriptDir "node-20"
$BackendDir = Join-Path $ScriptDir "backend"
# Maven path configuration
$MavenVersion = "3.9.6"
$MavenDirName = "apache-maven-$MavenVersion"
$MavenPath = Join-Path $BackendDir $MavenDirName
$MavenBin = Join-Path $MavenPath "bin"

# Set Environment Variables for this session
$env:JAVA_HOME = $JdkPath
$env:PATH = "$JdkPath\bin;$NodePath;$MavenBin;$env:PATH"

Write-Host "Environment configured."
Write-Host "JAVA_HOME: $env:JAVA_HOME"
try { $ver = java -version 2>&1 | Out-String; Write-Host "Java detected." } catch {}

# --- Maven Setup ---
# Check if Maven exists in backend directory (standard place for this repo's logic)
if (-not (Test-Path "$MavenBin\mvn.cmd")) {
    Write-Host "Maven not found. Downloading Maven $MavenVersion..."
    $MavenUrl = "https://archive.apache.org/dist/maven/maven-3/$MavenVersion/binaries/apache-maven-$MavenVersion-bin.zip"
    $MavenZip = Join-Path $BackendDir "maven.zip"
    
    # Download
    curl.exe -L -o $MavenZip $MavenUrl
    
    if ((Get-Item $MavenZip).Length -lt 1000000) {
        Write-Error "Downloaded Maven zip is too small."
    }
    
    Write-Host "Extracting Maven..."
    # Extract to backend dir
    tar -xf $MavenZip -C $BackendDir
    
    Remove-Item $MavenZip
    Write-Host "Maven setup complete."
}
else {
    Write-Host "Maven already exists."
}

# --- Backend ---
Write-Host "Starting Backend in a new window..."

# Force UTF-8 for JVM and ensuring Spring Boot runs with it
$env:MAVEN_OPTS = "-Dfile.encoding=UTF-8"
$BackendCommand = "cd /d `"$BackendDir`" && mvn spring-boot:run -Dspring-boot.run.jvmArguments=`"-Dfile.encoding=UTF-8`""

Start-Process -FilePath "cmd.exe" -ArgumentList "/k", "$BackendCommand" -WorkingDirectory $BackendDir

# --- Frontend ---
$FrontendDir = Join-Path $ScriptDir "frontend"
Write-Host "Setting up Frontend..."
Push-Location $FrontendDir

if (-not (Test-Path "node_modules")) {
    Write-Host "Installing frontend dependencies (npm install)..."
    npm install
}

Write-Host "Starting Frontend in a new window..."
$FrontendCommand = "npm run dev"
# Ensure env vars are set in the new window as well
$EnvSetup = "set `"PATH=$JdkPath\bin;$NodePath;$MavenBin;%PATH%`" && set `"JAVA_HOME=$JdkPath`""
$FullFrontendCommand = "$EnvSetup && cd /d `"$FrontendDir`" && $FrontendCommand"

Start-Process -FilePath "cmd.exe" -ArgumentList "/k", "$FullFrontendCommand" -WorkingDirectory $FrontendDir

Pop-Location

Write-Host "Application launching..."
Write-Host "Backend will be available at: http://localhost:8080"
Write-Host "Frontend will be available at: http://localhost:5173 (usually)"
