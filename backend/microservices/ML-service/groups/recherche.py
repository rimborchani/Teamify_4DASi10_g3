"""Recherche d'une classe pendant la saisie du professeur."""
from difflib import get_close_matches

from drf_spectacular.types import OpenApiTypes
from drf_spectacular.utils import OpenApiParameter, extend_schema
from rest_framework.decorators import api_view
from rest_framework.response import Response

from .clients import COURS, ServiceIndisponible, _get, _json


def rechercher(nom):
    """Dire si la classe existe dans Course, sinon proposer des noms proches."""
    ref = nom.strip().lower()
    classes = _json(COURS, _get(COURS, "/api/courses/classes")) if ref else []
    trouvees = [c for c in classes if c["nom"].strip().lower() == ref]
    if trouvees:
        c = trouvees[0]
        return {"existe": True, "nom": c["nom"].strip(), "annee": c["anneeUniversitaire"],
                "nombreEtudiants": len(c.get("etudiantIds") or []),
                "doublon": len(trouvees) > 1, "suggestions": []}

    noms = {c["nom"].strip().lower(): c["nom"].strip() for c in classes}
    proches = [n for n in sorted(noms) if ref in n]
    proches += [n for n in get_close_matches(ref, noms, n=5, cutoff=0.6) if n not in proches]
    return {"existe": False, "suggestions": [noms[n] for n in proches[:5]]}


@extend_schema(summary="Vérifier qu'une classe existe (depuis COURSE-GROUP-SERVICE)",
               parameters=[OpenApiParameter("nom", OpenApiTypes.STR, required=True)],
               responses={200: OpenApiTypes.OBJECT, 503: OpenApiTypes.OBJECT})
@api_view(["GET"])
def rechercher_classe(request):
    try:
        return Response(rechercher(request.query_params.get("nom", "")))
    except ServiceIndisponible as e:
        return Response({"erreur": str(e)}, status=503)