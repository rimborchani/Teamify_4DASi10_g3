package com.reboistn.coursegroup.service;

import com.reboistn.coursegroup.client.ProfilingClient;
import com.reboistn.coursegroup.exception.NotFoundException;
import feign.FeignException;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ProfilingVerificateur {

    private final ProfilingClient profiling;

    public ProfilingVerificateur(ProfilingClient profiling) {
        this.profiling = profiling;
    }

    public void verifierEtudiant(String id) {
        try {
            profiling.findEtudiant(UUID.fromString(id));
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Étudiant introuvable : " + id);
        }
    }

    public void verifierEnseignant(String id) {
        UUID uuid = UUID.fromString(id);
        if (profiling.findEnseignants().stream().noneMatch(e -> e.id().equals(uuid))) {
            throw new NotFoundException("Enseignant introuvable : " + id);
        }
    }
}