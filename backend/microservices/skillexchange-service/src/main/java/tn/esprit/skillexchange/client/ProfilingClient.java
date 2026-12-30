package tn.esprit.skillexchange.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "profiling-service")
public interface ProfilingClient {

    @GetMapping("/api/etudiants/hello")
    String hello();

    @GetMapping("/api/etudiants/{id}")
    EtudiantDto findById(@PathVariable("id") UUID id);

    @GetMapping("/api/etudiants/{id}/competences")
    List<CompetenceDto> competences(@PathVariable("id") UUID id);

}