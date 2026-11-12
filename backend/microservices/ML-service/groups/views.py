import httpx
from django.conf import settings
from drf_spectacular.types import OpenApiTypes
from drf_spectacular.utils import extend_schema
from rest_framework import serializers
from rest_framework.decorators import api_view
from rest_framework.response import Response


class DemandeGenerationSerializer(serializers.Serializer):
    idClasse = serializers.IntegerField()
    nombreGroupes = serializers.IntegerField(min_value=1)
    poidsMoyenne = serializers.FloatField(min_value=0, max_value=1)
    poidsCompetences = serializers.FloatField(min_value=0, max_value=1)
    poidsInterets = serializers.FloatField(min_value=0, max_value=1)
    poidsStylesApprentissage = serializers.FloatField(min_value=0, max_value=1)

    def validate(self, data):
        total = (data['poidsMoyenne'] + data['poidsCompetences']
                 + data['poidsInterets'] + data['poidsStylesApprentissage'])
        if abs(total - 1) > 0.01:
            raise serializers.ValidationError('La somme des poids doit faire 1 (100 %).')
        return data


# Donnees FICTIVES pour tester Swagger. A remplacer par le vrai calcul et la base.
RESULTAT_FICTIF = {
    'id': 1,
    'statut': 'TERMINE',
    'scoreSilhouette': 0.62,
    'scoreEquilibre': 0.88,
}

GROUPES_FICTIFS = [
    {'numeroGroupe': 1, 'moyenneGroupe': 13.2, 'couvertureCompetences': 0.9,
     'membres': [{'idEtudiant': 17}, {'idEtudiant': 42}]},
    {'numeroGroupe': 2, 'moyenneGroupe': 13.1, 'couvertureCompetences': 0.85,
     'membres': [{'idEtudiant': 8}, {'idEtudiant': 23}]},
]


@extend_schema(
    summary='Lancer la generation des groupes',
    request=DemandeGenerationSerializer,
    responses={201: OpenApiTypes.OBJECT, 400: OpenApiTypes.OBJECT, 503: OpenApiTypes.OBJECT},
)
@api_view(['POST'])
def generer_groupes(request):
    serializer = DemandeGenerationSerializer(data=request.data)
    if not serializer.is_valid():
        return Response(serializer.errors, status=400)
    return Response(RESULTAT_FICTIF, status=201)


@extend_schema(
    summary='Consulter un resultat et ses scores',
    responses={200: OpenApiTypes.OBJECT, 404: OpenApiTypes.OBJECT},
)
@api_view(['GET'])
def consulter_resultat(request, id):
    if id != RESULTAT_FICTIF['id']:
        return Response({'erreur': 'Resultat introuvable'}, status=404)
    return Response(RESULTAT_FICTIF)


@extend_schema(
    summary='Consulter les groupes proposes et leurs membres',
    responses={200: OpenApiTypes.OBJECT, 404: OpenApiTypes.OBJECT},
)
@api_view(['GET'])
def consulter_groupes(request, id):
    if id != RESULTAT_FICTIF['id']:
        return Response({'erreur': 'Resultat introuvable'}, status=404)
    return Response(GROUPES_FICTIFS)


@extend_schema(
    summary='Liste des cours lus chez MS3',
    responses={200: OpenApiTypes.OBJECT, 503: OpenApiTypes.OBJECT},
)
@api_view(['GET'])
def liste_cours(request):
    try:
        reponse = httpx.get(f'{settings.MS3_URL}/api/courses', timeout=5)
        reponse.raise_for_status()
    except httpx.HTTPError:
        return Response({'erreur': 'MS3 indisponible'}, status=503)
    return Response(reponse.json())