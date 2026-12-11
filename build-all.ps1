# ==============================================================================
# Compila, ejecuta los tests y empaqueta el servidor Eureka y los 6 microservicios (genera target\*.jar).
# Uso: .\build-all.ps1            (con tests y reporte de cobertura JaCoCo)
#      .\build-all.ps1 -SkipTests (más rápido, sin tests)
# Requiere JDK 25 (JAVA_HOME o java en el PATH). No requiere Maven: usa mvnw.cmd.
# ==============================================================================
param([switch]$SkipTests)

$base = $PSScriptRoot
$services = @("eureka-server", "usuario-service", "categoria-service", "producto-service", "detalle-service", "boleta-service", "gateway-api")
$goal = if ($SkipTests) { "package -DskipTests" } else { "package" }
$fallidos = @()

# Java 25 obligatorio: los .jar se compilan para Java 25 y una versión anterior no puede ejecutarlos
$javaExe = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { (Get-Command java -ErrorAction SilentlyContinue).Source }
$versionJava = if ($javaExe -and (Test-Path $javaExe)) { (& $javaExe -version 2>&1 | Select-Object -First 1).ToString() } else { "" }
if ($versionJava -notmatch 'version "(\d+)' -or [int]$Matches[1] -lt 25) {
    Write-Host "Se requiere JDK 25. Java encontrado: $($versionJava.Trim())" -ForegroundColor Red
    Write-Host 'Configure JAVA_HOME en esta terminal, por ejemplo:' -ForegroundColor Yellow
    Write-Host '  $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.x"' -ForegroundColor Yellow
    exit 1
}

Write-Host "Compilando Eureka y los 6 microservicios ($goal)..." -ForegroundColor Cyan
foreach ($name in $services) {
    Write-Host "`n>>> $name" -ForegroundColor Yellow
    Push-Location (Join-Path $base $name)
    cmd /c ".\mvnw.cmd -B -q clean $goal"
    if ($LASTEXITCODE -eq 0) {
        Write-Host "[$name] OK -> target\$name-1.0.0.jar" -ForegroundColor Green
    } else {
        Write-Host "[$name] ERROR (revise la salida anterior)" -ForegroundColor Red
        $fallidos += $name
    }
    Pop-Location
}

if ($fallidos.Count -gt 0) {
    Write-Host "`nFallaron: $($fallidos -join ', ')" -ForegroundColor Red
    exit 1
}
Write-Host "`nCompilación completa. Reportes de cobertura: <servicio>\target\site\jacoco\index.html" -ForegroundColor Cyan
