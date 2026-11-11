# Microservice SkillExchange

## 1. Description
Ce microservice gère l'échange de compétences entre étudiants. Un étudiant publie une demande (ce qu'il veut apprendre et ce qu'il propose en échange), le système l'apparie avec un autre étudiant, ils planifient une session d'échange (en ligne ou en présentiel), puis chacun passe un quiz à la fin de la session.

Il résout le problème de la mise en relation entre étudiants qui ont des compétences complémentaires, et il vérifie que l'apprentissage a bien eu lieu grâce au quiz. Quand un quiz est validé, la progression est envoyée au microservice de profilage (`/api/profiles/**`).

## 2. Technologies utilisées
- **Langage :** Java
- **Framework :** Spring Boot (Spring Web, Spring Data JPA)
- **Base de données :** MySQL (`skillexchange_db`)
- **Autres outils :** Maven, springdoc-openapi (Swagger), Eureka (découverte de services), API Gateway (`lb://SKILLEXCHANGE`), RabbitMQ (événements asynchrones entre microservices)

## 3. Structure du projet
```text
skillexchange/
├── src/
│   ├── main/
│   │   ├── java/.../skillexchange/
│   │   │   ├── controller/     # Les endpoints REST
│   │   │   ├── service/        # La logique métier
│   │   │   ├── repository/     # L'accès à la base de données
│   │   │   ├── entity/         # DemandeCompetence, Appariement, SessionEchange, Quiz, QuestionQuiz
│   │   │   ├── enums/          # StatutDemande, StatutAppariement, ModeSession, StatutSession, StatutQuiz
│   │   │   └── dto/            # Objets envoyés et reçus par l'API
│   │   └── resources/
│   │       └── application.properties
│   └── test/                   # Tests unitaires et d'intégration
├── pom.xml
├── .env.example
└── README.md
```

