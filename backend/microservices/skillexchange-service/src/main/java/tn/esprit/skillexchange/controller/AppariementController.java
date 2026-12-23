package tn.esprit.skillexchange.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.skillexchange.entity.Appariement;
import tn.esprit.skillexchange.service.AppariementService;

@RestController
@RequestMapping("/api/skills/appariements")
@RequiredArgsConstructor
public class AppariementController {
    private final AppariementService service;

    @PutMapping("/{id}/confirmer")
    public Appariement confirmer(@PathVariable Long id) {
        return service.repondre(id, true);
    }

    @PutMapping("/{id}/refuser")
    public Appariement refuser(@PathVariable Long id) {
        return service.repondre(id, false);
    }
}
