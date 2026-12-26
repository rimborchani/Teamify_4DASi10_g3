"""Configuration lue depuis le fichier .env (voir .env.example)."""
import os

from dotenv import load_dotenv

load_dotenv()


class Settings:
    app_name: str = os.getenv("APP_NAME", "Analytics Service")
    port: int = int(os.getenv("PORT", "8086"))
    database_url: str = os.getenv("DATABASE_URL", "sqlite:///./analytics.db")
    cors_origins: list[str] = [o.strip() for o in os.getenv("CORS_ORIGINS", "http://localhost:5173").split(",") if o.strip()]
    seed_demo_data: bool = os.getenv("SEED_DEMO_DATA", "false").lower() == "true"


settings = Settings()