## 4. Installation et lancement
### Prérequis
- JDK 17 ou plus
- Maven 3.8+
- MySQL 8+
- Serveur Eureka et API Gateway démarrés (pour l'accès via `lb://SKILLEXCHANGE`)

### Installation
```bash
# Récupérer le projet
git clone <url-du-depot>
cd skillexchange

# Créer la base de données
mysql -u root -p -e "CREATE DATABASE skillexchange_db;"

# Télécharger les dépendances
mvn clean install
```

### Lancer le service
```bash
mvn spring-boot:run
```
Le service démarre sur `http://localhost:8086`.

## 5. Configuration
Variables à définir (voir `.env.example`) :

| Variable | Rôle | Exemple |
|---|---|---|
| `SERVER_PORT` | Port du service | `8086` |
| `DB_URL` | Adresse de la base | `jdbc:mysql://localhost:3306/skillexchange_db` |
| `DB_USERNAME` | Utilisateur MySQL | `root` |
| `DB_PASSWORD` | Mot de passe MySQL | *(à ne jamais publier)* |
| `EUREKA_URL` | Adresse du serveur Eureka | `http://localhost:8761/eureka` |

Exemple de `.env.example` :
```text
SERVER_PORT=8086
DB_URL=jdbc:mysql://localhost:3306/skillexchange_db
DB_USERNAME=root
DB_PASSWORD=changeme
EUREKA_URL=http://localhost:8761/eureka
```
Ne jamais publier de vrais mots de passe, clés d'API ou secrets.

## 6. Endpoints de l'API
Documentation Swagger (après lancement du service) :
- Interface : <http://localhost:8086/swagger-ui/index.html>
- Description JSON : <http://localhost:8086/v3/api-docs>

Dépendance Maven nécessaire :
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.5</version>
</dependency>
```

### Demandes de compétence
| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/skills/demandes | Créer une demande (statut `OUVERTE`) |
| GET | /api/skills/demandes | Lister toutes les demandes |
| GET | /api/skills/demandes/{id} | Récupérer une demande |
| GET | /api/skills/demandes/etudiant/{idEtudiant} | Lister les demandes d'un étudiant |
| PUT | /api/skills/demandes/{id} | Modifier une demande |
| PATCH | /api/skills/demandes/{id}/annuler | Annuler une demande (`ANNULEE`) |
| DELETE | /api/skills/demandes/{id} | Supprimer une demande |

### Appariements
| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/skills/appariements | Apparier deux demandes (statut `PROPOSE`) |
| GET | /api/skills/appariements | Lister les appariements |
| GET | /api/skills/appariements/{id} | Récupérer un appariement |
| PATCH | /api/skills/appariements/{id}/confirmer | Confirmer (`CONFIRME`) |
| PATCH | /api/skills/appariements/{id}/refuser | Refuser (`REFUSE`) |

### Sessions d'échange
| Méthode | Endpoint | Description |
|---|---|---|
| POST | /api/skills/sessions | Planifier une session pour un appariement confirmé |
| GET | /api/skills/sessions | Lister les sessions |
| GET | /api/skills/sessions/{id} | Récupérer une session |
| PATCH | /api/skills/sessions/{id}/terminer | Terminer la session et générer les quiz des deux étudiants |
| PATCH | /api/skills/sessions/{id}/annuler | Annuler la session (`ANNULEE`) |

### Quiz
| Méthode | Endpoint | Description |
|---|---|---|
| GET | /api/skills/quiz/{id} | Récupérer un quiz |
| GET | /api/skills/quiz/etudiant/{idEtudiant} | Lister les quiz d'un étudiant |
| GET | /api/skills/quiz/{id}/questions | Lister les questions d'un quiz |
| POST | /api/skills/quiz/{id}/soumettre | Envoyer les réponses, calculer le score et mettre à jour le statut |

### Codes de réponse
| Code | Signification |
|---|---|
| 200 | Succès |
| 201 | Ressource créée |
| 204 | Suppression réussie |
| 400 | Données invalides |
| 404 | Ressource introuvable |

### Exemple
`POST /api/skills/demandes`
```json
{
  "idEtudiant": 12,
  "competenceProposee": "Java",
  "competenceRecherchee": "Photoshop",
  "niveauPropose": 3
}
```

## 7. Base de données
- **Type de base :** MySQL
- **Nom de la base :** `skillexchange_db`
- **Entités / tables principales :**

| Entité | Rôle |
|---|---|
| `DemandeCompetence` | Compétence recherchée et compétence proposée par un étudiant |
| `Appariement` | Association de deux demandes, avec un score de compatibilité |
| `SessionEchange` | Rencontre planifiée (date, mode, lien de réunion, statut) |
| `Quiz` | Test d'un étudiant après une session (score, score minimum, statut) |
| `QuestionQuiz` | Question d'un quiz (énoncé, options, index de la bonne réponse) |

- **Relations :** 2 demandes forment 1 appariement ; 1 appariement planifie 0 à plusieurs sessions ; 1 session génère 0 à 2 quiz ; 1 quiz contient 1 à plusieurs questions.
- **Énumérations :** `StatutDemande` (OUVERTE, APPARIEE, CLOTUREE, ANNULEE), `StatutAppariement` (PROPOSE, CONFIRME, REFUSE), `ModeSession` (EN_LIGNE, PRESENTIEL), `StatutSession` (PROGRAMMEE, TERMINEE, ANNULEE), `StatutQuiz` (A_PASSER, VALIDE, ECHOUE).

## 8. Responsabilités de l'équipe
- **Développeur(s) :** *(à compléter avec les noms)*
- **Responsabilités principales :** *(à compléter, par exemple : entités et base de données, logique des appariements, sessions, quiz, documentation Swagger)*

## 9. Tests
```bash
mvn test
```
Les tests vérifient les règles métier (changements de statut, calcul du score du quiz) et les endpoints. Les tests d'API peuvent aussi être faits à la main depuis Swagger UI ou Postman.

## 10. Notes
- Le service est accessible via l'API Gateway avec le préfixe `/api/skills/**` (`lb://SKILLEXCHANGE`).
- Il s'enregistre auprès d'Eureka, donc Eureka doit être lancé avant lui.
- Quand une session est déclarée terminée, un quiz est créé pour chacun des deux étudiants. Si le `score` est supérieur ou égal à `scoreMinimum`, le quiz passe à `VALIDE`, sinon à `ECHOUE`.
- Quand un quiz est `VALIDE`, la progression est envoyée au microservice de profilage (MS1, `/api/profiles/**`) pour être ajoutée à la compétence.
- Les événements asynchrones entre microservices (par exemple `applicationSubmited`) passent par RabbitMQ.
