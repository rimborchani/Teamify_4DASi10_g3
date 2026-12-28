from django.shortcuts import get_object_or_404, render
from django.views.decorators.http import require_http_methods
from drf_spectacular.utils import extend_schema
from rest_framework.decorators import api_view
from rest_framework.response import Response

from . import criteres as cat
from . import serializers as s
from .clients import ClasseIntrouvable, ServiceIndisponible, etudiants_de_la_classe, lister_cours
from .forms import GenerationGroupesForm
from .models import Generation
from .services import disponibilite, generer

ERREURS_METIER = (ValueError, ClasseIntrouvable, ServiceIndisponible)


# ===== Page du professeur =====

@require_http_methods(["GET", "POST"])
def page_generation(request):
    erreur = etudiants = resultat = dispo = None
    try:
        cours = lister_cours()
    except ServiceIndisponible as e:
        cours, erreur = [], f"{e} Saisissez le nom du cours à la main."

    form = GenerationGroupesForm(request.POST or None, cours=cours)

    if request.method == "POST" and form.is_valid():
        data = form.cleaned_data
        valeur = data["cours"]
        choisi = next((c for c in cours if str(c["id"]) == valeur), None)
        try:
            if request.POST.get("action") == "generer":
                resultat = generer(
                    data["classe"].strip(), choisi["name"] if choisi else valeur,
                    choisi["id"] if choisi else None, form.selection(),
                   3, 4, 6)
            etudiants = etudiants_de_la_classe(data["classe"].strip())
            dispo = disponibilite(etudiants)
        except ERREURS_METIER as e:
            erreur = str(e)

    return render(request, "groups/generation.html", {
        "form": form, "erreur": erreur, "etudiants": etudiants,
        "disponibilite": dispo, "resultat": resultat, "SAISIE": cat.SAISIE})


# ===== API REST =====

def _erreur(exc):
    code = {ClasseIntrouvable: 404, ServiceIndisponible: 503}.get(type(exc), 400)
    return Response({"erreur": str(exc)}, status=code)


@extend_schema(summary="Lancer la génération des équipes", request=s.DemandeGenerationSerializer,
               responses={201: s.ResultatSerializer, 400: s.ErreurSerializer,
                          404: s.ErreurSerializer, 503: s.ErreurSerializer})
@api_view(["POST"])
def generer_groupes(request):
    demande = s.DemandeGenerationSerializer(data=request.data)
    if not demande.is_valid():
        return Response(demande.errors, status=400)
    d = demande.validated_data
    try:
        generation = generer(d["idClasse"], d["cours"], d["idCours"], d["criteres"],
                             d["tailleMin"], d["tailleCible"], d["tailleMax"])
    except ERREURS_METIER as e:
        return _erreur(e)
    return Response(s.ResultatSerializer(generation).data, status=201)


@extend_schema(summary="Consulter un résultat et ses scores",
               responses={200: s.ResultatSerializer, 404: s.ErreurSerializer})
@api_view(["GET"])
def consulter_resultat(request, id):
    return Response(s.ResultatSerializer(get_object_or_404(Generation, pk=id)).data)


@extend_schema(summary="Consulter les équipes proposées et leurs membres",
               responses={200: s.GroupeSerializer(many=True), 404: s.ErreurSerializer})
@api_view(["GET"])
def consulter_groupes(request, id):
    generation = get_object_or_404(Generation, pk=id)
    groupes = generation.groupes.prefetch_related("membres")
    return Response(s.GroupeSerializer(groupes, many=True).data)


@extend_schema(summary="Lister les cours (depuis MS3)",
               responses={200: s.CoursSerializer(many=True), 503: s.ErreurSerializer})
@api_view(["GET"])
def liste_cours(request):
    try:
        return Response(lister_cours())
    except ServiceIndisponible as e:
        return _erreur(e)


@extend_schema(summary="Importer la liste d'une classe (depuis Profiling)",
               responses={200: s.EtudiantSerializer(many=True), 404: s.ErreurSerializer,
                          503: s.ErreurSerializer})
@api_view(["GET"])
def liste_etudiants(request, id_classe):
    try:
        etudiants = etudiants_de_la_classe(id_classe)
    except ERREURS_METIER as e:
        return _erreur(e)
    return Response(s.EtudiantSerializer(etudiants, many=True).data)


@extend_schema(summary="Critères et catégories disponibles",
               responses={200: s.CatalogueSerializer(many=True)})
@api_view(["GET"])
def liste_criteres(request):
    return Response([
        {"critere": cle, "label": info["label"],
         "options": [{"valeur": v, "libelle": l} for v, l in cat.choix(cle) if v]}
        for cle, info in cat.CRITERES.items()])
