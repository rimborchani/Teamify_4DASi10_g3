"""Choix du nombre d'équipes et répartition équilibrée des étudiants.

Il n'existe pas d'historique « classe -> nombre d'équipes » : ce nombre ne peut donc pas
être appris. Il est calculé en testant chaque nombre compatible avec les tailles demandées.
"""
import math
import random


def nombres_possibles(n, taille_min, taille_max):
    return list(range(math.ceil(n / taille_max), n // taille_min + 1))


def _erreur(groupes, tailles, vecteurs, totaux, n):
    """Écart moyen (0 = parfait) entre la composition réelle et la composition idéale."""
    if not totaux:
        return 0.0
    somme = 0.0
    for d, total_critere in enumerate(totaux):
        ecart = 0.0
        for categorie, total in total_critere.items():
            for membres, taille in zip(groupes, tailles):
                reel = sum(categorie in vecteurs[i][d] for i in membres)
                ecart += abs(reel - total * taille / n)
        somme += ecart / (2 * max(sum(total_critere.values()), 1))
    return somme / len(totaux)


def repartir(vecteurs, k, essais=3000, graine=42):
    """vecteurs[i][d] = ensemble des catégories de l'étudiant i pour la dimension d."""
    n = len(vecteurs)
    alea = random.Random(graine)
    nb_dim = len(vecteurs[0])
    totaux = []
    for d in range(nb_dim):
        compte = {}
        for v in vecteurs:
            for categorie in v[d]:
                compte[categorie] = compte.get(categorie, 0) + 1
        totaux.append(compte)

    # Départ : étudiants triés par catégories puis distribués à tour de rôle
    ordre = sorted(range(n), key=lambda i: [sorted(c) for c in vecteurs[i]])
    groupes = [ordre[g::k] for g in range(k)]
    tailles = [len(g) for g in groupes]
    erreur = _erreur(groupes, tailles, vecteurs, totaux, n)

    # Amélioration par échanges entre deux équipes
    for _ in range(essais if k > 1 else 0):
        a, b = alea.sample(range(k), 2)
        i, j = alea.randrange(tailles[a]), alea.randrange(tailles[b])
        groupes[a][i], groupes[b][j] = groupes[b][j], groupes[a][i]
        nouvelle = _erreur(groupes, tailles, vecteurs, totaux, n)
        if nouvelle < erreur:
            erreur = nouvelle
        else:
            groupes[a][i], groupes[b][j] = groupes[b][j], groupes[a][i]

    return groupes, round(1 - erreur, 3)


def choisir_equipes(vecteurs, taille_min, taille_cible, taille_max, priorites=()):
    """priorites : indices des dimensions « Priorité : X » (chaque équipe doit en avoir un).

    Classement des candidats : 1) équipes couvertes par les priorités,
    2) proximité de la taille cible, 3) équilibre.
    """
    n = len(vecteurs)
    candidats = nombres_possibles(n, taille_min, taille_max)
    if not candidats:
        raise ValueError(f"Impossible de répartir {n} étudiants en équipes de "
                         f"{taille_min} à {taille_max} membres.")
    essais = []
    for k in candidats:
        groupes, score = repartir(vecteurs, k)
        couverture = 1.0
        if priorites:
            couverture = sum(
                any(vecteurs[i][d] for i in g) for d in priorites for g in groupes
            ) / (len(priorites) * k)
        essais.append({"nombreGroupes": k, "tailleMoyenne": round(n / k, 2),
                       "couverturePriorites": round(couverture, 3),
                       "scoreEquilibre": score, "groupes": groupes})

    meilleur = max(essais, key=lambda e: (e["couverturePriorites"],
                                          -abs(e["tailleMoyenne"] - taille_cible),
                                          e["scoreEquilibre"]))
    return meilleur, [{c: v for c, v in e.items() if c != "groupes"} for e in essais]