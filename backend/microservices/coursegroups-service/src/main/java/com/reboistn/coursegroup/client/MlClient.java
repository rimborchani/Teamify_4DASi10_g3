package com.reboistn.coursegroup.client;

import com.reboistn.coursegroup.client.MlDtos.Groupe;
import com.reboistn.coursegroup.client.MlDtos.Resultat;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ML-SERVICE")
public interface MlClient {

    @GetMapping("/api/ml/results/{id}")
    Resultat resultat(@PathVariable("id") int id);

    @GetMapping("/api/ml/results/{id}/groups")
    List<Groupe> groupes(@PathVariable("id") int id);
}
