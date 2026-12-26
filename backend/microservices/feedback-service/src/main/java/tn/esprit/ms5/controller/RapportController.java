package tn.esprit.ms5.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.ms5.entity.Rapport;
import tn.esprit.ms5.service.IrapportService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/rapport")
public class RapportController
{
    final IrapportService irapport;

    @PostMapping("/AddRapport")
    public Rapport AddRapport(@RequestBody Rapport r) {
        return irapport.addRapport(r);
    }

    @GetMapping("/listRapports")
    public List<Rapport> getRapports() {
        return irapport.retrieveAllRapports();
    }

    @GetMapping("/retrieveRapport/{idR}")
    public Rapport retrieveRapport(@PathVariable Long idR) {
        return irapport.retrieveRapport(idR);
    }

    @PostMapping("/DeleteRapport/{idR}")
    public void DeleteRapport(@PathVariable Long idR) {
        irapport.removeRapport(idR);
    }

    @PutMapping("/UpdateRapport")
    public Rapport UpdateRapport(@RequestBody Rapport r) {
        return irapport.updateRapport(r);
    }
}
