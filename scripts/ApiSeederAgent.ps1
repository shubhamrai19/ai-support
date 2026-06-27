# Hits a running server (default http://localhost:8080) and inserts ~100 records via REST API.
# Usage: .\scripts\ApiSeederAgent.ps1 [-BaseUrl "http://localhost:8080"] [-UserCount 70] [-ChatCount 30]

param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$UserCount = 70,
    [int]$ChatCount = 30
)

$ErrorActionPreference = "Stop"
$registerUrl = "$BaseUrl/api/register"
$chatUrl = "$BaseUrl/api/chat"

function Register-User {
    param([string]$Email, [string]$FullName)
    $body = @{
        email    = $Email
        password = "password123"
        fullName = $FullName
    } | ConvertTo-Json

    return Invoke-RestMethod -Uri $registerUrl -Method Post -Body $body -ContentType "application/json"
}

function Send-Chat {
    param([string]$Token, [string]$Message)
    $headers = @{ Authorization = "Bearer $Token" }
    $body = @{ message = $Message } | ConvertTo-Json
    return Invoke-RestMethod -Uri $chatUrl -Method Post -Headers $headers -Body $body -ContentType "application/json"
}

Write-Host "API Seeder Agent starting against $BaseUrl"
Write-Host "Target: $UserCount registrations + $ChatCount chats"

$success = 0
$failed = 0

1..$UserCount | ForEach-Object {
    try {
        $email = "ps-seed-user-$_@api-test.shop"
        Register-User -Email $email -FullName "PS User $_" | Out-Null
        $success++
    } catch {
        $failed++
        Write-Warning "Register failed for user $_ : $($_.Exception.Message)"
    }
}

1..$ChatCount | ForEach-Object {
    try {
        $email = "ps-seed-chat-$_@api-test.shop"
        $auth = Register-User -Email $email -FullName "PS Chat User $_"
        Send-Chat -Token $auth.token -Message "Where is my order #$_?" | Out-Null
        $success += 2
    } catch {
        $failed++
        Write-Warning "Chat seed failed for $_ : $($_.Exception.Message)"
    }
}

Write-Host "API Seeder Agent done. Successful API calls: $success, Failed: $failed"
