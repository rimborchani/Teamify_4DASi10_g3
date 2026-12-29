package tn.esprit.skillexchange.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.skillexchange.entity.DemandeCompetence;
import tn.esprit.skillexchange.service.DemandeCompetenceService;

import java.util.List;

@RestController
@RequestMapping("/api/skills/demandes")
@RequiredArgsConstructor
public class DemandeCompetenceController {


    private final DemandeCompetenceService service;

    @PostMapping
    public DemandeCompetence create(@RequestBody DemandeCompetence demande) {
        return service.create(demande);
    }

    @GetMapping
    public List<DemandeCompetence> findAll() {
        return service.findAll();
    }
}
