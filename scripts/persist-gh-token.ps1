$ErrorActionPreference = 'Stop'
$ghPath = 'C:\Program Files\GitHub CLI\gh.exe'
if (-not (Test-Path $ghPath)) { $ghPath = 'gh' }
$token = & $ghPath auth token 2>$null
if (-not $token) {
    Write-Error 'No gh token found. Please run `gh auth login` first.'
    exit 1
}
# Persist for future sessions without printing the token
setx GITHUB_TOKEN $token > $null
# Also set for current session
$env:GITHUB_TOKEN = $token
Write-Output 'GITHUB_TOKEN persisted for future sessions and set for current session.'
