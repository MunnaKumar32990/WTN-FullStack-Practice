$ErrorActionPreference = 'Stop'
Set-Location (Split-Path -Parent $PSScriptRoot)
foreach ($module in 'backend/services', 'backend/discovery', 'backend/gateway') {
    mvn -f $module package
    if ($LASTEXITCODE) { throw "Build failed for $module" }
}
if (!(Test-Path .env)) {
    $lines = foreach ($key in 'JWT_SECRET','DB_PASSWORD','ADMIN_PASSWORD') {
        $bytes = New-Object byte[] 32
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        $rng.GetBytes($bytes)
        $rng.Dispose()
        "$key=$([Convert]::ToBase64String($bytes))"
    }
    Set-Content -Path .env -Value $lines -Encoding ascii
}
docker compose up -d
