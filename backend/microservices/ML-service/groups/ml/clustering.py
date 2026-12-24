"""Application des modèles pré-entraînés sur Google Colab (scaler, ACP, KMeans)."""
from functools import lru_cache
from pathlib import Path

import joblib
import pandas as pd
from sklearn.metrics import silhouette_score

from .preprocessing import prepare_dataset

MODEL_DIR = Path(__file__).resolve().parent / "models"

# Clé JSON Profiling -> colonne du dataset
CHAMPS_MODELE = {
    "cgpa": "What is your current CGPA?",
    "sgpa": "What was your previous SGPA?",
    "credits": "How many Credit did you have completed?",
    "assiduite": "Average attendance on class",
    "heuresEtude": "How many hour do you study daily?",
    "seancesEtude": "How many times do you seat for study in a day?",
    "heuresCompetences": "How many hour do you spent daily on your skill development?",
    "heuresReseaux": "How many hour do you spent daily in social media?",
    "niveauAnglais": "Status of your English language proficiency",
    "semestre": "Current Semester",
    "modeApprentissage": "What is your preferable learning mode?",
    "competences": "What are the skills do you have ?",
    "interets": "What is you interested area?",
}

# Part minimale d'étudiants renseignés, pour chaque variable, pour faire confiance au profil
COUVERTURE_MIN = 0.8


@lru_cache(maxsize=1)
def charger_modeles():
    return tuple(joblib.load(MODEL_DIR / nom)
                 for nom in ("scaler.pkl", "pca8.pkl", "kmeans_final.pkl"))


def _texte(valeur):
    if isinstance(valeur, list):
        noms = [v.get("nom", "") if isinstance(v, dict) else str(v) for v in valeur]
        return ", ".join(n for n in noms if n) or None
    return None if valeur == "" else valeur


def variables_manquantes(etudiants):
    n = len(etudiants)
    return [champ for champ in CHAMPS_MODELE
            if sum(_texte(e.get(champ)) is not None for e in etudiants) < COUVERTURE_MIN * n]


def predire_profils(etudiants):
    """Retourne (profils, silhouette), ou (None, None) si les données sont insuffisantes.

    Imputer presque toutes les variables donnerait des profils sans signification.
    """
    if variables_manquantes(etudiants):
        return None, None

    df = pd.DataFrame([{colonne: _texte(e.get(champ)) for champ, colonne in CHAMPS_MODELE.items()}
                       for e in etudiants])
    # Compétences : la 1re compétence déclarée est retenue, comme dans le notebook
    _, X, meta = prepare_dataset(df)

    scaler, pca, kmeans = charger_modeles()
    X_scaled = X.astype(float)
    X_scaled[meta["num_cols"]] = scaler.transform(X[meta["num_cols"]])
    X_pca = pca.transform(X_scaled)
    profils = kmeans.predict(X_pca)

    silhouette = None
    if 1 < len(set(profils)) < len(profils):
        silhouette = round(float(silhouette_score(X_pca, profils)), 3)
    return [int(p) for p in profils], silhouette
