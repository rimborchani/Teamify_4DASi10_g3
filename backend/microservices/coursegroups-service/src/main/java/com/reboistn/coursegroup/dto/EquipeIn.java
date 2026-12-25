package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record EquipeIn(@NotBlank String nom, String embleme, @NotNull List<@NotBlank String> etudiantIds) { }
