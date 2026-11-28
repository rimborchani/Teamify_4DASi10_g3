from django.contrib import admin
from django.urls import path
from drf_spectacular.views import SpectacularAPIView, SpectacularSwaggerView

from groups import views

urlpatterns = [
    path('admin/', admin.site.urls),

    # API du microservice ML
    path('api/ml/generate-groups', views.generer_groupes),
    path('api/ml/results/<int:id>', views.consulter_resultat),
    path('api/ml/results/<int:id>/groups', views.consulter_groupes),
    path('api/ml/courses', views.liste_cours),

    # Swagger
    path('api/schema/', SpectacularAPIView.as_view(), name='schema'),
    path('api/docs/', SpectacularSwaggerView.as_view(url_name='schema')),
]