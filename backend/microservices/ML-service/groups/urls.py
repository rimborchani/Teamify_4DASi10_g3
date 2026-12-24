from django.urls import path

from . import views

# Les routes de l'API (/api/ml/...) sont dans config/urls.py
urlpatterns = [
    path("generation/", views.page_generation, name="page_generation"),
]
