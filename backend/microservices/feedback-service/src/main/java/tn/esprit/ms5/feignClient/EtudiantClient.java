package tn.esprit.ms5.feignClient;
import org.springframework.cloud.openfeign.FeignClient;

import tn.esprit.ms5.dto.Etudiant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;


@FeignClient(name = "PROFILING-SERVICE")
public interface EtudiantClient {

    @GetMapping("/api/etudiants/{id}")
    Etudiant getEtudiant(@PathVariable("id") UUID id);
}


