from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    service_name: str = "analytics-service"
    service_port: int = 8087
    instance_host: str = "localhost"
    eureka_enabled: bool = True
    eureka_server: str = "http://localhost:8761/eureka"
    database_url: str = "sqlite:///./analytics.db"
    # Préfixe commun : la Gateway transmet /analytics/** tel quel
    api_prefix: str = "/analytics"


settings = Settings()
