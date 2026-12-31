package tn.esprit.skillexchange.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.skillexchange.entity.SessionEchange;
import tn.esprit.skillexchange.service.SessionEchangeService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/skills/sessions")
@RequiredArgsConstructor
public class SessionEchangeController {

    private final SessionEchangeService service;



    @GetMapping
    public List<SessionEchange> findAll() {
        return service.findAll();
    }

    @PostMapping("/appariement/{idApp}")
    public SessionEchange planifier(@PathVariable Long idApp, @RequestParam UUID etudiant,
                                    @RequestBody SessionEchange session) {
        return service.planifier(idApp, etudiant, session);
    }
    @PutMapping("/{id}")
    public SessionEchange modifier(@PathVariable Long id, @RequestParam UUID etudiant,
                                   @RequestBody SessionEchange session) {
        return service.modifier(id, etudiant, session);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id, @RequestParam UUID etudiant) {
        service.supprimer(id, etudiant);
    }
    @PutMapping("/{id}/accepter")
    public SessionEchange accepter(@PathVariable Long id, @RequestParam UUID etudiant) {
        return service.accepter(id, etudiant);
    }

    @PutMapping("/{id}/terminer")
    public SessionEchange terminer(@PathVariable Long id, @RequestParam UUID etudiant) {
        return service.terminer(id, etudiant);
    }

    @PutMapping("/{id}/annuler")
    public SessionEchange annuler(@PathVariable Long id, @RequestParam UUID etudiant) {
        return service.annuler(id, etudiant);
    }
}