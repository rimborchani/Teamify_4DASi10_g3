
import pandas as pd
import joblib

from pathlib import Path


BASE_DIR = Path(__file__).resolve().parent
DATASET_PATH = BASE_DIR.parents[1] / "Students_Performance_data_set.xlsx"
META_PATH = BASE_DIR / "models" / "meta.pkl"


DROP_COLS = [
    "Program",
    "Age",
    "University Admission year",
    "H.S.C passing year",
    "What is your monthly family income?",
    "What is your relationship status?",
    "With whom you are living with?",
    "Do you have any health issues?",
    "Do you have any physical disabilities?",
    "Do you use University transportation?",
    "Do you use smart phone?",
    "Do you have personal Computer?",
]

YES_NO_COLS = [
    "Do you have meritorious scholarship ?",
    "Did you ever fall in probation?",
    "Did you ever got suspension?",
    "Do you attend in teacher consultancy for any kind of academical problems?",
    "Are you engaged with any co-curriculum activities?",
]


def charger_meta():
    if not META_PATH.exists():
        raise FileNotFoundError(f"Fichier introuvable : {META_PATH}")

    return joblib.load(META_PATH)


def load_dataset():
    if not DATASET_PATH.exists():
        raise FileNotFoundError(f"Dataset introuvable : {DATASET_PATH}")

    df = pd.read_excel(DATASET_PATH)

    if df.empty:
        raise ValueError("Le dataset est vide.")

    return df


def categorie_competence(value):
    t = str(value).split(",")[0].strip().lower()

    if any(x in t for x in [
        "no skill", "no skills", "nothing", "none",
        "haven't started yet", "not yet", "not any"
    ]):
        return "No skill"

    if "cyber" in t or "security" in t:
        return "Cybersecurity"

    if "artificial" in t or "machine learning" in t:
        return "AI/ML"

    if "web" in t or "frontend" in t:
        return "Web"

    if "network" in t:
        return "Networking"

    if any(x in t for x in [
        "program", "python", "software", "app dev"
    ]):
        return "Programming"

    if any(x in t for x in [
        "graphic", "photo", "video", "content"
    ]):
        return "Design/Media"

    if any(x in t for x in [
        "data", "database", "system analysis", "market"
    ]):
        return "Data/Analysis"

    return "Other"


def categorie_interet(value):
    t = str(value).strip().lower()

    if "cyber" in t or "syber" in t or "security" in t:
        return "Cybersecurity"

    if "data" in t:
        return "Data Science"

    if "machine" in t or "artificial" in t:
        return "AI/ML"

    if "web" in t:
        return "Web"

    if "network" in t:
        return "Networking"

    if "ui/ux" in t:
        return "UI/UX"

    if "hardware" in t:
        return "Hardware"

    if any(x in t for x in ["software", "program", "game"]):
        return "Software"

    return "Other"


def clean_dataset(df, meta):
    df = df.copy()
    df.columns = df.columns.str.strip()

    df.drop(
        columns=[c for c in DROP_COLS if c in df.columns],
        inplace=True
    )

    num_cols = meta["num_cols"]

    required = num_cols + [
        "Current Semester",
        "What are the skills do you have ?",
        "What is you interested area?",
        "What is your preferable learning mode?",
    ]

    missing = [c for c in required if c not in df.columns]

    if missing:
        raise ValueError(f"Colonnes manquantes : {missing}")

    # Conversion numérique
    for col in num_cols + ["Current Semester"]:
        df[col] = pd.to_numeric(df[col], errors="coerce")

    # Traitement des notes
    cgpa = "What is your current CGPA?"
    sgpa = "What was your previous SGPA?"
    semester = "Current Semester"

    mediane_cgpa = meta["mediane_cgpa"]
    mediane_sgpa = meta["mediane_sgpa"]

    no_grades = (df[cgpa] == 0) & (df[semester] == 1)
    df["has_grades"] = (~no_grades).astype(int)

    df.loc[no_grades, cgpa] = mediane_cgpa

    error = (df[cgpa] == 0) & (df[semester] > 1)
    df.loc[error, cgpa] = df.loc[error, sgpa]

    df[sgpa] = df[sgpa].replace(0, pd.NA)
    df[sgpa] = df[sgpa].fillna(mediane_sgpa)

    # Présence
    attendance = "Average attendance on class"
    df[attendance] = df[attendance].replace("94-98", 96)
    df[attendance] = pd.to_numeric(df[attendance], errors="coerce")

    # Compétences
    skill_col = "What are the skills do you have ?"
    df[skill_col] = (
        df[skill_col]
        .fillna("none")
        .apply(categorie_competence)
    )

    # Centres d'intérêt
    interest_col = "What is you interested area?"
    df[interest_col] = (
        df[interest_col]
        .fillna("Unknown")
        .apply(categorie_interet)
    )

    # Valeurs aberrantes : limitation IQR
    outlier_cols = [
        "How many hour do you study daily?",
        "How many times do you seat for study in a day?",
        "How many hour do you spent daily on your skill development?",
        "How many hour do you spent daily in social media?",
    ]

    for col in outlier_cols:
        if col in df.columns:
            q1 = df[col].quantile(0.25)
            q3 = df[col].quantile(0.75)
            iqr = q3 - q1

            lower = max(q1 - 1.5 * iqr, 0)
            upper = q3 + 1.5 * iqr

            df[col] = df[col].clip(lower=lower, upper=upper)

    # Encodage du mode d'apprentissage
    learning_col = "What is your preferable learning mode?"

    df[learning_col] = (
        df[learning_col]
        .astype(str)
        .str.strip()
        .str.lower()
        .map({"offline": 0, "online": 1})
    )

    # Imputation des variables numériques
    for col in num_cols:
        df[col] = pd.to_numeric(df[col], errors="coerce")

        if col == cgpa:
            median = mediane_cgpa
        elif col == sgpa:
            median = mediane_sgpa
        else:
            median = df[col].median()

        if pd.isna(median):
            median = 0

        df[col] = df[col].fillna(median)

    df[learning_col] = df[learning_col].fillna(0)

    return df

def prepare_dataset(df_input=None):
    meta = charger_meta()

    if df_input is None:
        df = load_dataset()
    else:
        df = df_input.copy()

    df = clean_dataset(df, meta)

    skill_col = "What are the skills do you have ?"
    interest_col = "What is you interested area?"

    df_encoded = pd.get_dummies(
        df,
        columns=[skill_col, interest_col],
        prefix=["skill", "interest"],
        dtype=int
    )

    feature_columns = meta["feature_columns"]
    X = df_encoded.reindex(columns=feature_columns, fill_value=0).copy()

    if list(X.columns) != feature_columns:
        raise ValueError("Les colonnes ne correspondent pas au modèle Colab.")

    return df_encoded, X, meta