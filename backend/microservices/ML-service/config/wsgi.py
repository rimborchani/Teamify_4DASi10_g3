import os

from django.core.wsgi import get_wsgi_application

os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'config.settings')

application = get_wsgi_application()

if os.getenv('EUREKA_REGISTER') == 'true':
    from py_eureka_client import eureka_client

    eureka_client.init(
        eureka_server=os.getenv('EUREKA_URL', 'http://localhost:8761/eureka'),
        app_name='ML-SERVICE',
        instance_host='localhost',
        instance_ip='127.0.0.1',
        instance_port=int(os.getenv('EUREKA_INSTANCE_PORT', '8088')),
    )