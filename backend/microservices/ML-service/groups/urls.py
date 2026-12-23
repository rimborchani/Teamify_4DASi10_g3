from django.urls import path
from . import views

urlpatterns = [
    path("generation/", views.page_generation, name="page_generation"),
]