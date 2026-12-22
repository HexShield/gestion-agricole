# Demarre Kafka puis les 9 services, dans l'ordre. Utilisation : demarrer.cmd (arret : arreter.cmd)
# Prerequis : Java 21, Maven, MySQL demarre (port 3306, ou variable DB_PORT).
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$kafkaVersion = '4.4.0'
$kafka = ".outils\kafka_2.13-$kafkaVersion"
$pidFile = 'logs\processus.txt'
$processus = @{}
$jvm = '-Xmx192m', '-XX:+UseSerialGC', '-XX:TieredStopAtLevel=1'
New-Item -ItemType Directory -Force logs, .outils | Out-Null

function Test-Port([int]$port) {
    $c = New-Object Net.Sockets.TcpClient
    try { $c.Connect('127.0.0.1', $port); $true } catch { $false } finally { $c.Dispose() }
}
function Wait-Until([string]$nom, [scriptblock]$pret, [int]$secondes = 120) {
    $fin = (Get-Date).AddSeconds($secondes)
    while (-not (& $pret)) {
        $p = $processus[$nom]
        if ($p -and $p.HasExited) { throw "$nom s'est arrete au demarrage : voir logs\$nom.log" }
        if ((Get-Date) -gt $fin) { throw "$nom ne repond pas apres $secondes s : voir le dossier logs" }
        Start-Sleep -Milliseconds 500
    }
    Write-Host "  $nom pret"
}
function Test-Sante([int]$port) {
    try { (Invoke-WebRequest "http://localhost:$port/actuator/health" -UseBasicParsing -TimeoutSec 5).StatusCode -eq 200 } catch { $false }
}
function Start-Java([string]$nom, [string[]]$arguments) {
    $p = Start-Process java -ArgumentList $arguments -PassThru -WindowStyle Hidden `
        -RedirectStandardOutput "logs\$nom.log" -RedirectStandardError "logs\$nom.err.log"
    $processus[$nom] = $p
    "$($p.Id) $($p.StartTime.Ticks) $nom" | Out-File $pidFile -Append -Encoding ascii
}

$dbPort = if ($env:DB_PORT) { [int]$env:DB_PORT } else { 3306 }
if (-not $env:DB_HOST -and -not (Test-Port $dbPort)) { throw "MySQL ne repond pas sur le port $dbPort : demarrez-le d'abord." }
$services = [ordered]@{ 'discovery-service' = 8761; 'config-service' = 8888; 'gateway-service' = 8080; 'user-service' = 8081
    'exploitation-service' = 8082; 'culture-service' = 8083; 'recolte-service' = 8084; 'stock-service' = 8085; 'web-ui' = 8090 }
foreach ($s in $services.Keys) {
    if (Test-Port $services[$s]) { throw "Le port $($services[$s]) ($s) est deja utilise. Services deja demarres ? (arreter.cmd)" }
    if (-not (Test-Path "$s\target\$s.jar")) { throw "$s n'est pas construit : lancez d'abord  mvn package" }
}
Remove-Item $pidFile -ErrorAction SilentlyContinue

# --- Kafka (telecharge une seule fois, environ 130 Mo)
if (-not (Test-Path $kafka)) {
    Write-Host "Telechargement de Kafka $kafkaVersion..."
    $url = "https://archive.apache.org/dist/kafka/$kafkaVersion/kafka_2.13-$kafkaVersion.tgz"
    curl.exe -fsSL -o .outils\kafka.tgz $url
    if ($LASTEXITCODE) { throw 'Echec du telechargement de Kafka' }
    $attendu = ((curl.exe -fsSL "$url.sha512") -join '') -replace '^[^:]*:', '' -replace '\s', ''
    if ((Get-FileHash .outils\kafka.tgz -Algorithm SHA512).Hash -ne $attendu) { throw 'Archive Kafka corrompue' }
    tar.exe -xzf .outils\kafka.tgz -C .outils
    if ($LASTEXITCODE) { throw 'Echec de l''extraction de Kafka' }
    Remove-Item .outils\kafka.tgz
}
if (Test-Port 9092) { Write-Host 'Kafka deja demarre' }
else {
    Write-Host 'Demarrage de Kafka...'
    # Lance java directement : les scripts .bat de Kafka echouent si le chemin est long
    $conf = '.outils\kafka.properties'
    (Get-Content "$kafka\config\server.properties") -replace '^log.dirs=.*', 'log.dirs=.outils/kafka-data' | Out-File $conf -Encoding ascii
    # 50 partitions par defaut : tres lent a creer sous Windows, inutile en local
    'offsets.topic.num.partitions=3' | Out-File $conf -Append -Encoding ascii
    if (-not (Test-Path .outils\kafka-data\meta.properties)) {
        $id = & java -cp "$kafka\libs\*" kafka.tools.StorageTool random-uuid
        & java -cp "$kafka\libs\*" kafka.tools.StorageTool format -t $id -c $conf --standalone | Out-Null
        if ($LASTEXITCODE) { throw 'Echec de la preparation de Kafka' }
    }
    Start-Java 'Kafka' (@('-Xmx384m') + $jvm[1..2] + @('-cp', "$kafka\libs\*", 'kafka.Kafka', $conf))
    Wait-Until 'Kafka' { Test-Port 9092 }
}

# --- Annuaire et configuration d'abord, puis tous les autres
Write-Host 'Demarrage des services...'
$premiers = 'discovery-service', 'config-service'
foreach ($groupe in $premiers, @($services.Keys | Where-Object { $_ -notin $premiers })) {
    foreach ($s in $groupe) { Start-Java $s ($jvm + @('-jar', "$s\target\$s.jar")) }
    foreach ($s in $groupe) { Wait-Until $s { Test-Sante $services[$s] } }
}
# Attendre que tous soient inscrits dans Eureka, puis que l'annuaire soit diffuse
# (3 s de cache Eureka + 5 s de lecture + 5 s de cache du repartiteur de charge)
Wait-Until 'Annuaire' {
    $inscrits = (Invoke-WebRequest 'http://localhost:8761/eureka/apps' -UseBasicParsing -TimeoutSec 5).Content
    -not ($services.Keys | Where-Object { $_ -ne 'discovery-service' -and $inscrits -notmatch "<name>$_</name>" })
}
Start-Sleep -Seconds 13

Write-Host ''
Write-Host 'Application : http://localhost:8090'
Write-Host 'Annuaire    : http://localhost:8761'
