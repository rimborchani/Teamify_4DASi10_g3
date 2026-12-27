# analytics-service (MS7) - Teamify

FastAPI + SQLite. Port **8087**, inscrit dans Eureka (8761) sous le nom `analytics-service`.

## Installation (Windows, dans ce dossier)

    python -m venv .venv
    .venv\Scripts\activate
    pip install -r requirements.txt
    python run.py

Démarrer **Eureka d'abord**, puis ce service, puis la Gateway.

- Swagger direct : http://localhost:8087/analytics/docs
- Swagger via la Gateway : http://localhost:8090/analytics/docs
- Eureka : http://localhost:8761 (chercher ANALYTICS-SERVICE)

## Route à ajouter dans la Gateway

Dans `application.yml` de `api-gateway`, ajouter l'élément à la liste `routes` existante
(ne pas créer une deuxième clé `spring:`).

    spring:
      cloud:
        gateway:
          routes:
            - id: analytics-service
              uri: lb://ANALYTICS-SERVICE
              predicates:
                - Path=/analytics/**

Avec les versions récentes de Spring Cloud Gateway (4.3 et plus), la clé est
`spring.cloud.gateway.server.webflux.routes` (ou `server.webmvc` pour la version MVC).
Suivre la forme déjà utilisée par les autres routes. Pas de `StripPrefix`.

Format `application.properties` (remplacer N par le prochain numéro libre) :

    spring.cloud.gateway.routes[N].id=analytics-service
    spring.cloud.gateway.routes[N].uri=lb://ANALYTICS-SERVICE
    spring.cloud.gateway.routes[N].predicates[0]=Path=/analytics/**

## Structure

    app/
      main.py      application et Swagger
      core/        configuration, base de données, Eureka
      models/      les 4 classes du diagramme (tables)
      schemas/     formats JSON des requêtes et réponses
      services/    calculs et traitement des événements
      routers/     endpoints REST
    tests/         test du scénario complet

## Essai rapide (Swagger, POST /analytics/events)

    {"eventId":"e1","eventType":"CONTRIBUTION_ADDED","sourceService":"test","studentId":1,"groupId":10}

Puis GET /analytics/dashboard.

## Tests

    pip install -r requirements-dev.txt
    python -m pytest

## Choix à valider avec le groupe

- Les noms des types d'événements (`app/schemas/event.py`).
- `balanceScore` = 100 x (1 - écart-type / moyenne) des contributions du groupe.
- GPA sur 20.
