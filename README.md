# SmartCampus — Système d'Information Universitaire Centralisé

Application web centralisée de gestion académique et pédagogique réalisée dans le cadre du projet **ILSI 4ème année (2026–2027)** à l'**ENSAM Meknès**.

- **Réalisé par :** BENANI Kawtar & AIT-HMED Hajar
- **Encadré par :** Pr. S. Amri (Département Génie Informatique)
- **Gestion de projet :** Agile SCRUM sous Jira (clé `SMAR`) & Git Flow

---

## Sommaire

1. [Architecture & Stack Technique](#architecture--stack-technique)
2. [Fonctionnalités par Rôle](#fonctionnalités-par-rôle)
3. [Lancement Rapide avec Docker (Démo)](#lancement-rapide-avec-docker-démo)
4. [Comptes de Démonstration](#comptes-de-démonstration)
5. [Lancement en Mode Développement Local](#lancement-en-mode-développement-local)
6. [Tests & Intégration Continue (CI/CD)](#tests--intégration-continue-cicd)
7. [Structure du Dépôt & Documentation](#structure-du-dépôt--documentation)

---

## Architecture & Stack Technique

SmartCampus repose sur une architecture 3-tiers découplée :

```text
Frontend (React + MUI + Axios)  ⇄  Backend (Spring Boot + JWT)  ⇄  MySQL 8.0 (Flyway)
       Port 5173 (Nginx)                  Port 8081                   Port 3307 (host)
```

| Couche | Technologies |
| :--- | :--- |
| **Frontend** | React 19, Vite 8, Material UI (MUI), React Router DOM, Axios |
| **Backend** | Java 25, Spring Boot 4.2.0, Spring Security (JWT HMAC-SHA256 + RBAC), Spring Data JPA / Hibernate, OpenPDF 2.0.3 |
| **Base de données** | MySQL 8.0, migrations versionnées Flyway (`V1` à `V7`), validation Hibernate (`ddl-auto=validate`) |
| **DevOps & Qualité** | Docker & Docker Compose, GitHub Actions (`.github/workflows/ci.yml`), JaCoCo |

---

## Fonctionnalités par Rôle

- **Administrateur (`ADMIN`)**
  - Gestion des formations : filières, semestres et modules (code, crédits, volume horaire).
  - Gestion des étudiants : CRUD complet, recherche multi-critères (nom, prénom, matricule, filière) et filtrage.
  - Gestion des enseignants : création de profils et affectation de modules par année universitaire sans doublon.
  - Planification des emplois du temps : gestion des salles (`A1`, `B2`, `AMPHI-1`, etc.) et création de séances avec **détection automatique des conflits** de salle ou d'enseignant (`HTTP 409 Conflict`).
  - Validation officielle des délibérations semestrielles.
- **Enseignant (`ENSEIGNANT`)**
  - Tableau de bord des modules assignés et emploi du temps hebdomadaire.
  - Saisie des notes (Contrôle Continu 40 % / Examen 60 %) avec calcul automatique des moyennes de module et de la moyenne semestrielle pondérée (`ADMIS` si ≥ 10, sinon `RATTRAPAGE`).
- **Étudiant (`ETUDIANT`)**
  - Consultation de la fiche personnelle et de l'emploi du temps de sa filière.
  - Suivi des notes et résultats de délibération.
  - Téléchargement du relevé de notes officiel au format **PDF** (`/api/etudiant/releve-notes/pdf`).

---

## Lancement Rapide avec Docker (Démo)

### Prérequis
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (ou Docker Engine + Docker Compose v2) démarré.

### Option 1 : Via les scripts de démo

**Sous Windows (PowerShell) :**
```powershell
.\scripts\demo-start.ps1
```

**Sous Linux / macOS :**
```bash
chmod +x scripts/*.sh
./scripts/demo-start.sh
```

### Option 2 : Via Docker Compose directement

```bash
docker compose up -d --build
```

Une fois les 3 conteneurs démarrés (`smartcampus-db`, `smartcampus-backend`, `smartcampus-frontend`) :
- **Interface Web (Frontend) :** [http://localhost:5173](http://localhost:5173)
- **API REST (Backend) :** [http://localhost:8081](http://localhost:8081)
- **Base MySQL :** `localhost:3307` (utilisateur `root`, mot de passe `root`, base `smartcampus`)

### Arrêter la démo

```powershell
# Windows
.\scripts\demo-stop.ps1

# Linux / macOS
./scripts/demo-stop.sh

# Ou manuellement (ajouter -v pour réinitialiser complètement la base de données)
docker compose down
```

---

## Comptes de Démonstration

Au premier démarrage du backend, `DataInitializer` crée automatiquement trois comptes de test :

| Rôle | Email | Mot de passe |
| :--- | :--- | :--- |
| **Administrateur** | `admin@smartcampus.tn` | `admin123` |
| **Enseignant** | `prof@smartcampus.tn` | `prof123` |
| **Étudiant** | `etudiant@smartcampus.tn` | `etudiant123` |

---

## Lancement en Mode Développement Local

1. **Démarrer uniquement la base MySQL avec Docker :**
   ```bash
   docker compose up -d db
   ```
2. **Démarrer le Backend (port `8081`) :**
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
   *(Sous Windows : `.\mvnw.cmd spring-boot:run`)*
3. **Démarrer le Frontend (port `5173`) :**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

---

## Tests & Intégration Continue (CI/CD)

Le pipeline GitHub Actions (`.github/workflows/ci.yml`) exécute automatiquement à chaque `push` ou `pull_request` sur `main` et `develop` :

- **Tests Backend (Maven + H2 + JaCoCo) :**
  ```bash
  cd backend
  ./mvnw test
  ```
  *(Couverture JaCoCo mesurée : 81 % global, 94 % sur la couche service.)*
- **Build Frontend (Node 20 + Vite) :**
  ```bash
  cd frontend
  npm install
  npm run build
  ```

---

## Structure du Dépôt & Documentation

```text
smartcampus/
├── .github/workflows/ci.yml   # Pipeline CI/CD GitHub Actions
├── backend/                   # API Spring Boot 4.2.0, Flyway, OpenPDF, Dockerfile
├── frontend/                  # Application React + Vite + MUI, Nginx, Dockerfile
├── scripts/                   # Scripts de démarrage/arrêt Docker pour la démo
├── docs/                      # Rapport final et documentations techniques (PDF)
│   ├── Rapport_Final_SmartCampus.pdf
│   ├── Documentation9_SMAR-20_SMAR-21.pdf
│   ├── Documentation10_SMAR-24.pdf
│   └── Documentation_SMAR-33.pdf
├── docker-compose.yml         # Orchestration db + backend + frontend
└── README.md
```
