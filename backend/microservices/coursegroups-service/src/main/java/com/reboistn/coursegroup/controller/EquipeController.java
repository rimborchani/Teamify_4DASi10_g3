package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/groups/equipes")
@Tag(name = "Équipes")
public class EquipeController {

    private final GroupeService service;

    public EquipeController(GroupeService service) { this.service = service; }

    @GetMapping
    public List<EquipeResponse> lister() { return service.listerEquipes(); }

    @GetMapping("/{id}")
    public EquipeResponse lire(@PathVariable("id") UUID id) { return service.lireEquipe(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public EquipeResponse creer(@Valid @RequestBody EquipeRequest r) { return service.creerEquipe(r); }

    @PutMapping("/{id}")
    public EquipeResponse modifier(@PathVariable("id") UUID id, @Valid @RequestBody EquipeUpdateRequest r) { return service.modifierEquipe(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") UUID id) { service.supprimerEquipe(id); }
}
