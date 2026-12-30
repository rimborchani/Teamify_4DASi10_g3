from contextlib import asynccontextmanager
from app import messaging
from fastapi import APIRouter, FastAPI
from fastapi.responses import RedirectResponse

from app import models  # noqa: F401  (déclare les tables)
from app.core import eureka
from app.core.config import settings
from app.core.database import Base, engine
from app.routers import comparisons, dashboard, events, groups, students

PREFIX = settings.api_prefix


@asynccontextmanager
async def lifespan(_: FastAPI):
    Base.metadata.create_all(engine)
    messaging.demarrer()
    await eureka.register()
    yield
    await eureka.unregister()


app = FastAPI(
    title="Teamify - MS7 Analytics",
    description="Collecte et analyse l'activité des étudiants et des groupes de la plateforme Teamify.",
    version="1.0.0",
    docs_url=f"{PREFIX}/docs",
    redoc_url=f"{PREFIX}/redoc",
    openapi_url=f"{PREFIX}/openapi.json",
    openapi_tags=[
        {"name": "Événements", "description": "Données reçues des autres microservices"},
        {"name": "Étudiants", "description": "StudentAnalytics"},
        {"name": "Groupes", "description": "GroupAnalytics"},
        {"name": "Comparaisons", "description": "GroupComparison"},
        {"name": "Tableau de bord et rapports", "description": "Indicateurs et synthèses"},
        {"name": "Santé", "description": "État du service (utilisé par Eureka)"},
    ],
    lifespan=lifespan,
)

api = APIRouter(prefix=PREFIX)
for module in (events, students, groups, comparisons, dashboard):
    api.include_router(module.router)


@api.get("/health", tags=["Santé"], summary="Vérifier l'état du service")
def health():
    return {"status": "UP"}

@api.get("/affectations")
def affectations_recues():
    from sqlalchemy.orm import Session
    with Session(engine) as db:
        return db.query(messaging.AffectationRecue).all()

app.include_router(api)


@app.get("/", include_in_schema=False)
def root():
    return RedirectResponse(f"{PREFIX}/docs")
