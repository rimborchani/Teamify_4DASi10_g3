package tn.esprit.ms5.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.service.IinteractionSocialeService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/interactionsociale")
public class InteractionSocialeController
{
    final IinteractionSocialeService iinteractionSociale;

    @PostMapping("/AddInteractionSociale")
    public InteractionSociale AddInteractionSociale(@RequestBody InteractionSociale isociale) {
        return iinteractionSociale.addInteractionSociale(isociale);
    }

    @GetMapping("/listInteractionsSociales")
    public List<InteractionSociale> getInteractionSociale() {
        return iinteractionSociale.retrieveAllInteractionsSociales();
    }

    @GetMapping("/retrieveInteractionSociale/{idIS}")
    public InteractionSociale retrieveInteractionSociale(@PathVariable Long idIS) {
        return iinteractionSociale.retrieveInteractionSociale(idIS);
    }

    @PostMapping("/DeleteInteractionSociale/{idIS}")
    public void DeleteInteractionSociale(@PathVariable Long idIS) {
        iinteractionSociale.removeInteractionSociale(idIS);
    }

    @PutMapping("/UpdateInteractionSociale")
    public InteractionSociale UpdateInteractionSociale(@RequestBody InteractionSociale isociale) {
        return iinteractionSociale.updateInteractionSociale(isociale);
    }
}
