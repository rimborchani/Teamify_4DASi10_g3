"""Communication avec les autres microservices."""
from urllib.parse import quote

import httpx
from django.conf import settings


class ServiceIndisponible(Exception):
    pass


class ClasseIntrouvable(Exception):
    pass


def lister_cours():
    try:
        r = httpx.get(f"{settings.MS3_URL}/api/courses", timeout=5)
        r.raise_for_status()
        return r.json()
    except (httpx.HTTPError, ValueError) as e:
        raise ServiceIndisponible("Service Cours (MS3) indisponible.") from e


def _normaliser(e):
    """Adapter la réponse de Profiling au format interne.

    Profiling stocke un gpa sur 20 ; le modèle a été entraîné sur un CGPA sur 4.
    La conversion linéaire (gpa / 5) est une approximation à valider avec le prof.
    """
    e = dict(e)
    if e.get("cgpa") is None and e.get("gpa") is not None:
        e["cgpa"] = round(float(e["gpa"]) / 5, 2)
    return e


def etudiants_de_la_classe(id_classe):
    url = f"{settings.PROFILING_URL}/api/classes/{quote(id_classe, safe='')}/etudiants"
    try:
        r = httpx.get(url, timeout=10)
        if r.status_code == 404:
            raise ClasseIntrouvable(
                f"Classe « {id_classe} » introuvable (ou endpoint absent dans Profiling).")
        r.raise_for_status()
        liste = r.json()
    except (httpx.HTTPError, ValueError) as e:
        raise ServiceIndisponible("Service Profiling indisponible.") from e
    if not liste:
        raise ClasseIntrouvable(f"Aucun étudiant dans la classe « {id_classe} ».")
    return [_normaliser(e) for e in liste]
