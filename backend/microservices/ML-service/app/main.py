from contextlib import asynccontextmanager

from fastapi import FastAPI
from py_eureka_client.eureka_client import EurekaClient


@asynccontextmanager
async def lifespan(app: FastAPI):

    eureka_client = EurekaClient(
   eureka_server="http://localhost:9761/eureka",
    app_name="ML-SERVICE",
    instance_port=8084,
    instance_host="127.0.0.1",
    health_check_url="http://localhost:8084/health",
    status_page_url="http://localhost:8084/info"
)

    await eureka_client.start()

    print("ML Service enregistré auprès de Eureka")

    yield

    # Arrêt du client Eureka
    await eureka_client.stop()


app = FastAPI(
    title="Teamify ML Service",
    description="Machine Learning Microservice",
    version="1.0.0",
    lifespan=lifespan
)


@app.get("/")
def home():
    return {
        "message": "Teamify ML Service is running"
    }


@app.get("/health")
def health():
    return {
        "status": "UP"
    }
@app.get("/info")
def info():
    return {
        "name": "ML-SERVICE",
        "version": "1.0.0"
    }