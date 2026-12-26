import os
from django.apps import AppConfig


class GroupsConfig(AppConfig):
    name = 'groups'

    def ready(self):
        # Éviter une double inscription avec le rechargement automatique Django
        if os.environ.get("RUN_MAIN") == "true":
            from py_eureka_client import eureka_client

            eureka_client.init(
                eureka_server="http://localhost:8765/eureka",
                app_name="ML-SERVICE",
                instance_host="localhost",
                instance_ip="127.0.0.1",
                instance_port=8087
            )

            print("ML-SERVICE enregistré auprès de Eureka")