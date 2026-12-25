package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record EquipeRequest(@NotNull UUID versionId, @NotBlank String nom, String embleme) { }
