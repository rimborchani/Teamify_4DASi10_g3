# ML-SERVICE (Teamify)

Propose le nombre d'équipes d'une classe et leur composition.

## Installation
```bash
python -m venv venv
venv\Scripts\activate          # Linux/macOS : source venv/bin/activate
pip install -r requirements.txt
```
Créez la base PostgreSQL `ml_db`, copiez `.env.example` en `.env`, puis :
```bash
python manage.py migrate
python manage.py test groups   # l'utilisateur PostgreSQL doit pouvoir créer une base
python run_django.py           # avec Eureka ; sinon : python manage.py runserver 8087
```
- Page professeur : http://localhost:8087/generation/
- Swagger : http://localhost:8087/api/docs/

Sans les autres services : `python outils/simulateur_services.py` (classe `4DAS10`).

## Endpoints
| Méthode | Chemin | Rôle |
|---|---|---|
| GET | /api/ml/criteria | Critères et catégories |
| GET | /api/ml/courses | Cours (depuis MS3) |
| GET | /api/ml/classes/{idClasse}/students | Liste de classe (depuis Profiling) |
| POST | /api/ml/generate-groups | Générer et enregistrer les équipes |
| GET | /api/ml/results/{id} | Résultat et scores |
| GET | /api/ml/results/{id}/groups | Équipes et membres |

Exemple de corps pour la génération :
```json
{"idClasse": "4DAS10", "idCours": 1, "cours": "Architecture microservices",
 "tailleMin": 3, "tailleCible": 4, "tailleMax": 5,
 "criteres": [{"critere": "competences", "choix": "__toutes__"},
              {"critere": "niveau", "choix": "__saisie__", "saisie": "3"}]}
```

## Comment le nombre d'équipes est déterminé
Il n'y a pas d'historique « classe → nombre d'équipes », donc pas d'apprentissage supervisé
de ce nombre. Chaque nombre compatible avec les tailles est testé, puis classé par :
1. part des équipes contenant la catégorie prioritaire ;
2. proximité avec la taille souhaitée ;
3. équilibre des catégories entre équipes (1 = parfait).

Le KMeans entraîné sur Colab ajoute un critère d'équilibre (le profil) quand les données suffisent.

## Stack technique
Python, Django, Django REST Framework, drf-spectacular, scikit-learn, PostgreSQL, Eureka.

## Structure
```text
config/   réglages et routes
groups/   formulaire, API, modèles, ML
outils/   simulateur des services voisins
```

## Configuration
Variables : voir `.env.example`. Ne commitez jamais `.env`.

## Base de données
PostgreSQL `ml_db` : générations, groupes, membres.

## Équipe
- Développeur(s) :
- Responsabilités :
