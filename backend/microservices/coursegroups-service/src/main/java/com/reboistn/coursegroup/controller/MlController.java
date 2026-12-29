package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.client.MlClient;
import com.reboistn.coursegroup.client.MlDtos.Groupe;
import com.reboistn.coursegroup.client.MlDtos.Resultat;
import com.reboistn.coursegroup.exception.ResourceNotFoundException;
import feign.FeignException;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** Consultation des propositions du service ML (lecture seule). */
@RestController
@RequestMapping("/api/groups/ml/results")
public class MlController {
    private final MlClient ml;

    public MlController(MlClient ml) { this.ml = ml; }

    @GetMapping("/{id}")
    public Resultat resultat(@PathVariable("id") int id) {
        try {
            return ml.resultat(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Résultat ML introuvable : " + id);
        }
    }

    @GetMapping("/{id}/groups")
    public List<Groupe> groupes(@PathVariable("id") int id) {
        try {
            return ml.groupes(id);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Résultat ML introuvable : " + id);
        }
    }
}
