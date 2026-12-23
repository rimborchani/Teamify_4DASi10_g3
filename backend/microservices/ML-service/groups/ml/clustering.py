
import numpy as np
import joblib
import pandas as pd

from pathlib import Path

from groups.ml.preprocessing import prepare_dataset


# Chemin des modèles entraînés sur Google Colab
MODEL_DIR = Path(__file__).resolve().parent / "models"

SCALER_PATH = MODEL_DIR / "scaler.pkl"
PCA_PATH = MODEL_DIR / "pca8.pkl"
KMEANS_PATH = MODEL_DIR / "kmeans_final.pkl"

# Taille cible d'une équipe
TAILLE_CIBLE_EQUIPE = 6


def charger_modeles():
    """Charger les modèles pré-entraînés depuis Colab."""

    fichiers = [
        SCALER_PATH,
        PCA_PATH,
        KMEANS_PATH
    ]

    for fichier in fichiers:
        if not fichier.exists():
            raise FileNotFoundError(
                f"Modèle introuvable : {fichier}"
            )

    scaler = joblib.load(SCALER_PATH)
    pca = joblib.load(PCA_PATH)
    kmeans = joblib.load(KMEANS_PATH)

    return scaler, pca, kmeans

def entrainer_clustering(df_input=None):
    """Appliquer les modèles pré-entraînés aux étudiants."""
    df, X, meta = prepare_dataset(df_input)

    scaler, pca, kmeans = charger_modeles()

    X_scaled = X.copy()
    num_cols = meta["num_cols"]
    X_scaled[num_cols] = scaler.transform(X[num_cols])

    X_pca = pca.transform(X_scaled)
    df["profil"] = kmeans.predict(X_pca)

    return {
        "df": df,
        "X_pca": X_pca,
        "pca": pca,
        "kmeans": kmeans,
        "scaler": scaler
    }


def determiner_nombre_groupes(nombre_etudiants):
    """Calculer automatiquement le nombre d'équipes."""

    if nombre_etudiants <= 0:
        raise ValueError(
            "Aucun étudiant à répartir."
        )

    return (
        nombre_etudiants + TAILLE_CIBLE_EQUIPE - 1
    ) // TAILLE_CIBLE_EQUIPE


def generer_repartition(df):
    """
    Répartir les étudiants en équilibrant :
    - les profils détectés par KMeans ;
    - le nombre d'étudiants par équipe ;
    - les niveaux académiques.
    """

    nombre_etudiants = len(df)

    nombre_groupes = determiner_nombre_groupes(
        nombre_etudiants
    )

    cgpa_col = "What is your current CGPA?"

    resultat = df.copy()
    resultat["groupe"] = -1

    effectifs = [0] * nombre_groupes

    profils_equipes = [
        {} for _ in range(nombre_groupes)
    ]

    # Traiter les profils les moins nombreux en premier
    profils = (
        resultat["profil"]
        .value_counts()
        .sort_values()
        .index
    )

    for profil in profils:

        etudiants = resultat[
            resultat["profil"] == profil
        ].sort_values(
            cgpa_col,
            ascending=True
        )

        # Distribuer chaque étudiant dans l'équipe
        # ayant le moins d'étudiants de son profil,
        # puis le moins d'étudiants au total.
        for index, row in etudiants.iterrows():

            groupe = min(
                range(nombre_groupes),
                key=lambda g: (
                    profils_equipes[g].get(profil, 0),
                    effectifs[g],
                    g
                )
            )

            resultat.loc[index, "groupe"] = groupe

            effectifs[groupe] += 1

            profils_equipes[groupe][profil] = (
                profils_equipes[groupe].get(profil, 0) + 1
            )

    # Vérifier que tous les étudiants sont affectés
    if (resultat["groupe"] == -1).any():
        raise ValueError(
            "Certains étudiants n'ont pas été affectés."
        )

    return resultat

def generer_groupes_ml(df_input=None):
    resultat_ml = entrainer_clustering(df_input)

    df_groupes = generer_repartition(resultat_ml["df"])

    return {
        "etudiants": df_groupes,
        "nombre_groupes": int(df_groupes["groupe"].nunique()),
        "pca": resultat_ml["pca"],
        "kmeans": resultat_ml["kmeans"],
        "scaler": resultat_ml["scaler"]
    }
