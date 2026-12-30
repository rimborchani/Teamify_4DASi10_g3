package com.reboistn.coursegroup.producer;

import java.util.List;

public record AffectationsEvent(String versionId, String projetId, List<Item> affectations) {
    public record Item(String idEtudiant, String idEquipe, String nomEquipe) { }
}