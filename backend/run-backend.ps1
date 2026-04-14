$envPath = Join-Path (Split-Path $PSScriptRoot -Parent) ".env"

if (Test-Path $envPath) {
    Get-Content $envPath | ForEach-Object {
        if ($_ -match '^\s*#' -or $_ -match '^\s*$') {
            return
        }

        $parts = $_.Split('=', 2)
        if ($parts.Length -eq 2) {
            [Environment]::SetEnvironmentVariable($parts[0], $parts[1], 'Process')
        }
    }
}

$maven = "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven3\bin\mvn.cmd"
$repo = "-Dmaven.repo.local=$PSScriptRoot\.m2repo"

Set-Location $PSScriptRoot
& $maven $repo liberty:run
