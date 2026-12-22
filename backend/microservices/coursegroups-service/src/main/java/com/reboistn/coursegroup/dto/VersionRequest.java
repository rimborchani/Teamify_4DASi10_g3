package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record VersionRequest(
        @NotNull UUID demandeId,
        @NotNull SourceVersion source,
        Map<String, Double> indicateursQualite,
        @NotEmpty List<@Valid @NotNull EquipeIn> equipes) { }
