# Analytics Service

Microservice d'analytique de la plateforme Teamify : participation, performance et avancement des projets.
Python 3.11 · FastAPI · SQLAlchemy · SQLite.

## Installation (Windows PowerShell)

```powershell
cd backend\microservices\analytics-service
python -m venv .venv
.\.venv\Scripts\python -m pip install -r requirements.txt
```

## Configuration

Le fichier `.env` (copie de `.env.example`) définit le port, la base SQLite, les origines CORS et les données de démo.

| Variable | Défaut | Rôle |
|---|---|---|
| `PORT` | `8086` | Port du service |
| `DATABASE_URL` | `sqlite:///./analytics.db` | Fichier SQLite (créé automatiquement) |
| `CORS_ORIGINS` | `http://localhost:5173` | Frontend React autorisé |
| `SEED_DEMO_DATA` | `true` | Remplit une base vide avec des données de démonstration |

## Lancer

```powershell
.\.venv\Scripts\python run.py
# ou : .\.venv\Scripts\python -m uvicorn app.main:app --reload --port 8086
```

Swagger : http://127.0.0.1:8086/docs

## Endpoints

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/analytics/dashboard` | Tableau de bord général |
| GET | `/api/analytics/students/{student_id}` | Statistiques d'un étudiant |
| GET | `/api/analytics/teams/{group_id}` | Statistiques d'une équipe |
| GET | `/api/analytics/participation` | Analyse de la participation |
| GET | `/api/analytics/performance` | Indicateurs de performance |
| GET | `/api/analytics/projects` | Avancement des projets |
| POST | `/api/analytics/events` | Réception d'un événement (idempotent sur `source` + `event_id`) |
| GET | `/health` | État du service |

Les identifiants `student_id` et `group_id` viennent des autres microservices : ce service ne gère ni les étudiants ni les équipes.

## Tables SQLite

`analytics_events`, `student_analytics`, `group_analytics`, `group_comparisons` (voir `app/models.py`).

> Si vous avez déjà un `analytics.db` avec une ancienne structure, supprimez-le : `create_all` crée les tables
> manquantes mais ne modifie pas les colonnes d'une table existante.

## Structure

```
analytics-service/
├── app/
│   ├── config.py      # lecture du .env
│   ├── database.py    # connexion SQLite
│   ├── models.py      # tables
│   ├── schemas.py     # réponses de l'API
│   ├── routes.py      # endpoints
│   ├── seed.py        # données de démonstration
│   └── main.py        # application FastAPI (CORS, démarrage)
├── run.py
├── requirements.txt
├── .env / .env.example
└── README.md
```
