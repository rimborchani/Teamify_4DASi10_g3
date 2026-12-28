"""Catalogue des critères : une seule source pour le formulaire, l'API et l'algorithme.

champ   : clé attendue dans le JSON d'un étudiant renvoyé par PROFILING-SERVICE
colonne : colonne du dataset utilisée à l'entraînement (notebook Colab)
"""
from .ml.preprocessing import categorie_competence, categorie_interet

IGNORER = ""
TOUTES = "__toutes__"
SAISIE = "__saisie__"

NON_RENSEIGNE = "Non renseigné"


def _num(label, champ, colonne, tranches):
    """tranches : liste (libellé, borne basse incluse), de la plus haute à la plus basse."""
    return {"label": label, "type": "num", "champ": champ, "colonne": colonne,
            "tranches": tranches}


def _cat(label, champ, colonne, categories):
    return {"label": label, "type": "cat", "champ": champ, "colonne": colonne,
            "categories": categories}


CRITERES = {
    "niveau": _num("Niveau académique (CGPA sur 4)", "cgpa", "What is your current CGPA?",
                   [("Excellent (3,5 et plus)", 3.5), ("Bon (3,0 à 3,49)", 3.0),
                    ("Moyen (2,5 à 2,99)", 2.5), ("Fragile (moins de 2,5)", 0)]),
    "sgpa": _num("Moyenne précédente (SGPA sur 4)", "sgpa", "What was your previous SGPA?",
                 [("Excellent (3,5 et plus)", 3.5), ("Bon (3,0 à 3,49)", 3.0),
                  ("Moyen (2,5 à 2,99)", 2.5), ("Fragile (moins de 2,5)", 0)]),
    "competences": _cat("Compétences", "competences", "What are the skills do you have ?",
                        ["Programming", "Web", "AI/ML", "Data/Analysis", "Networking",
                         "Cybersecurity", "Design/Media", "Other", "No skill"]),
    "interets": _cat("Centres d'intérêt", "interets", "What is you interested area?",
                     ["Software", "Web", "AI/ML", "Data Science", "Networking",
                      "Cybersecurity", "UI/UX", "Hardware", "Other"]),
    "apprentissage": _cat("Mode d'apprentissage", "modeApprentissage",
                          "What is your preferable learning mode?", ["Online", "Offline"]),
    "assiduite": _num("Assiduité (%)", "assiduite", "Average attendance on class",
                      [("Forte (90 et plus)", 90), ("Moyenne (75 à 89)", 75),
                       ("Faible (moins de 75)", 0)]),
    "etude": _num("Heures d'étude par jour", "heuresEtude", "How many hour do you study daily?",
                  [("4 h et plus", 4), ("2 à 3 h", 2), ("Moins de 2 h", 0)]),
    "anglais": _num("Niveau d'anglais (1 à 3)", "niveauAnglais",
                    "Status of your English language proficiency",
                    [("Avancé", 3), ("Intermédiaire", 2), ("Basique", 0)]),
}


def choix(cle):
    c = CRITERES[cle]
    valeurs = c["categories"] if c["type"] == "cat" else [t[0] for t in c["tranches"]]
    return ([(IGNORER, "— Ne pas utiliser —"), (TOUTES, "Toutes les catégories (équilibrer)")]
            + [(v, f"Priorité : {v}") for v in valeurs]
            + [(SAISIE, "Saisir manuellement…")])


def normaliser_saisie(cle, saisie):
    """Valider une saisie manuelle. Retourne un seuil (num) ou une catégorie (cat)."""
    c = CRITERES[cle]
    texte = (saisie or "").strip()
    if not texte:
        raise ValueError(f"{c['label']} : saisissez une valeur.")
    if c["type"] == "num":
        try:
            return float(texte.replace(",", "."))
        except ValueError:
            raise ValueError(f"{c['label']} : saisissez un nombre (seuil minimal).")
    for categorie in c["categories"]:
        if categorie.lower() == texte.lower():
            return categorie
    if cle == "competences":
        resultat = categorie_competence(texte)
    elif cle == "interets":
        resultat = categorie_interet(texte)
    else:
        resultat = "Other"
    if resultat == "Other":
        raise ValueError(f"{c['label']} : « {texte} » ne correspond à aucune catégorie connue "
                         f"({', '.join(c['categories'])}).")
    return resultat


def valeurs_etudiant(cle, etudiant):
    """Catégories d'un étudiant pour un critère (ensemble vide si l'information manque)."""
    c = CRITERES[cle]
    brut = etudiant.get(c["champ"])
    if brut is None or brut == "" or brut == []:
        return set()
    if c["type"] == "num":
        for libelle, borne in c["tranches"]:
            if float(brut) >= borne:
                return {libelle}
        return set()
    elements = brut if isinstance(brut, list) else [brut]
    noms = [e.get("nom", "") if isinstance(e, dict) else str(e) for e in elements]
    if cle == "competences":
        return {categorie_competence(n) for n in noms if n.strip()}
    if cle == "interets":
        return {categorie_interet(n) for n in noms if n.strip()}
    return {n.strip().capitalize() for n in noms if n.strip()}
