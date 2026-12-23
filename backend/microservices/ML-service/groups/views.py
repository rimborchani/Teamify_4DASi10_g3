
import httpx
import pandas as pd

from django.conf import settings
from django.shortcuts import render
from django.views.decorators.http import require_http_methods

from drf_spectacular.types import OpenApiTypes
from drf_spectacular.utils import extend_schema

from rest_framework import serializers
from rest_framework.decorators import api_view
from rest_framework.response import Response

from .forms import GenerationGroupesForm
from .ml.clustering import generer_groupes_ml


# =====================================================
# PAGE DJANGO : GENERATION DES GROUPES
# =====================================================

@require_http_methods(["GET", "POST"])
def page_generation(request):

    resultat = None
    erreur = None

    if request.method == "POST":

        form = GenerationGroupesForm(request.POST, request.FILES)

        if form.is_valid():

            try:
                # 1. Lire le fichier Excel
                fichier = form.cleaned_data["fichier"]
                df = pd.read_excel(fichier)

                # 2. Récupérer les critères sélectionnés
                criteres_selectionnes = form.cleaned_data["criteres"]

                # 3. Vérifier que le fichier contient des étudiants
                if df.empty:
                    raise ValueError("Le fichier Excel ne contient aucun étudiant.")

                # 4. Générer les groupes avec le modèle ML
                # Pour le moment, le modèle utilise encore toutes ses caractéristiques.
                resultat_ml = generer_groupes_ml(df)

                groupes = resultat_ml["etudiants"]

                # 5. Préparer le résultat
                resultat = {
                    "cours": form.cleaned_data["cours"],
                    "classe": form.cleaned_data["classe"],
                    "nombre_etudiants": len(groupes),
                    "nombre_groupes": resultat_ml["nombre_groupes"],
                    "criteres": criteres_selectionnes,

                    "groupes": [
                        {
                            "numero": int(numero),
                            "membres": groupe.to_dict(orient="records")
                        }
                        for numero, groupe in groupes.groupby("groupe")
                    ]
                }

            except Exception as e:
                erreur = str(e)

    else:
        form = GenerationGroupesForm()

    return render(
        request,
        "groups/generation.html",
        {
            "form": form,
            "resultat": resultat,
            "erreur": erreur,
        }
    )


# =====================================================
# SERIALIZER API REST
# =====================================================

class DemandeGenerationSerializer(serializers.Serializer):

    idClasse = serializers.IntegerField()

    nombreGroupes = serializers.IntegerField(min_value=1)

    poidsMoyenne = serializers.FloatField(min_value=0, max_value=1)

    poidsCompetences = serializers.FloatField(min_value=0, max_value=1)

    poidsInterets = serializers.FloatField(min_value=0, max_value=1)

    poidsStylesApprentissage = serializers.FloatField(min_value=0, max_value=1)

    def validate(self, data):

        total = (
            data["poidsMoyenne"]
            + data["poidsCompetences"]
            + data["poidsInterets"]
            + data["poidsStylesApprentissage"]
        )

        if abs(total - 1) > 0.01:
            raise serializers.ValidationError(
                "La somme des poids doit faire 1 (100 %)."
            )

        return data


# =====================================================
# DONNEES FICTIVES POUR LES API
# A remplacer par la base de données ultérieurement
# =====================================================

RESULTAT_FICTIF = {
    "id": 1,
    "statut": "TERMINE",
    "scoreSilhouette": 0.62,
    "scoreEquilibre": 0.88,
}


GROUPES_FICTIFS = [
    {
        "numeroGroupe": 1,
        "moyenneGroupe": 13.2,
        "couvertureCompetences": 0.9,
        "membres": [
            {"idEtudiant": 17},
            {"idEtudiant": 42}
        ],
    },
    {
        "numeroGroupe": 2,
        "moyenneGroupe": 13.1,
        "couvertureCompetences": 0.85,
        "membres": [
            {"idEtudiant": 8},
            {"idEtudiant": 23}
        ],
    },
]


# =====================================================
# API : GENERER LES GROUPES
# =====================================================

@extend_schema(
    summary="Lancer la generation des groupes",
    request=DemandeGenerationSerializer,
    responses={
        201: OpenApiTypes.OBJECT,
        400: OpenApiTypes.OBJECT
    },
)
@api_view(["POST"])
def generer_groupes(request):

    serializer = DemandeGenerationSerializer(data=request.data)

    if not serializer.is_valid():
        return Response(serializer.errors, status=400)

    return Response(RESULTAT_FICTIF, status=201)


# =====================================================
# API : CONSULTER UN RESULTAT
# =====================================================

@extend_schema(
    summary="Consulter un resultat et ses scores",
    responses={
        200: OpenApiTypes.OBJECT,
        404: OpenApiTypes.OBJECT
    },
)
@api_view(["GET"])
def consulter_resultat(request, id):

    if id != RESULTAT_FICTIF["id"]:
        return Response(
            {"erreur": "Resultat introuvable"},
            status=404
        )

    return Response(RESULTAT_FICTIF)


# =====================================================
# API : CONSULTER LES GROUPES
# =====================================================

@extend_schema(
    summary="Consulter les groupes proposes et leurs membres",
    responses={
        200: OpenApiTypes.OBJECT,
        404: OpenApiTypes.OBJECT
    },
)
@api_view(["GET"])
def consulter_groupes(request, id):

    if id != RESULTAT_FICTIF["id"]:
        return Response(
            {"erreur": "Resultat introuvable"},
            status=404
        )

    return Response(GROUPES_FICTIFS)


# =====================================================
# API : LISTE DES COURS DEPUIS MS3
# =====================================================

@extend_schema(
    responses={
        200: OpenApiTypes.OBJECT,
        503: OpenApiTypes.OBJECT
    },
)
@api_view(["GET"])
def liste_cours(request):

    try:
        reponse = httpx.get(
            f"{settings.MS3_URL}/api/courses",
            timeout=5
        )

        reponse.raise_for_status()

    except httpx.HTTPError:
        return Response(
            {"erreur": "MS3 indisponible"},
            status=503
        )

    return Response(reponse.json())
