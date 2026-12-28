package com.reboistn.coursegroup.client;

import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** name = nom du service dans Eureka : ni URL ni port en dur. */
@FeignClient(name = "PROFILING-SERVICE")
public interface ProfilingClient {

    @GetMapping("/api/etudiants/{id}")
    EtudiantDto findEtudiant(@PathVariable("id") UUID id);

    @GetMapping("/api/admin/enseignants")
    List<EnseignantDto> findEnseignants();
}
