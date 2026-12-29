"""Communication synchrone (REST) avec les autres microservices.

Chaque service est appelé par son NOM Eureka, sans adresse en dur : c'est l'équivalent
Python d'un @FeignClient(name = "COURSE-GROUP-SERVICE").
"""
import random
from concurrent.futures import ThreadPoolExecutor
from urllib.parse import quote

import httpx
from django.conf import settings
from py_eureka_client import eureka_client

COURS = "COURSE-GROUP-SERVICE"
PROFILING = "PROFILING-SERVICE"
DELAI = httpx.Timeout(10, connect=2)


class ServiceIndisponible(Exception):
    pass


class ClasseIntrouvable(Exception):
    pass


def _adresses(service):
    """Adresses des instances UP du service, lues dans le registre Eureka."""
    client = eureka_client.get_client()
    if client is None:  # ML lancé sans Eureka : adresses du fichier .env
        return [{COURS: settings.MS3_URL, PROFILING: settings.PROFILING_URL}[service]]
    registre = client.applications
    instances = list(registre.get_application(service).up_instances) if registre else []
    random.shuffle(instances)  # répartition de charge entre plusieurs instances
    return [f"http://{hote}:{i.port.port}" for i in instances
            for hote in dict.fromkeys((i.hostName, i.ipAddr)) if hote]


def _get(service, chemin):
    """GET synchrone : ML attend la réponse. Service arrêté ou absent d'Eureka -> 503."""
    adresses = _adresses(service)
    if not adresses:
        raise ServiceIndisponible(f"{service} n'est pas inscrit dans Eureka.")
    for adresse in adresses:
        try:
            return httpx.get(f"{adresse}{chemin}", timeout=DELAI)
        except httpx.TransportError:
            continue  # instance injoignable : essayer la suivante
    raise ServiceIndisponible(f"{service} ne répond pas.")


def _json(service, reponse):
    try:
        reponse.raise_for_status()
        return reponse.json()
    except (httpx.HTTPError, ValueError) as e:
        raise ServiceIndisponible(f"{service} a renvoyé une réponse invalide.") from e


# ===== COURSE-GROUP-SERVICE =====

def lister_cours():
    return [{**c, "id": str(c["id"]), "name": c.get("nom") or c.get("name") or ""}
            for c in _json(COURS, _get(COURS, "/api/courses"))]


def trouver_classe(reference):
    """Retrouver une classe par son id ou par son nom."""
    ref = reference.strip().lower()
    classes = _json(COURS, _get(COURS, "/api/courses/classes"))
    trouvees = ([c for c in classes if str(c["id"]).lower() == ref]
                or [c for c in classes if c["nom"].strip().lower() == ref])
    if not trouvees:
        raise ClasseIntrouvable(f"Classe « {reference} » introuvable dans {COURS}.")
    if len(trouvees) > 1:
        raise ValueError(f"Plusieurs classes s'appellent « {reference} » : utilisez l'id.")
    return trouvees[0]


# ===== PROFILING-SERVICE =====

def _normaliser(e):
    """Adapter la réponse de Profiling au format interne.

    Profiling stocke un gpa sur 20 ; le modèle a été entraîné sur un CGPA sur 4.
    La conversion linéaire (gpa / 5) est une approximation à valider avec le prof.
    """
    e = dict(e)
    if e.get("cgpa") is None and e.get("gpa") is not None:
        e["cgpa"] = round(float(e["gpa"]) / 5, 2)
    return e


def _etudiant(id_etudiant):
    chemin = f"/api/etudiants/{quote(str(id_etudiant), safe='')}"
    r = _get(PROFILING, chemin)
    if r.status_code in (400, 404):  # inscrit dans la classe mais inconnu de Profiling
        return None
    profil = _json(PROFILING, r)
    profil["competences"] = _json(PROFILING, _get(PROFILING, f"{chemin}/competences"))
    return _normaliser(profil)


def etudiants_de_la_classe(reference):
    """Course donne les ids des étudiants de la classe, Profiling donne leurs profils."""
    classe = trouver_classe(reference)
    ids = classe.get("etudiantIds") or []
    if not ids:
        raise ClasseIntrouvable(f"Aucun étudiant dans la classe « {classe['nom']} ».")
    try:
        with ThreadPoolExecutor(max_workers=8) as pool:
            profils = list(pool.map(_etudiant, ids))
    except ServiceIndisponible as e:
        raise ServiceIndisponible(
            f"Classe « {classe['nom']} » trouvée ({len(ids)} étudiants), "
            f"mais leurs profils sont inaccessibles : {e}") from e
    if not any(profils):
        raise ClasseIntrouvable(f"Aucun des {len(ids)} étudiants de « {classe['nom']} » "
                                f"n'existe dans {PROFILING}.")
    return [p or {"id": i, "nom": f"Inconnu ({i})", "prenom": ""} for i, p in zip(ids, profils)]


# ===== Envoi des groupes à COURSE-GROUP-SERVICE =====

def _post(service, chemin, corps=None):
    adresses = _adresses(service)
    if not adresses:
        raise ServiceIndisponible(f"{service} n'est pas inscrit dans Eureka.")
    for adresse in adresses:
        try:
            r = httpx.post(f"{adresse}{chemin}", json=corps, timeout=DELAI)
        except (httpx.ConnectError, httpx.ConnectTimeout):
            continue  # rien n'a été envoyé : essayer l'adresse suivante
        except httpx.TransportError as e:
            raise ServiceIndisponible(f"{service} n'a pas répondu.") from e
        if r.is_error:
            raise ServiceIndisponible(f"{service} a refusé {chemin} ({r.status_code}) : {r.text[:200]}")
        return r.json()
    raise ServiceIndisponible(f"{service} ne répond pas.")


def envoyer_groupes(generation):
    """Enregistrer les groupes dans Course : projet -> demande soumise -> version (brouillon)."""
    from datetime import date, timedelta

    classe = trouver_classe(generation.id_classe)
    projets = _json(COURS, _get(COURS, "/api/courses/projets"))
    projet = next((p for p in projets if p["classeId"] == classe["id"]), None)
    if projet is None:
        projet = _post(COURS, "/api/courses/projets", {
            "titre": f"Projet {classe['nom']}",
            "dateLimite": (date.today() + timedelta(days=30)).isoformat(),
            "tailleEquipeMin": 3, "tailleEquipeMax": 6, "classeId": classe["id"]})

    demande = _post(COURS, "/api/groups/demandes", {
        "projetId": projet["id"], "demandeur": "ML-SERVICE",
        "parametres": {c["critere"]: c["choix"] for c in generation.criteres}})
    _post(COURS, f"/api/groups/demandes/{demande['id']}/soumettre")

    return _post(COURS, "/api/groups/versions", {
        "demandeId": demande["id"], "source": "ML",
        "indicateursQualite": {"scoreEquilibre": generation.score_equilibre},
        "equipes": [{"nom": f"Groupe {g.numero}",
                     "etudiantIds": [m.id_etudiant for m in g.membres.all()]}
                    for g in generation.groupes.prefetch_related("membres")]})