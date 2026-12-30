package tn.esprit.ms5.dto;

import java.util.List;
import java.util.UUID;

public record EquipeResponse(
        UUID id,
        String nom,
        String embleme,
        UUID versionId,
        List<String> etudiantIds
) {}