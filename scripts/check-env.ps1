#requires -Version 5.1
<#
.SYNOPSIS
Checks the local environment and starter-kit files for the Create addon workspace.

.DESCRIPTION
Starts from the repository root (parent of this script's folder), reports OK / WARN / FAIL
for toolchains, local-only components, credentials and OpenCode MCP configuration.
Never prints secret values.

.PARAMETER SkipMcp
Skip running `opencode mcp list` (useful for a quick offline check).

.EXAMPLE
powershell -ExecutionPolicy Bypass -File scripts\check-env.ps1
#>
param(
    [switch]$SkipMcp
)

$ErrorActionPreference = 'Continue'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$script:failCount = 0
$script:warnCount = 0

function Write-Ok([string]$Message) {
    Write-Host "[ OK ] $Message" -ForegroundColor Green
}

function Write-Warn([string]$Message) {
    $script:warnCount++
    Write-Host "[WARN] $Message" -ForegroundColor Yellow
}

function Write-Fail([string]$Message) {
    $script:failCount++
    Write-Host "[FAIL] $Message" -ForegroundColor Red
}

function Write-Section([string]$Title) {
    Write-Host ""
    Write-Host "== $Title ==" -ForegroundColor Cyan
}

function Get-FirstLine([string]$Text) {
    if ([string]::IsNullOrEmpty($Text)) { return '' }
    return ($Text -split "`r?`n" | Where-Object { $_.Trim() -ne '' } | Select-Object -First 1).Trim()
}

function Test-CommandExists([string]$Name) {
    return [bool](Get-Command $Name -ErrorAction SilentlyContinue)
}

Write-Host "Create addon workspace check"
Write-Host "Root: $root"
Write-Host "Host: $([Environment]::OSVersion.VersionString) | PowerShell $($PSVersionTable.PSVersion)"

# ---------------------------------------------------------------------------
Write-Section "Starter-kit files (tracked)"

$requiredFiles = @(
    'opencode.json',
    'AGENTS.md',
    'README.md',
    'CONTRIBUTING.md',
    '.gitattributes',
    '.gitmodules',
    '.github\CODEOWNERS',
    '.github\pull_request_template.md',
    'docs\PLAN.md',
    'docs\MCP.md',
    'docs\SOURCES.md',
    'scripts\github-mcp.mjs',
    'scripts\check-env.ps1',
    '.agents\skills\create-addon\SKILL.md'
)

foreach ($rel in $requiredFiles) {
    if (Test-Path (Join-Path $root $rel)) {
        Write-Ok "file: $rel"
    } else {
        Write-Fail "missing file: $rel"
    }
}

$skillsDir = Join-Path $root '.agents\skills'
if (Test-Path $skillsDir) {
    $skillDirs = @(Get-ChildItem $skillsDir -Directory | Where-Object {
        Test-Path (Join-Path $_.FullName 'SKILL.md')
    })
    $bundled = @($skillDirs | Where-Object { $_.Name -like 'minecraft-*' })
    if ($bundled.Count -ge 8) {
        Write-Ok "skills: $($skillDirs.Count) total, $($bundled.Count) from minecraft-agent-skills"
    } else {
        Write-Warn "skills: only $($bundled.Count) minecraft-* skills found (expected 8)"
    }
    if (Test-Path (Join-Path $skillsDir 'LICENSE-minecraft-agent-skills.txt')) {
        Write-Ok "skills license: LICENSE-minecraft-agent-skills.txt present"
    } else {
        Write-Warn "skills license file is missing"
    }
} else {
    Write-Fail "missing directory: .agents\skills"
}

# ---------------------------------------------------------------------------
Write-Section "opencode.json"

$opencodeJson = Join-Path $root 'opencode.json'
if (Test-Path $opencodeJson) {
    try {
        $cfg = Get-Content $opencodeJson -Raw -Encoding UTF8 | ConvertFrom-Json
        $servers = $cfg.mcp.servers
        if ($null -ne $servers) {
            foreach ($name in @('github', 'playwright', 'context7')) {
                if ($servers.PSObject.Properties.Name -contains $name) {
                    $srv = $servers.$name
                    $extra = ''
                    if ($srv.type -eq 'local' -and $srv.command) { $extra = "command: $($srv.command -join ' ')" }
                    elseif ($srv.type -eq 'remote' -and $srv.url) { $extra = "url: $($srv.url)" }
                    if ($srv.disabled -eq $true) { $extra += ' (disabled)' }
                    Write-Ok "mcp.servers.$name ($($srv.type)) $extra"
                } else {
                    Write-Warn "mcp.servers.$name is not configured"
                }
            }
        } else {
            Write-Fail "opencode.json: mcp.servers is missing"
        }
    } catch {
        Write-Fail "opencode.json is not valid JSON: $($_.Exception.Message)"
    }
}

# ---------------------------------------------------------------------------
Write-Section "CLI tools"

if (Test-CommandExists 'node') {
    $nodeVersion = (& node --version 2>$null | Select-Object -First 1)
    $nodeMajor = 0
    try { $nodeMajor = [int]((($nodeVersion -replace '^v', '') -split '\.')[0]) } catch { }
    if ($nodeMajor -ge 22) { Write-Ok "node $nodeVersion" }
    else { Write-Warn "node $nodeVersion (skills tooling expects >= 22)" }
} else {
    Write-Fail "node not found"
}

if (Test-CommandExists 'npm') {
    Write-Ok "npm $(npm --version 2>$null | Select-Object -First 1)"
} else {
    Write-Warn "npm not found (needed for npx-based MCP servers)"
}

if (Test-CommandExists 'git') {
    Write-Ok "git $(git --version 2>$null | Select-Object -First 1)"
} else {
    Write-Fail "git not found"
}

if (Test-CommandExists 'opencode') {
    Write-Ok "opencode $(opencode --version 2>$null | Select-Object -First 1)"
} else {
    Write-Fail "opencode not found in PATH"
}

if (Test-CommandExists 'gh') {
    Write-Ok "gh $(gh --version 2>$null | Select-Object -First 1)"
} else {
    Write-Warn "gh CLI not found (optional; git credentials are what matter)"
}

# ---------------------------------------------------------------------------
Write-Section "Java"

$localJdk = Join-Path $root 'tools\jdk-21\bin\java.exe'
if (Test-Path $localJdk) {
    $jdkLine = Get-FirstLine ((& $localJdk -version 2>&1) -join "`n")
    if ($jdkLine -match '"(21\.)') {
        Write-Ok "local JDK 21: $jdkLine"
    } else {
        Write-Fail "tools\jdk-21 does not report Java 21: $jdkLine (Git LFS pointer? run: git lfs pull)"
    }
} else {
    Write-Warn "JDK 21 not found at tools\jdk-21 (run: git lfs pull)"
}

if (Test-CommandExists 'java') {
    $sysLine = Get-FirstLine ((& java -version 2>&1) -join "`n")
    if ($sysLine -match '"(21\.)') {
        Write-Ok "system java: $sysLine"
    } else {
        Write-Warn "system java is not 21: $sysLine (use tools\jdk-21 for the addon project)"
    }
}

if ($env:JAVA_HOME) {
    Write-Ok "JAVA_HOME=$env:JAVA_HOME"
} else {
    Write-Warn "JAVA_HOME is not set in this session (set it to tools\jdk-21 for Gradle builds)"
}

# ---------------------------------------------------------------------------
Write-Section "Tools and Create reference (tracked)"

$gitLfsOut = & git lfs version 2>$null
if ($LASTEXITCODE -eq 0 -and $gitLfsOut) {
    Write-Ok "git lfs: $($gitLfsOut | Select-Object -First 1)"
} else {
    Write-Warn "git lfs is not available (needed to fetch tools\jdk-21 from LFS)"
}

$createProps = Join-Path $root 'references\Create\gradle.properties'
if (Test-Path $createProps) {
    $propsText = Get-Content $createProps -Raw -Encoding UTF8
    $mcVer = if ($propsText -match '(?m)^minecraft_version\s*=\s*(.+)$') { $Matches[1].Trim() } else { '?' }
    $neoVer = if ($propsText -match '(?m)^neo_version\s*=\s*(.+)$') { $Matches[1].Trim() } else { '?' }
    $modVer = if ($propsText -match '(?m)^mod_version\s*=\s*(.+)$') { $Matches[1].Trim() } else { '?' }
    Write-Ok "references\Create: Create $modVer, Minecraft $mcVer, NeoForge $neoVer"
    if (Test-Path (Join-Path $root 'references\Create\AGENTS.md')) {
        Write-Ok "references\Create\AGENTS.md: read-only reference clone (do not modify or send PRs upstream)"
    }
} else {
    Write-Warn "references\Create not found (run: git submodule update --init --depth 1)"
}

$ghMcpExe = Join-Path $root 'tools\github-mcp-server\github-mcp-server.exe'
if (Test-Path $ghMcpExe) {
    $ghMcpVersion = Get-FirstLine ((& $ghMcpExe --version 2>&1) -join "`n")
    Write-Ok "github-mcp-server: $ghMcpVersion"
} else {
    Write-Warn "tools\github-mcp-server\github-mcp-server.exe not found (local github MCP will fail to start)"
}

$mcpWrapper = Join-Path $root 'scripts\github-mcp.mjs'
if (Test-CommandExists 'node') {
    $syntax = & node --check $mcpWrapper 2>&1
    if ($LASTEXITCODE -eq 0) { Write-Ok "scripts\github-mcp.mjs syntax OK" }
    else { Write-Fail "scripts\github-mcp.mjs syntax error: $syntax" }
}

# ---------------------------------------------------------------------------
Write-Section "GitHub credentials (via scripts/github-mcp.mjs --check)"

# The Node wrapper reads the token through `git credential fill` and talks to the
# GitHub API itself, so no secret ever passes through PowerShell.

$githubCheck = Join-Path $root 'scripts\github-mcp.mjs'
if ((Test-CommandExists 'node') -and (Test-Path $githubCheck)) {
    $authOut = (& node $githubCheck --check 2>&1 | Out-String).Trim()
    if ($LASTEXITCODE -eq 0) {
        Write-Ok "git credentials for https://github.com present (token hidden)"
        Write-Ok "GitHub API: $authOut"
    } else {
        $authOut = $authOut -replace '^\[github-mcp\]\s*', ''
        Write-Warn "GitHub check: $authOut"
    }
} else {
    Write-Warn "node or scripts\github-mcp.mjs is missing; cannot check GitHub credentials"
}

# ---------------------------------------------------------------------------
if (-not $SkipMcp) {
    Write-Section "OpenCode MCP status"
    if (Test-CommandExists 'opencode') {
        $mcpOut = & opencode mcp list 2>&1 | Out-String
        $mcpLines = @($mcpOut -split "`r?`n" | Where-Object { $_.Trim() -ne '' })
        foreach ($line in $mcpLines) { Write-Host "  $($line.Trim())" }
        if ($mcpOut -match 'github\s+connected') { Write-Ok "MCP github: connected" }
        else { Write-Warn "MCP github is not connected yet (run: opencode mcp list and see docs/MCP.md)" }
        if ($mcpOut -match 'playwright\s+connected') { Write-Ok "MCP playwright: connected" }
        else { Write-Warn "MCP playwright is not connected (may still be pending on first run)" }
        if ($mcpOut -match 'context7\s+disabled') { Write-Ok "MCP context7: disabled (expected, endpoint unreachable from this machine)" }
    }
}

# ---------------------------------------------------------------------------
Write-Section "Summary"
if ($script:failCount -eq 0) {
    Write-Host "Result: OK ($($script:warnCount) warning(s))" -ForegroundColor Green
    exit 0
} else {
    Write-Host "Result: $($script:failCount) failure(s), $($script:warnCount) warning(s)" -ForegroundColor Red
    exit 1
}
