
$ErrorActionPreference = "Stop"
$WorkingDir = Get-Location

# URLs
# Amazon Corretto 17 (Reliable permalink)
$JdkUrl = "https://corretto.aws/downloads/latest/amazon-corretto-17-x64-windows-jdk.zip"
$NodeUrl = "https://nodejs.org/dist/v20.10.0/node-v20.10.0-win-x64.zip"

# Filenames
$JdkZip = "jdk.zip"
$NodeZip = "node.zip"

# Directories
$JdkDirResult = "jdk-17"
$NodeDirResult = "node-20"

# Cleanup previous attempts
if (Test-Path $JdkZip) { Remove-Item $JdkZip }
if (Test-Path $NodeZip) { Remove-Item $NodeZip }

# --- JDK Setup ---
if (-not (Test-Path $JdkDirResult)) {
    Write-Host "Downloading JDK 17 (Corretto)..."
    curl.exe -L -o $JdkZip $JdkUrl
    
    $size = (Get-Item $JdkZip).Length
    Write-Host "Downloaded size: $size bytes"

    if ($size -lt 10000000) {
        Write-Error "Downloaded JDK zip is too small."
    }

    Write-Host "Extracting JDK..."
    tar -xf $JdkZip
    
    # Corretto usually extracts to amazon-corretto-17.x.x.x...
    $extractedJdk = Get-ChildItem -Directory | Where-Object { $_.Name -like "*jdk*" -or $_.Name -like "*corretto*" } | Where-Object { $_.Name -ne $JdkDirResult } | Select-Object -First 1
    if ($extractedJdk) {
        Rename-Item $extractedJdk.FullName -NewName $JdkDirResult
    }
    
    Remove-Item $JdkZip
    Write-Host "JDK setup complete."
}
else {
    Write-Host "JDK already exists."
}

# --- Node Setup ---
if (-not (Test-Path $NodeDirResult)) {
    Write-Host "Downloading Node.js 20..."
    curl.exe -L -o $NodeZip $NodeUrl
    
    $size = (Get-Item $NodeZip).Length
    Write-Host "Downloaded size: $size bytes"

    if ($size -lt 10000000) {
        Write-Error "Downloaded Node zip is too small."
    }

    Write-Host "Extracting Node.js..."
    tar -xf $NodeZip
    
    $extractedNode = Get-ChildItem -Directory | Where-Object { $_.Name -like "node-v20*" -and $_.Name -ne $NodeDirResult } | Select-Object -First 1
    if ($extractedNode) {
        Rename-Item $extractedNode.FullName -NewName $NodeDirResult
    }
    
    Remove-Item $NodeZip
    Write-Host "Node.js setup complete."
}
else {
    Write-Host "Node.js already exists."
}

Write-Host "Environment setup finished."
