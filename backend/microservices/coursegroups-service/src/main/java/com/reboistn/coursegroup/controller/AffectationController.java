package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/groups/affectations")
@Tag(name = "Affectations")
public class AffectationController {

    private final GroupeService service;

    public AffectationController(GroupeService service) { this.service = service; }

    @GetMapping
    public List<AffectationResponse> lister() { return service.listerAffectations(); }

    @GetMapping("/{id}")
    public AffectationResponse lire(@PathVariable("id") UUID id) { return service.lireAffectation(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AffectationResponse creer(@Valid @RequestBody AffectationRequest r) { return service.affecter(r); }

    @PutMapping("/{id}")
    public AffectationResponse modifier(@PathVariable("id") UUID id, @Valid @RequestBody AffectationRequest r) { return service.modifierAffectation(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") UUID id) { service.supprimerAffectation(id); }
}
