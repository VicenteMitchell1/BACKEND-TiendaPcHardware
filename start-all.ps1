# ==============================================================================
# Inicia el servidor Eureka y los 6 microservicios en segundo plano SIN Docker (perfil dev, base H2 en memoria).
# Eureka arranca primero: los demás se registran en él y se ubican entre sí por nombre.
# Requisitos: .\build-all.ps1 ejecutado antes y JDK 25. Los secretos se leen de .env
# (si no existe, se genera con setup-env.ps1). Logs en la carpeta logs\.
# ==============================================================================
$base = $PSScriptRoot
# Java 25 obligatorio: los .jar se compilan para Java 25 y una versión anterior no puede ejecutarlos
$javaExe = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { (Get-Command java -ErrorAction SilentlyContinue).Source }
$versionJava = if ($javaExe -and (Test-Path $javaExe)) { (& $javaExe -version 2>&1 | Select-Object -First 1).ToString() } else { "" }
if ($versionJava -notmatch 'version "(\d+)' -or [int]$Matches[1] -lt 25) {
    Write-Host "Se requiere JDK 25. Java encontrado: $($versionJava.Trim())" -ForegroundColor Red
    Write-Host 'Configure JAVA_HOME en esta terminal, por ejemplo:' -ForegroundColor Yellow
    Write-Host '  $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.x"' -ForegroundColor Yellow
    exit 1
}
$java = $javaExe

# 1. Secretos desde .env -> variables de entorno de este proceso (los procesos hijos las heredan)
$envFile = Join-Path $base ".env"
if (-not (Test-Path $envFile)) { & (Join-Path $base "setup-env.ps1") }
Get-Content $envFile | Where-Object { $_ -match '^\s*[A-Z_]+=' } | ForEach-Object {
    $nombre, $valor = $_ -split '=', 2
    Set-Item -Path "env:$($nombre.Trim())" -Value $valor.Trim()
}

$services = @(
    @{ Name = "eureka-server";     Port = 8761 },
    @{ Name = "usuario-service";   Port = 8081 },
    @{ Name = "categoria-service"; Port = 8082 },
    @{ Name = "producto-service";  Port = 8083 },
    @{ Name = "detalle-service";   Port = 8085 },
    @{ Name = "boleta-service";    Port = 8084 },
    @{ Name = "gateway-api";       Port = 8080 }
)

$logs = Join-Path $base "logs"
New-Item -ItemType Directory -Force $logs | Out-Null

Write-Host "Levantando arquitectura de microservicios PC Hardware (perfil dev / H2)..." -ForegroundColor Cyan
foreach ($s in $services) {
    $jar = Join-Path $base "$($s.Name)\target\$($s.Name)-1.0.0.jar"
    if (-not (Test-Path $jar)) {
        Write-Host "No existe $jar. Ejecute primero .\build-all.ps1" -ForegroundColor Red
        exit 1
    }
    Write-Host "Iniciando $($s.Name) en puerto $($s.Port)..." -ForegroundColor Yellow
    Start-Process -FilePath $java -ArgumentList "-jar", "`"$jar`"" -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $logs "$($s.Name).log") -RedirectStandardError (Join-Path $logs "$($s.Name).err.log")
    if ($s.Name -eq "eureka-server") {
        # El registro debe estar arriba antes de que los servicios intenten registrarse
        $hasta = (Get-Date).AddSeconds(60)
        while (-not (Get-NetTCPConnection -LocalPort 8761 -State Listen -ErrorAction SilentlyContinue) -and (Get-Date) -lt $hasta) {
            Start-Sleep -Milliseconds 500
        }
    }
}

# 2. Espera activa hasta que cada puerto responda (máximo 120 s)
Write-Host "`nEsperando que los servicios respondan..." -ForegroundColor Yellow
$limite = (Get-Date).AddSeconds(120)
foreach ($s in $services) {
    while (-not (Get-NetTCPConnection -LocalPort $s.Port -State Listen -ErrorAction SilentlyContinue)) {
        if ((Get-Date) -gt $limite) { break }
        Start-Sleep -Milliseconds 500
    }
}

$estado = $services | ForEach-Object {
    [PSCustomObject]@{ Servicio = $_.Name; Puerto = $_.Port
        Activo = [bool](Get-NetTCPConnection -LocalPort $_.Port -State Listen -ErrorAction SilentlyContinue) }
}
$estado | Format-Table -AutoSize | Out-Host

if ($estado.Activo -contains $false) {
    Write-Host "Algún servicio no inició. Revise logs\<servicio>.log" -ForegroundColor Red
} else {
    Write-Host "Todos los microservicios están activos." -ForegroundColor Green
    Write-Host "API Gateway: http://localhost:8080   Swagger: http://localhost:8080/swagger-ui.html" -ForegroundColor Green
    Write-Host "Eureka: http://localhost:8761 (los servicios tardan unos segundos en aparecer registrados)" -ForegroundColor Green
}
