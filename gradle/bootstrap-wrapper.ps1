$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$jar = Join-Path $PSScriptRoot 'wrapper\gradle-wrapper.jar'
$sha = '423cb469ccc0ecc31f0e4e1c309976198ccb734cdcbb7029d4bda0f18f57e8d9'
if ((Test-Path -LiteralPath $jar) -and ((Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash -eq $sha)) { exit 0 }
$tmp = "$jar.download"
try {
    Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/gradle/gradle/v9.2.1/gradle/wrapper/gradle-wrapper.jar' -OutFile $tmp
    if ((Get-FileHash -LiteralPath $tmp -Algorithm SHA256).Hash -ne $sha) { throw 'Gradle wrapper SHA256 mismatch' }
    Move-Item -LiteralPath $tmp -Destination $jar -Force
} finally { if (Test-Path -LiteralPath $tmp) { Remove-Item -LiteralPath $tmp -Force } }
