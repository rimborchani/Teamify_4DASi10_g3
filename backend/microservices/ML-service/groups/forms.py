from django import forms

from . import criteres as cat


class GenerationGroupesForm(forms.Form):
    """Étape « importer » : cours + classe. Étape « générer » : en plus, les critères."""

    classe = forms.CharField(label="Id de la classe", max_length=50, widget=forms.TextInput(
        attrs={"class": "form-control", "placeholder": "Exemple : 4DAS10"}))

    def __init__(self, *args, cours=None, **kwargs):
        super().__init__(*args, **kwargs)
        if cours:
            options = [("", "— Choisir un cours —")] + [
                (str(c["id"]), f"{c['code']} — {c['name']}") for c in cours]
            self.fields["cours"] = forms.ChoiceField(
                label="Cours", choices=options, widget=forms.Select(attrs={"class": "form-select"}))
        else:  # service Cours indisponible : saisie libre
            self.fields["cours"] = forms.CharField(
                label="Cours", max_length=150, widget=forms.TextInput(attrs={"class": "form-control"}))

        for cle, info in cat.CRITERES.items():
            self.fields[cle] = forms.ChoiceField(
                label=info["label"], choices=cat.choix(cle), required=False,
                widget=forms.Select(attrs={"class": "form-select critere", "data-cle": cle}))
            aide = "Seuil minimal (nombre)" if info["type"] == "num" else "Ex. : " + info["categories"][0]
            self.fields[f"{cle}_saisie"] = forms.CharField(
                required=False, max_length=50, widget=forms.TextInput(
                    attrs={"class": "form-control mt-2", "placeholder": aide}))

    def champs_criteres(self):
        return [(self[cle], self[f"{cle}_saisie"]) for cle in cat.CRITERES]

    def selection(self):
        return [{"critere": cle, "choix": self.cleaned_data.get(cle, ""),
                 "saisie": self.cleaned_data.get(f"{cle}_saisie", "")}
                for cle in cat.CRITERES]

    def clean(self):
        data = super().clean()
        for cle in cat.CRITERES:
            if data.get(cle) == cat.SAISIE:
                try:
                    cat.normaliser_saisie(cle, data.get(f"{cle}_saisie"))
                except ValueError as e:
                    self.add_error(f"{cle}_saisie", str(e))
        return data