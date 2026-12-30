package com.reboistn.coursegroup.client;

import java.util.List;

/** Mêmes clés JSON que le service ML actuel (identifiants entiers). */
public final class MlDtos {
    private MlDtos() { }

    public record Resultat(int id, String statut, double scoreSilhouette, double scoreEquilibre) { }

    public record Membre(int idEtudiant) { }

    public record Groupe(int numeroGroupe, double moyenneGroupe, double couvertureCompetences,
                         List<Membre> membres) { }
}
