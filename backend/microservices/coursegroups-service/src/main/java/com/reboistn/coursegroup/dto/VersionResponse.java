package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record VersionResponse(UUID id, int numeroVersion, SourceVersion source, StatutVersion statut, Map<String, Double> indicateursQualite, UUID demandeId, List<EquipeResponse> equipes) {
    public static VersionResponse from(VersionGroupes e) {
        return new VersionResponse(e.getId(), e.getNumeroVersion(), e.getSource(), e.getStatut(), new LinkedHashMap<>(e.getIndicateursQualite()), e.getDemande().getId(),
                e.getEquipes().stream().map(EquipeResponse::from).toList());
    }
}
