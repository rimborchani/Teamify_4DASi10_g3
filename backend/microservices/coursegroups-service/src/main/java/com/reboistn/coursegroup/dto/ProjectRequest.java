package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ProjectRequest(
        @NotBlank String titre,
        @NotNull @FutureOrPresent LocalDate dateLimite,
        @Min(1) int tailleEquipeMin,
        @Min(1) int tailleEquipeMax,
        @NotNull UUID classeId) {
    @AssertTrue(message = "tailleEquipeMax doit être supérieure ou égale à tailleEquipeMin")
    public boolean isTailleValide() { return tailleEquipeMax >= tailleEquipeMin; }
}
