$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$sdkDirectory = Join-Path $projectRoot 'frontend\sdk-demo'

if ($env:JAVA_HOME) {
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}

try {
    Invoke-RestMethod -Uri 'http://localhost:8080/v3/api-docs' -Method Get | Out-Null
} catch {
    throw 'O Backend precisa estar em execução em http://localhost:8080 antes da geração do SDK.'
}

Push-Location $sdkDirectory
try {
    npm.cmd install
    npm.cmd run generate
    npm.cmd run typecheck
} finally {
    Pop-Location
}
