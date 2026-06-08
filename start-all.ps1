param(
  [switch]$SkipDbCheck,
  [switch]$DryRun
)

$ErrorActionPreference = "Stop"

$WorkspaceRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Get-ChildItem -Path $WorkspaceRoot -Directory |
  Where-Object { Test-Path (Join-Path $_.FullName "pom.xml") } |
  Select-Object -First 1 -ExpandProperty FullName

$FrontendParent = Get-ChildItem -Path $WorkspaceRoot -Directory |
  Where-Object { Test-Path (Join-Path $_.FullName "front\package.json") } |
  Select-Object -First 1 -ExpandProperty FullName

if ($FrontendParent) {
  $FrontendDir = Join-Path $FrontendParent "front"
} else {
  $FrontendDir = $null
}

if ($BackendDir) {
  $BackendMvnw = Join-Path $BackendDir "mvnw.cmd"
} else {
  $BackendMvnw = $null
}

function Assert-PathExists {
  param(
    [string]$Path,
    [string]$Name
  )
  if (-not (Test-Path $Path)) {
    throw "$Name path not found: $Path"
  }
}

function Assert-CommandExists {
  param([string]$CommandName)
  if (-not (Get-Command $CommandName -ErrorAction SilentlyContinue)) {
    throw "Command not found: $CommandName"
  }
}

function Start-NewTerminal {
  param(
    [string]$Title,
    [string]$WorkingDir,
    [string]$Command
  )

  $wrapped = @"
`$Host.UI.RawUI.WindowTitle = '$Title'
Set-Location '$WorkingDir'
$Command
"@

  if ($DryRun) {
    Write-Host "[DRY-RUN] Will start window: $Title"
    Write-Host $wrapped
    return
  }

  Start-Process powershell -ArgumentList "-NoExit", "-Command", $wrapped | Out-Null
}

Write-Host "=== Campus Recruit Launcher ==="
Write-Host "Workspace: $WorkspaceRoot"

Assert-PathExists -Path $BackendDir -Name "Backend directory"
Assert-PathExists -Path $FrontendDir -Name "Frontend directory"
Assert-PathExists -Path $BackendMvnw -Name "Backend Maven wrapper"

Assert-CommandExists -CommandName "java"
Assert-CommandExists -CommandName "node"
Assert-CommandExists -CommandName "npm"

if (-not $SkipDbCheck) {
  Write-Host "Checking MySQL port localhost:3306 ..."
  $tcp = Test-NetConnection -ComputerName "localhost" -Port 3306 -WarningAction SilentlyContinue
  if (-not $tcp.TcpTestSucceeded) {
    throw "MySQL(3306) is not reachable. Start DB or use -SkipDbCheck."
  }
  Write-Host "MySQL port is reachable."
} else {
  Write-Host "Skipped database connectivity check."
}

$backendCmd = ".\mvnw.cmd spring-boot:run"
$frontendCmd = @"
if (-not (Test-Path 'node_modules')) {
  Write-Host 'node_modules not found, running npm install ...'
  npm install
}
npm run dev
"@

Start-NewTerminal -Title "Backend - SpringBoot校园招聘系统" -WorkingDir $BackendDir -Command $backendCmd
Start-NewTerminal -Title "Frontend - SpringBoot校园招聘系统" -WorkingDir $FrontendDir -Command $frontendCmd

Write-Host ""
Write-Host "Commands have been sent to new terminal windows."
Write-Host "Backend: http://localhost:8080"
Write-Host "Frontend: http://localhost:5173"
Write-Host ""
Write-Host "Usage:"
Write-Host "  powershell -ExecutionPolicy Bypass -File .\start-all.ps1"
Write-Host "  powershell -ExecutionPolicy Bypass -File .\start-all.ps1 -SkipDbCheck"
Write-Host "  powershell -ExecutionPolicy Bypass -File .\start-all.ps1 -DryRun"
