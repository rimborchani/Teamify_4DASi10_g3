package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record DemandeResponse(UUID id, StatutDemande statut, Map<String, String> parametres, String demandeur, LocalDateTime dateCreation, UUID projetId) {
    public static DemandeResponse from(Demande e) {
        return new DemandeResponse(e.getId(), e.getStatut(), new LinkedHashMap<>(e.getParametres()), e.getDemandeur(), e.getDateCreation(), e.getProjet().getId());
    }
}
