package com.reboistn.coursegroup.dto;

import com.reboistn.coursegroup.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ClassRoomResponse(UUID id, String nom, String anneeUniversitaire, UUID courseId, List<String> etudiantIds) {
    public static ClassRoomResponse from(ClassRoom e) {
        return new ClassRoomResponse(e.getId(), e.getNom(), e.getAnneeUniversitaire(), e.getCourse().getId(), List.copyOf(e.getEtudiantIds()));
    }
}
