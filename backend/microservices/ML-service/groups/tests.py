from unittest.mock import patch

from django.test import TestCase

from . import criteres as cat
from .clients import ClasseIntrouvable, ServiceIndisponible, _normaliser
from .ml.equipes import choisir_equipes


def etudiant(i, complet=False):
    e = {"id": f"id-{i}", "nom": f"Nom{i}", "prenom": f"P{i}", "gpa": 8 + i % 12,
         "competences": [{"nom": ["Python", "web", "networking"][i % 3], "niveau": 3}]}
    if complet:
        e.update(sgpa=3.0, credits=60, assiduite=70 + i % 30, heuresEtude=1 + i % 4,
                 seancesEtude=2, heuresCompetences=2, heuresReseaux=3, niveauAnglais=1 + i % 3,
                 semestre=5, modeApprentissage=["Online", "Offline"][i % 2],
                 interets=["software", "data"])
    return _normaliser(e)


def demande(**plus):
    return {"idClasse": "4DAS10", "cours": "Architecture", "criteres": [
        {"critere": "competences", "choix": cat.TOUTES},
        {"critere": "niveau", "choix": cat.TOUTES}], **plus}


class EquipesTests(TestCase):
    def test_chaque_etudiant_une_seule_fois_et_tailles_respectees(self):
        for n in range(6, 41):
            meilleur, _ = choisir_equipes([[{str(i % 3)}] for i in range(n)], 3, 4, 5)
            membres = sorted(i for g in meilleur["groupes"] for i in g)
            self.assertEqual(membres, list(range(n)))
            self.assertTrue(all(3 <= len(g) <= 5 for g in meilleur["groupes"]))

    def test_impossible(self):
        with self.assertRaises(ValueError):
            choisir_equipes([[set()]] * 7, 6, 6, 6)

    def test_priorite_limite_le_nombre_d_equipes(self):
        vecteurs = [[{"AI/ML"} if i < 5 else set()] for i in range(24)]
        meilleur, _ = choisir_equipes(vecteurs, 3, 4, 6, priorites=[0])
        self.assertEqual(meilleur["nombreGroupes"], 5)
        self.assertTrue(all(any(i < 5 for i in g) for g in meilleur["groupes"]))


@patch("groups.services.etudiants_de_la_classe")
class ApiTests(TestCase):
    def poster(self, corps):
        return self.client.post("/api/ml/generate-groups", corps, content_type="application/json")

    def test_donnees_actuelles_de_profiling(self, liste):
        liste.return_value = [etudiant(i) for i in range(23)]
        r = self.poster(demande())
        self.assertEqual(r.status_code, 201, r.content)
        self.assertIsNone(r.json()["scoreSilhouette"])
        self.assertTrue(any("KMeans non utilisé" in a for a in r.json()["avertissements"]))
        groupes = self.client.get(f"/api/ml/results/{r.json()['id']}/groups").json()
        self.assertEqual(sum(len(g["membres"]) for g in groupes), 23)

    def test_donnees_completes_utilisent_le_modele(self, liste):
        liste.return_value = [etudiant(i, complet=True) for i in range(30)]
        r = self.poster(demande())
        self.assertEqual(r.status_code, 201, r.content)
        groupes = self.client.get(f"/api/ml/results/{r.json()['id']}/groups").json()
        self.assertTrue(all(m["profil"] is not None for g in groupes for m in g["membres"]))

    def test_saisie_manuelle(self, liste):
        liste.return_value = [etudiant(i) for i in range(20)]
        r = self.poster(demande(criteres=[
            {"critere": "competences", "choix": cat.SAISIE, "saisie": "python"},
            {"critere": "niveau", "choix": cat.SAISIE, "saisie": "2,5"}]))
        self.assertEqual(r.status_code, 201, r.content)
        self.assertEqual([c["choix"] for c in r.json()["criteres"]], ["Programming", "≥ 2.5"])

    def test_erreurs(self, liste):
        for exc, code in ((ClasseIntrouvable("x"), 404), (ServiceIndisponible("x"), 503)):
            liste.side_effect = exc
            self.assertEqual(self.poster(demande()).status_code, code)
        self.assertEqual(self.poster(demande(tailleMin=6)).status_code, 400)
        self.assertEqual(self.poster(demande(criteres=[])).status_code, 400)
        self.assertEqual(self.client.get("/api/ml/results/999").status_code, 404)
