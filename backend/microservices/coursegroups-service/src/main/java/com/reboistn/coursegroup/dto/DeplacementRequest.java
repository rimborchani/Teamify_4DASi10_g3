package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record DeplacementRequest(
        @NotBlank String idEtudiant,
        @NotNull UUID equipeSourceId,
        @NotNull UUID equipeCibleId) { }
