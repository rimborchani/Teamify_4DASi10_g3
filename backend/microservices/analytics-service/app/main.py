from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import RedirectResponse

from .config import settings
from .database import Base, SessionLocal, engine
from .routes import router
from .seed import seed_if_empty


@asynccontextmanager
async def lifespan(_: FastAPI):
    Base.metadata.create_all(engine)  # crée les tables manquantes
    if settings.seed_demo_data:
        with SessionLocal() as db:
            seed_if_empty(db)
    yield


app = FastAPI(
    title=settings.app_name,
    version="0.1.0",
    description="Microservice d'analytique : participation, performance et avancement des projets.",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(router)


@app.get("/health", summary="Health")
def health():
    return {"status": "ok", "service": settings.app_name}


@app.get("/", include_in_schema=False)
def root():
    return RedirectResponse("/docs")
