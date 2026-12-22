# Arrete les processus lances par demarrer.ps1 (et uniquement ceux-la). MySQL n'est pas arrete.
Set-Location $PSScriptRoot
$pidFile = 'logs\processus.txt'
if (-not (Test-Path $pidFile)) { Write-Host 'Aucun service demarre par demarrer.cmd'; exit }

$lignes = @(Get-Content $pidFile)
[array]::Reverse($lignes) # Kafka en dernier
foreach ($l in $lignes) {
    $id, $ticks, $nom = $l -split ' ', 3
    $p = Get-Process -Id $id -ErrorAction SilentlyContinue
    # Verification : l'identifiant a pu etre reutilise par un autre programme
    if ($p -and $p.ProcessName -eq 'java' -and $p.StartTime.Ticks -eq $ticks) {
        Stop-Process -Id $id -Force
        Write-Host "  $nom arrete"
    }
}
Remove-Item $pidFile
