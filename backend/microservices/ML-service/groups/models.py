from django.db import models


class Generation(models.Model):
    id_classe = models.CharField(max_length=50, db_index=True)
    id_cours = models.CharField(max_length=50, null=True, blank=True)
    cours = models.CharField(max_length=150)
    criteres = models.JSONField()
    candidats = models.JSONField()
    avertissements = models.JSONField(default=list)
    nombre_etudiants = models.PositiveIntegerField()
    nombre_groupes = models.PositiveIntegerField()
    score_equilibre = models.FloatField()
    score_silhouette = models.FloatField(null=True, blank=True)
    cree_le = models.DateTimeField(auto_now_add=True)


class Groupe(models.Model):
    generation = models.ForeignKey(Generation, on_delete=models.CASCADE, related_name="groupes")
    numero = models.PositiveIntegerField()

    class Meta:
        ordering = ["numero"]


class Membre(models.Model):
    groupe = models.ForeignKey(Groupe, on_delete=models.CASCADE, related_name="membres")
    id_etudiant = models.CharField(max_length=64)  # UUID de PROFILING-SERVICE
    nom = models.CharField(max_length=150, blank=True)
    prenom = models.CharField(max_length=150, blank=True)
    categories = models.JSONField(default=dict)
    profil = models.IntegerField(null=True, blank=True)
