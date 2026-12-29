package tn.esprit.skillexchange.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.skillexchange.entity.Appariement;
import tn.esprit.skillexchange.service.AppariementService;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.RequestHeader;
@RestController
@RequestMapping("/api/skills/appariements")
@RequiredArgsConstructor
public class AppariementController {
    private final AppariementService service;

    @PutMapping("/{id}/confirmer")
    public Appariement confirmer(@PathVariable Long id, @RequestParam UUID etudiant) {
        return service.repondre(id, etudiant, true);
    }

    @PutMapping("/{id}/refuser")
    public Appariement refuser(@PathVariable Long id, @RequestParam UUID etudiant) {
        return service.repondre(id, etudiant, false);
    }
    @GetMapping
    public List<Appariement> findAll() {
        return service.findAll();
    }


}
