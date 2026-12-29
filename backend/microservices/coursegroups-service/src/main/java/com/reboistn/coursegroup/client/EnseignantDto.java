package com.reboistn.coursegroup.client;

import java.util.List;
import java.util.UUID;

public record EnseignantDto(UUID id, String email, String nom, String prenom, String moduleId,
                            List<String> classIds) { }
