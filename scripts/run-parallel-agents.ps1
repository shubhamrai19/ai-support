# Runs API seeder agent and JUnit test agent in parallel.
# Usage: .\scripts\run-parallel-agents.ps1 [-UseLiveServer]

param(
    [switch]$UseLiveServer,
    [string]$BaseUrl = "http://localhost:8080"
)

$projectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $projectRoot

Write-Host "Launching parallel agents from $projectRoot"

if ($UseLiveServer) {
    $seederJob = Start-Job -Name "ApiSeederAgent" -ScriptBlock {
        param($root, $url)
        Set-Location $root
        & "$root\scripts\ApiSeederAgent.ps1" -BaseUrl $url
    } -ArgumentList $projectRoot, $BaseUrl
} else {
    $seederJob = Start-Job -Name "ApiSeederAgent" -ScriptBlock {
        param($root)
        Set-Location $root
        & "$root\gradlew.bat" seedViaApi --no-daemon 2>&1
    } -ArgumentList $projectRoot
}

$testJob = Start-Job -Name "JUnitAgent" -ScriptBlock {
    param($root)
    Set-Location $root
    & "$root\gradlew.bat" unitTests --no-daemon 2>&1
} -ArgumentList $projectRoot

Write-Host "Waiting for ApiSeederAgent and JUnitAgent..."
Wait-Job -Job $seederJob, $testJob | Out-Null

Write-Host "`n===== ApiSeederAgent output ====="
Receive-Job -Job $seederJob
Write-Host "`n===== JUnitAgent output ====="
Receive-Job -Job $testJob

$seederExit = (Get-Job -Name "ApiSeederAgent").ChildJobs[0].JobStateInfo.Reason
$testState = (Get-Job -Name "JUnitAgent").State

Remove-Job -Job $seederJob, $testJob -Force

if ($testState -ne "Completed") {
    exit 1
}

Write-Host "`nBoth agents finished."
