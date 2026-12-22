package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ClassRoomRequest(
        @NotBlank String nom,
        @NotBlank @Pattern(regexp = "\\d{4}-\\d{4}", message = "format attendu : 2026-2027") String anneeUniversitaire,
        @NotNull UUID courseId) { }
