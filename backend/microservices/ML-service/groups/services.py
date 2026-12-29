"""Logique commune à la page du professeur et à l'API REST."""
from django.db import transaction

from . import criteres as cat
from .clients import ServiceIndisponible, envoyer_groupes, etudiants_de_la_classe
from .evenements import publier_groupes_generes
from .ml.clustering import predire_profils, variables_manquantes
from .ml.equipes import choisir_equipes
from .models import Generation, Groupe, Membre


def disponibilite(etudiants):
    """Pour chaque critère : nombre d'étudiants dont l'information existe."""
    return [{"critere": cle, "label": c["label"],
             "renseignes": sum(bool(cat.valeurs_etudiant(cle, e)) for e in etudiants),
             "total": len(etudiants)}
            for cle, c in cat.CRITERES.items()]


def generer(id_classe, cours, id_cours, selection, taille_min, taille_cible, taille_max):
    """selection : liste de dicts {critere, choix, saisie}."""
    etudiants = etudiants_de_la_classe(id_classe)

    dimensions, priorites, retenus, avertissements = [], [], [], []
    for item in selection:
        cle, choisi, saisie = item["critere"], item["choix"], item.get("saisie", "")
        if choisi == cat.IGNORER:
            continue
        info = cat.CRITERES[cle]
        valeurs = [cat.valeurs_etudiant(cle, e) for e in etudiants]
        renseignes = sum(map(bool, valeurs))
        if not renseignes:
            avertissements.append(f"{info['label']} : aucune donnée dans Profiling, critère ignoré.")
            continue
        if renseignes < len(etudiants):
            avertissements.append(f"{info['label']} : renseigné pour {renseignes}/{len(etudiants)} étudiants.")

        libelle = choisi
        if choisi == cat.SAISIE:
            seuil = cat.normaliser_saisie(cle, saisie)
            if info["type"] == "num":
                libelle = f"≥ {seuil:g}"
                valeurs = [{libelle} if e.get(info["champ"]) not in (None, "")
                           and float(e[info["champ"]]) >= seuil else set() for e in etudiants]
            else:
                libelle = seuil
                valeurs = [v & {seuil} for v in valeurs]
        elif choisi != cat.TOUTES:
            valeurs = [v & {choisi} for v in valeurs]

        if choisi != cat.TOUTES:
            if not any(valeurs):
                avertissements.append(f"{info['label']} : aucun étudiant « {libelle} ».")
                continue
            priorites.append(len(dimensions))
        dimensions.append(valeurs)
        retenus.append({"critere": cle, "label": info["label"],
                        "choix": "Toutes les catégories" if choisi == cat.TOUTES else libelle})

    if not dimensions:
        raise ValueError("Aucun critère exploitable : " + " ".join(avertissements))

    profils, silhouette = predire_profils(etudiants)
    if profils is None:
        manquantes = variables_manquantes(etudiants)
        avertissements.append("Profil KMeans non utilisé, données insuffisantes dans Profiling : "
                              + ", ".join(manquantes) + ".")
    else:
        dimensions.append([{f"Profil {p}"} for p in profils])

    vecteurs = [[d[i] for d in dimensions] for i in range(len(etudiants))]
    meilleur, candidats = choisir_equipes(vecteurs, taille_min, taille_cible, taille_max, priorites)
    if meilleur["couverturePriorites"] < 1:
        avertissements.append("Pas assez d'étudiants prioritaires pour en placer un dans chaque équipe.")

    with transaction.atomic():
        generation = Generation.objects.create(
            id_classe=id_classe, id_cours=id_cours, cours=cours, criteres=retenus,
            candidats=candidats, avertissements=avertissements,
            nombre_etudiants=len(etudiants), nombre_groupes=meilleur["nombreGroupes"],
            score_equilibre=meilleur["scoreEquilibre"], score_silhouette=silhouette)
        for numero, indices in enumerate(meilleur["groupes"], start=1):
            groupe = Groupe.objects.create(generation=generation, numero=numero)
            Membre.objects.bulk_create([
                Membre(groupe=groupe,
                       id_etudiant=str(etudiants[i]["id"]),
                       nom=etudiants[i].get("nom") or "",
                       prenom=etudiants[i].get("prenom") or "",
                       categories={r["critere"]: sorted(cat.valeurs_etudiant(r["critere"], etudiants[i]))
                                   for r in retenus},
                       profil=None if profils is None else profils[i])
                for i in indices])

    # Communication synchrone : envoyer les groupes à Course
    try:
        version = envoyer_groupes(generation)
        print(f"Groupes envoyés à Course : version {version['numeroVersion']}")
    except ServiceIndisponible as e:
        generation.avertissements.append(f"Groupes non envoyés à Course : {e}")
        generation.save(update_fields=["avertissements"])

    # Communication asynchrone : publier l'événement dans RabbitMQ
    publier_groupes_generes(generation)
    return generation