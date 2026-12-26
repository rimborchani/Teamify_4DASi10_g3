package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record AffectationResponse(UUID id, String dateAffectation, UUID idEquipe, String idEtudiant) {
    public static AffectationResponse from(Affectation e) {
        return new AffectationResponse(e.getId(), e.getDateAffectation(), e.getEquipe().getId(), e.getIdEtudiant());
    }
}
