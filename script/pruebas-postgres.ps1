param(
    [ValidateRange(1, 300)]
    [int]$TiempoEsperaSegundos = 120
)

$ErrorActionPreference = 'Continue'
$imagen = 'postgres:16'
$baseDatos = 'tiendasw_test'
$usuario = 'tiendasw_test'
$contenedor = "tiendasw-it-$([guid]::NewGuid().ToString('N').Substring(0, 12))"
$mavenExitCode = 1
$contenedorIniciado = $false
$dockerDesktop = Join-Path $env:ProgramFiles 'Docker\Docker\Docker Desktop.exe'

function Invoke-Docker {
    param([string[]]$Argumentos)

    $script:salidaDocker = & docker @Argumentos 2>&1
    $script:codigoDocker = $LASTEXITCODE
    return $script:salidaDocker
}

try {
    $null = Invoke-Docker @('info', '--format', '{{.ServerVersion}}')
    if ($codigoDocker -ne 0) {
        if (-not (Test-Path $dockerDesktop)) {
            throw 'Docker no está disponible y no se encontró Docker Desktop.'
        }

        if (-not (Get-Process -Name 'Docker Desktop' -ErrorAction SilentlyContinue)) {
            Start-Process -FilePath $dockerDesktop -ErrorAction Stop
        }

        $limiteDocker = (Get-Date).AddSeconds($TiempoEsperaSegundos)
        do {
            Start-Sleep -Seconds 3
            $null = Invoke-Docker @('info', '--format', '{{.ServerVersion}}')
            if ($codigoDocker -eq 0) {
                break
            }
        } while ((Get-Date) -lt $limiteDocker)

        if ($codigoDocker -ne 0) {
            throw 'El motor de Docker no estuvo disponible antes del tiempo límite.'
        }
    }

    $bytesContrasena = New-Object byte[] 24
    $generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $generador.GetBytes($bytesContrasena)
    }
    finally {
        $generador.Dispose()
    }
    $contrasena = [System.BitConverter]::ToString($bytesContrasena).Replace('-', '').ToLowerInvariant()

    $null = Invoke-Docker @(
        'run', '--detach', '--rm',
        '--name', $contenedor,
        '--publish', '127.0.0.1::5432',
        '--env', "POSTGRES_DB=$baseDatos",
        '--env', "POSTGRES_USER=$usuario",
        '--env', "POSTGRES_PASSWORD=$contrasena",
        $imagen
    )
    if ($codigoDocker -ne 0) {
        throw "No se pudo iniciar el contenedor temporal con la imagen $imagen."
    }
    $contenedorIniciado = $true

    $limiteBaseDatos = (Get-Date).AddSeconds($TiempoEsperaSegundos)
    do {
        $null = Invoke-Docker @('exec', $contenedor, 'pg_isready', '--username', $usuario, '--dbname', $baseDatos)
        if ($codigoDocker -eq 0) {
            break
        }
        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $limiteBaseDatos)

    if ($codigoDocker -ne 0) {
        throw 'PostgreSQL no estuvo disponible antes del tiempo límite.'
    }

    $mapeoPuerto = Invoke-Docker @('port', $contenedor, '5432/tcp')
    if ($codigoDocker -ne 0 -or $mapeoPuerto -notmatch ':(\d+)$') {
        throw 'No se pudo obtener el puerto local asignado al contenedor.'
    }
    $puerto = $Matches[1]

    $env:TIENDASW_TEST_DB_URL = "jdbc:postgresql://127.0.0.1:$puerto/${baseDatos}?currentSchema=tiendasw_it"
    $env:TIENDASW_TEST_DB_USER = $usuario
    $env:TIENDASW_TEST_DB_PASSWORD = $contrasena

    Write-Host "Ejecutando pruebas contra PostgreSQL 16 temporal: $env:TIENDASW_TEST_DB_URL."
    $prioridadErrores = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    mvn clean verify -Ppostgres-integration
    $mavenExitCode = $LASTEXITCODE
    $ErrorActionPreference = $prioridadErrores
}
catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    $mavenExitCode = 1
}
finally {
    Remove-Item Env:TIENDASW_TEST_DB_URL -ErrorAction SilentlyContinue
    Remove-Item Env:TIENDASW_TEST_DB_USER -ErrorAction SilentlyContinue
    Remove-Item Env:TIENDASW_TEST_DB_PASSWORD -ErrorAction SilentlyContinue

    if ($contenedorIniciado) {
        $null = Invoke-Docker @('rm', '--force', $contenedor)
    }
}

exit $mavenExitCode
