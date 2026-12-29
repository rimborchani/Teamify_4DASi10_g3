package com.reboistn.coursegroup.client;

import java.util.UUID;

public record EtudiantDto(UUID id, String email, String nom, String prenom,
                          String identifiant, double gpa, String photo, String bio) { }