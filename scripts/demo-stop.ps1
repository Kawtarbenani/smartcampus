$ErrorActionPreference = "Stop"

Write-Host "=== SmartCampus - Arret de la demo Docker ===" -ForegroundColor Yellow
docker compose down
Write-Host "Conteneurs arretes. (Ajoutez -v a 'docker compose down -v' pour reinitialiser la base MySQL)" -ForegroundColor Cyan
