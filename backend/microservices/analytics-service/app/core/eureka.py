"""Inscription du microservice auprès du serveur Eureka."""
import logging

import py_eureka_client.eureka_client as eureka_client

from app.core.config import settings

logger = logging.getLogger("uvicorn.error")


async def register() -> None:
    if not settings.eureka_enabled:
        return
    base = f"http://{settings.instance_host}:{settings.service_port}"
    try:
        await eureka_client.init_async(
            eureka_server=settings.eureka_server,
            app_name=settings.service_name,
            instance_host=settings.instance_host,
            instance_port=settings.service_port,
            home_page_url=f"{base}{settings.api_prefix}/docs",
            status_page_url=f"{base}{settings.api_prefix}/health",
            health_check_url=f"{base}{settings.api_prefix}/health",
        )
        logger.info("Inscription Eureka demandée : %s", settings.eureka_server)
    except Exception as error:  # le service reste utilisable sans Eureka
        logger.warning("Eureka indisponible : %s", error)


async def unregister() -> None:
    if not settings.eureka_enabled:
        return
    try:
        await eureka_client.stop_async()
    except Exception as error:
        logger.warning("Désinscription Eureka impossible : %s", error)
