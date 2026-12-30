package tn.esprit.ms5.dto;

import java.util.UUID;

public record Etudiant(
        UUID id,
        String email,
        String nom,
        String prenom,
        String identifiant,
        double gpa,
        String photo,
        String bio
) {}