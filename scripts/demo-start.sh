#!/usr/bin/env bash
set -euo pipefail

echo "=== SmartCampus - Démarrage de la démo Docker ==="

if ! docker info >/dev/null 2>&1; then
  echo "Erreur : Docker n'est pas démarré." >&2
  exit 1
fi

docker compose up -d --build

echo ""
docker compose ps

echo ""
echo "Application prête :"
echo "  - Frontend : http://localhost:5173"
echo "  - Backend  : http://localhost:8081"
echo "  - MySQL    : localhost:3307 (base: smartcampus)"
echo ""
echo "Comptes de démonstration :"
echo "  - Admin      : admin@smartcampus.tn / admin123"
echo "  - Enseignant : prof@smartcampus.tn / prof123"
echo "  - Étudiant   : etudiant@smartcampus.tn / etudiant123"
