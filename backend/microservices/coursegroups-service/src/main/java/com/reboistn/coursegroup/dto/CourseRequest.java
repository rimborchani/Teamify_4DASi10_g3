package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record CourseRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 150) String nom,
        @NotBlank String enseignantId) { }
