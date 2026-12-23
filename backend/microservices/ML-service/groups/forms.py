from django import forms


class GenerationGroupesForm(forms.Form):

    # Informations générales
    cours = forms.CharField(
        label="Cours",
        max_length=150,
        widget=forms.TextInput(attrs={
            "class": "form-control",
            "placeholder": "Exemple : Intelligence Artificielle"
        })
    )

    classe = forms.CharField(
        label="Classe",
        max_length=50,
        widget=forms.TextInput(attrs={
            "class": "form-control",
            "placeholder": "Exemple : 4DAS10"
        })
    )

    fichier = forms.FileField(
        label="Liste des étudiants (Excel)",
        widget=forms.FileInput(attrs={
            "class": "form-control",
            "accept": ".xlsx"
        })
    )

    # Critère 1 : Résultats académiques
    academique = forms.MultipleChoiceField(
        label="Résultats académiques",
        choices=[
            ("What is your current CGPA?", "CGPA actuel"),
            ("What was your previous SGPA?", "SGPA précédent"),
            ("How many Credit did you have completed?", "Crédits obtenus"),
            ("Current Semester", "Semestre actuel"),
        ],
        required=False,
        widget=forms.SelectMultiple(attrs={
            "class": "form-select",
            "size": "4"
        })
    )

    # Critère 2 : Compétences
    competences = forms.MultipleChoiceField(
        label="Compétences",
        choices=[
            ("What are the skills do you have ?", "Compétences des étudiants"),
        ],
        required=False,
        widget=forms.SelectMultiple(attrs={
            "class": "form-select",
            "size": "1"
        })
    )

    # Critère 3 : Centres d'intérêt
    interets = forms.MultipleChoiceField(
        label="Centres d'intérêt",
        choices=[
            ("What is you interested area?", "Domaines d'intérêt"),
        ],
        required=False,
        widget=forms.SelectMultiple(attrs={
            "class": "form-select",
            "size": "1"
        })
    )

    # Critère 4 : Mode d'apprentissage
    apprentissage = forms.MultipleChoiceField(
        label="Mode d'apprentissage",
        choices=[
            ("What is your preferable learning mode?", "Mode préféré"),
        ],
        required=False,
        widget=forms.SelectMultiple(attrs={
            "class": "form-select",
            "size": "1"
        })
    )

    # Critère 5 : Assiduité
    assiduite = forms.MultipleChoiceField(
        label="Assiduité",
        choices=[
            ("Average attendance on class", "Taux de présence"),
        ],
        required=False,
        widget=forms.SelectMultiple(attrs={
            "class": "form-select",
            "size": "1"
        })
    )

    # Critère 6 : Habitudes d'étude
    habitudes = forms.MultipleChoiceField(
        label="Habitudes d'étude",
        choices=[
            ("How many hour do you study daily?", "Heures d'étude quotidiennes"),
            ("How many times do you seat for study in a day?", "Séances d'étude par jour"),
            ("How many hour do you spent daily on your skill development?", "Heures de développement des compétences"),
            ("How many hour do you spent daily in social media?", "Heures sur les réseaux sociaux"),
        ],
        required=False,
        widget=forms.SelectMultiple(attrs={
            "class": "form-select",
            "size": "4"
        })
    )

    def clean_fichier(self):
        fichier = self.cleaned_data["fichier"]

        if not fichier.name.lower().endswith(".xlsx"):
            raise forms.ValidationError(
                "Veuillez importer un fichier Excel .xlsx."
            )

        return fichier

    def clean(self):
        cleaned_data = super().clean()

        criteres = [
            "academique",
            "competences",
            "interets",
            "apprentissage",
            "assiduite",
            "habitudes",
        ]

        if not any(cleaned_data.get(c) for c in criteres):
            raise forms.ValidationError(
                "Veuillez sélectionner au moins une variable."
            )

        return cleaned_data