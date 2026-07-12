$ErrorActionPreference = 'Stop'

# Get token from gh
$t = gh auth token
if (-not $t) {
    Write-Error "NO_GH_TOKEN"
    exit 1
}

# Persist and set for current session
setx GITHUB_TOKEN $t | Out-Null
$env:GITHUB_TOKEN = $t
Write-Output "SET_GITHUB_TOKEN"

# Kill any process listening on 8081
$pidEntry = netstat -aon | Select-String ':8081\s' | Select-Object -First 1
if ($pidEntry) {
    $pid = ($pidEntry -split '\s+')[-1]
    if ($pid) { try { taskkill /PID $pid /F | Out-Null; Write-Output ("KILLED_PID:" + $pid) } catch { Write-Output 'FAILED_KILL' } }
}

# Start the Spring Boot app via cmd.exe so quoting is preserved and env is inherited
$mvnCmd = 'mvn -D"spring-boot.run.arguments=--server.port=8081" spring-boot:run'
Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', $mvnCmd -WorkingDirectory (Get-Location) -WindowStyle Hidden -PassThru | Out-Null
Start-Sleep -Seconds 12

# Call the endpoint
$resp = curl.exe -s -w 'HTTPSTATUS:%{http_code}' 'http://localhost:8081/api/access-report?org=github'
$status = $resp -replace '.*HTTPSTATUS:',''
$body = $resp -replace 'HTTPSTATUS:.*$',''
Write-Output "HTTP_STATUS:$status"
Write-Output "BODY:$body"
