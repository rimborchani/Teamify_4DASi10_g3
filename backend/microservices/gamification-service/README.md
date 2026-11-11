# Gamification Service — MS6

## 1. Description
Microservice de **gamification** de la plateforme Teamify : encourager la participation, l'entraide et l'engagement des étudiants grâce à des points, des badges, des niveaux, des récompenses individuelles et collectives, et des classements.

> État actuel : **CRUD `Avatar`** implémenté et documenté avec **Swagger UI**. Les autres fonctionnalités métier (points, badges, classements...) ne sont **pas encore implémentées**.

## 2. Technology Stack
- **Programming Language:** Java 17
- **Framework:** Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Validation, Actuator), Springdoc OpenAPI 2.6.0 (Swagger UI)
- **Database:** MySQL 8
- **Other Tools:** Maven, MySQL Connector/J

Non encore intégrés (prochaines séances) : Eureka Client, Spring Cloud Config Client, OpenFeign, RabbitMQ, Docker.

## 3. Project Structure
```text
gamification-service/
├── src/
│   ├── main/
│   │   ├── java/com/reboistn/gamification/
│   │   │   ├── GamificationApplication.java
│   │   │   ├── config/       OpenApiConfig.java
│   │   │   ├── controller/   HelloController.java, AvatarController.java
│   │   │   ├── dto/          HelloResponse.java, AvatarRequest.java, AvatarResponse.java, ErrorResponse.java
│   │   │   ├── entity/       Avatar.java
│   │   │   ├── exception/    AvatarNotFoundException.java, GlobalExceptionHandler.java
│   │   │   ├── repository/   AvatarRepository.java
│   │   │   └── service/      HelloService.java, AvatarService.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/reboistn/gamification/controller/
│           ├── HelloControllerTest.java
│           └── AvatarControllerTest.java
├── sql/
│   └── create-database.sql
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## 4. Installation and Setup
### Prerequisites
- Java 17 (ou plus récent)
- Maven 3.9+
- MySQL 8 en cours d'exécution

### Installation
```bash
cd backend/microservices/gamification-service

# Créer la base et l'utilisateur MySQL (remplacer CHANGE_ME dans le script avant)
mysql -u root -p < sql/create-database.sql

# Définir le mot de passe dans l'environnement (ne jamais l'écrire dans un fichier versionné)
export MYSQL_PASSWORD='votre_mot_de_passe'

# Compiler et tester
mvn clean verify
```

Sous Windows (PowerShell) : `$env:MYSQL_PASSWORD='votre_mot_de_passe'`

### Run the Service
```bash
mvn spring-boot:run
```

Le service écoute par défaut sur le port **8083**.

**Swagger UI** : http://localhost:8083/swagger-ui/index.html (OpenAPI JSON : http://localhost:8083/v3/api-docs)

## 5. Configuration
Variables d'environnement lues par `application.yml` (voir `.env.example`) :

| Variable | Défaut | Description |
|---|---|---|
| `MYSQL_HOST` | `localhost` | Hôte MySQL |
| `MYSQL_PORT` | `3306` | Port MySQL |
| `MYSQL_DATABASE` | `gamification_db` | Nom de la base |
| `MYSQL_USER` | `gamification_user` | Utilisateur MySQL |
| `MYSQL_PASSWORD` | *(vide)* | Mot de passe MySQL — **obligatoire en pratique** |
| `SERVER_PORT` | `8083` | Port HTTP du service |

Valeurs à fournir pour l'intégration (non inventées) : URL du Eureka Server, URL du Config Server, paramètres RabbitMQ et Keycloak.

Le port `8083` est une valeur provisoire : à confirmer avec l'équipe d'infrastructure.

## 6. API Endpoints
| Method | Endpoint | Description |
|---|---|---|
| POST | /avatars | Ajouter un avatar (201) |
| GET | /avatars | Lister les avatars (200) |
| GET | /avatars/{id} | Afficher un avatar par ID (200 / 404) |
| PUT | /avatars/{id} | Modifier un avatar (200 / 400 / 404) |
| DELETE | /avatars/{id} | Supprimer un avatar (204 / 404) |
| GET | /hello | Vérification du service (HTTP 200, JSON, sans authentification) |
| GET | /actuator/health | État du service et de la connexion MySQL |

Exemple de corps JSON pour `POST /avatars` et `PUT /avatars/{id}` :
```json
{
  "nom": "Renard curieux",
  "imageUrl": "https://exemple.com/avatars/renard.png",
  "categorie": "Animaux",
  "actif": true
}
```
`nom` est obligatoire (max 100 caractères). `actif` vaut `true` par défaut à la création.

Exemple de réponse `GET /hello` :
```json
{
  "service": "gamification-service",
  "status": "UP",
  "message": "Hello from ReboisTN!"
}
```

Le préfixe de routage côté API Gateway n'est pas encore défini (`/api/...`) : à aligner avec l'équipe Gateway.

## 7. Database
- **Database Type:** MySQL
- **Database Name:** `gamification_db`
- **Main Entities/Tables:** `avatar` (id, nom, image_url, categorie, actif) — créée automatiquement par Hibernate (`ddl-auto: update`) ; autres entités à définir (points, badges, niveaux, récompenses, classements)

Aucune relation JPA avec les bases des autres microservices.

## 8. Team Responsibilities
- **Developer(s):** Rim Borchani (MS6 — Gamification)
- **Main Responsibilities:** attribution de points selon les actions, gestion des badges et récompenses, suivi des achievements individuels et collectifs, classements, valorisation de l'entraide, suivi des performances de gamification.

## 9. Testing
```bash
mvn clean verify
```
Le test `HelloControllerTest` vérifie `GET /hello`. Le test `AvatarControllerTest` vérifie les 5 endpoints du CRUD Avatar (codes 200/201/204/400/404).

Vérification manuelle : ouvrir Swagger UI (http://localhost:8083/swagger-ui/index.html), ou `GET http://localhost:8083/actuator/health`.

**État de vérification :** la compilation et les tests n'ont pas été exécutés dans l'environnement de génération (Maven et Maven Central inaccessibles). Ils doivent être lancés localement.

## 10. Notes
- Avec `ddl-auto: update`, Hibernate se connecte à MySQL au démarrage pour créer la table `avatar` : **MySQL doit être lancé** et les identifiants (`MYSQL_USER` / `MYSQL_PASSWORD`) corrects.
- Aucun secret n'est versionné : les identifiants viennent uniquement de l'environnement.
- Responsabilités du microservice : à compléter selon le cahier des charges (le champ était resté vide dans le sujet).
