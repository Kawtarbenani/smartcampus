#!/usr/bin/env bash
set -euo pipefail

echo "=== SmartCampus - Arrêt de la démo Docker ==="
docker compose down
echo "Conteneurs arrêtés. (Utilisez 'docker compose down -v' pour réinitialiser la base MySQL)"
