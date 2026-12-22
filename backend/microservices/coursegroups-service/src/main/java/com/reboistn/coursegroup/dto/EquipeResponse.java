package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record EquipeResponse(UUID id, String nom, String embleme, UUID versionId, List<String> etudiantIds) {
    public static EquipeResponse from(Equipe e) {
        return new EquipeResponse(e.getId(), e.getNom(), e.getEmbleme(), e.getVersion().getId(), e.getEtudiantIds());
    }
}
