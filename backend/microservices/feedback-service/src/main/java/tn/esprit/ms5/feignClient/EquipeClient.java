package tn.esprit.ms5.feignClient;

import tn.esprit.ms5.dto.EquipeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "course-group-service")
public interface EquipeClient {

    @GetMapping("/api/groups/equipes/{id}")
    EquipeResponse getEquipe(@PathVariable("id") UUID id);
}