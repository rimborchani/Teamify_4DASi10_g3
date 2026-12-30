from django.contrib import admin
from django.urls import path, include
from drf_spectacular.views import SpectacularAPIView, SpectacularSwaggerView

from groups import views
from groups.recherche import rechercher_classe

urlpatterns = [
    path("admin/", admin.site.urls),

    path("", include("groups.urls")),

    path("api/ml/generate-groups", views.generer_groupes),
    path("api/ml/results/<int:id>", views.consulter_resultat),
    path("api/ml/results/<int:id>/groups", views.consulter_groupes),
    path("api/ml/courses", views.liste_cours),
    path("api/ml/criteria", views.liste_criteres),
    path("api/ml/classes/search", rechercher_classe),
    path("api/ml/classes/<str:id_classe>/students", views.liste_etudiants),

    path("api/schema/", SpectacularAPIView.as_view(), name="schema"),
    path("api/docs/", SpectacularSwaggerView.as_view(url_name="schema")),
]