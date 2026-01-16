
$ErrorActionPreference = "Stop"
$ScriptDir = Get-Location

# Paths
$NodePath = Join-Path $ScriptDir "node-20"
$FrontendDir = Join-Path $ScriptDir "frontend"

# Env
$env:PATH = "$NodePath;$env:PATH"

Write-Host "Starting Frontend (Headless)..."
cd $FrontendDir
# Run directly
npm run dev
