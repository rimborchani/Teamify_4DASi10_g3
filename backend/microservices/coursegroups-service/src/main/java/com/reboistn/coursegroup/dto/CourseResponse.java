package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record CourseResponse(UUID id, String code, String nom, String enseignantId) {
    public static CourseResponse from(Course e) {
        return new CourseResponse(e.getId(), e.getCode(), e.getNom(), e.getEnseignantId());
    }
}
