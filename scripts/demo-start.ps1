$ErrorActionPreference = "Stop"

Write-Host "=== SmartCampus - Demarrage de la demo Docker ===" -ForegroundColor Green

docker info | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Error "Docker Desktop n'est pas demarre. Lancez Docker Desktop puis reessayez."
    exit 1
}

docker compose up -d --build
if ($LASTEXITCODE -ne 0) {
    Write-Error "Echec du demarrage des conteneurs Docker."
    exit 1
}

Write-Host ""
Write-Host "Conteneurs actifs :" -ForegroundColor Cyan
docker compose ps

Write-Host ""
Write-Host "Application prete :" -ForegroundColor Green
Write-Host "  - Frontend : http://localhost:5173"
Write-Host "  - Backend  : http://localhost:8081"
Write-Host "  - MySQL    : localhost:3307 (base: smartcampus)"
Write-Host ""
Write-Host "Comptes de demonstration :" -ForegroundColor Yellow
Write-Host "  - Admin      : admin@smartcampus.tn / admin123"
Write-Host "  - Enseignant : prof@smartcampus.tn / prof123"
Write-Host "  - Etudiant   : etudiant@smartcampus.tn / etudiant123"
