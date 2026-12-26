package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ProjectResponse(UUID id, String titre, LocalDate dateLimite, int tailleEquipeMin, int tailleEquipeMax, UUID classeId) {
    public static ProjectResponse from(Project e) {
        return new ProjectResponse(e.getId(), e.getTitre(), e.getDateLimite(), e.getTailleEquipeMin(), e.getTailleEquipeMax(), e.getClasse().getId());
    }
}
