import os

import py_eureka_client.eureka_client as eureka_client
from django.core.management import execute_from_command_line

os.environ.setdefault("DJANGO_SETTINGS_MODULE", "config.settings")

if __name__ == "__main__":
    print("Starting ML Django Service...")

    eureka_client.init(
    eureka_server="http://localhost:8765/eureka",
    app_name="ML-SERVICE",
    instance_host="localhost",
    instance_ip="127.0.0.1",
    instance_port=8087
)

    print("ML-SERVICE registered in Eureka!")

    try:
        execute_from_command_line([
            "manage.py",
            "runserver",
            "0.0.0.0:8087",
            "--noreload"
        ])
    finally:
        eureka_client.stop()