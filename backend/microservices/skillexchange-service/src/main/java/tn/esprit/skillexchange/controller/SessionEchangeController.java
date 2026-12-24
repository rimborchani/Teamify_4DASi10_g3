package tn.esprit.skillexchange.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.skillexchange.entity.SessionEchange;
import tn.esprit.skillexchange.service.SessionEchangeService;

import java.util.List;

@RestController
@RequestMapping("/api/skills/sessions")
@RequiredArgsConstructor
public class SessionEchangeController {

    private final SessionEchangeService service;

    @PostMapping("/appariement/{idAppariement}")
    public SessionEchange planifier(@PathVariable Long idAppariement,
                                    @RequestBody SessionEchange session) {
        return service.planifier(idAppariement, session);
    }

    @GetMapping
    public List<SessionEchange> findAll() {
        return service.findAll();
    }

    @PutMapping("/{id}/terminer")
    public SessionEchange terminer(@PathVariable Long id) {
        return service.terminer(id);
    }

    @PutMapping("/{id}/annuler")
    public SessionEchange annuler(@PathVariable Long id) {
        return service.annuler(id);
    }
}