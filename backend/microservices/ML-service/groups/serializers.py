from rest_framework import serializers

from . import criteres as cat
from .models import Generation, Groupe, Membre


class CritereSerializer(serializers.Serializer):
    critere = serializers.ChoiceField(choices=list(cat.CRITERES))
    choix = serializers.CharField(
        help_text="'__toutes__', une catégorie (voir GET /api/ml/criteria) ou '__saisie__'")
    saisie = serializers.CharField(required=False, allow_blank=True, default="")

    def validate(self, data):
        cle, choisi = data["critere"], data["choix"]
        if choisi not in [v for v, _ in cat.choix(cle) if v]:
            raise serializers.ValidationError({"choix": f"Valeur inconnue pour {cle}."})
        if choisi == cat.SAISIE:
            try:
                cat.normaliser_saisie(cle, data["saisie"])
            except ValueError as e:
                raise serializers.ValidationError({"saisie": str(e)})
        return data


class DemandeGenerationSerializer(serializers.Serializer):
    idClasse = serializers.CharField(max_length=50)
    idCours = serializers.IntegerField(required=False, allow_null=True, default=None)
    cours = serializers.CharField(max_length=150)
    tailleMin = serializers.IntegerField(min_value=2, default=3)
    tailleCible = serializers.IntegerField(min_value=2, default=4)
    tailleMax = serializers.IntegerField(min_value=2, default=5)
    criteres = CritereSerializer(many=True, allow_empty=False)

    def validate(self, data):
        if not data["tailleMin"] <= data["tailleCible"] <= data["tailleMax"]:
            raise serializers.ValidationError("Il faut : tailleMin ≤ tailleCible ≤ tailleMax.")
        return data


class ResultatSerializer(serializers.ModelSerializer):
    idClasse = serializers.CharField(source="id_classe")
    idCours = serializers.IntegerField(source="id_cours", allow_null=True)
    nombreEtudiants = serializers.IntegerField(source="nombre_etudiants")
    nombreGroupes = serializers.IntegerField(source="nombre_groupes")
    scoreEquilibre = serializers.FloatField(source="score_equilibre")
    scoreSilhouette = serializers.FloatField(source="score_silhouette", allow_null=True)

    class Meta:
        model = Generation
        fields = ["id", "idClasse", "idCours", "cours", "nombreEtudiants", "nombreGroupes",
                  "scoreEquilibre", "scoreSilhouette", "criteres", "candidats",
                  "avertissements", "cree_le"]


class MembreSerializer(serializers.ModelSerializer):
    idEtudiant = serializers.CharField(source="id_etudiant")

    class Meta:
        model = Membre
        fields = ["idEtudiant", "nom", "prenom", "categories", "profil"]


class GroupeSerializer(serializers.ModelSerializer):
    numeroGroupe = serializers.IntegerField(source="numero")
    membres = MembreSerializer(many=True)

    class Meta:
        model = Groupe
        fields = ["numeroGroupe", "membres"]


class ErreurSerializer(serializers.Serializer):
    erreur = serializers.CharField()


class CoursSerializer(serializers.Serializer):
    id = serializers.IntegerField()
    code = serializers.CharField()
    name = serializers.CharField()
    description = serializers.CharField(allow_null=True, required=False)
    level = serializers.CharField(allow_null=True, required=False)


class EtudiantSerializer(serializers.Serializer):
    id = serializers.CharField()
    nom = serializers.CharField()
    prenom = serializers.CharField()
    cgpa = serializers.FloatField(required=False, allow_null=True)


class OptionSerializer(serializers.Serializer):
    valeur = serializers.CharField()
    libelle = serializers.CharField()


class CatalogueSerializer(serializers.Serializer):
    critere = serializers.CharField()
    label = serializers.CharField()
    options = OptionSerializer(many=True)
