package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/groups/versions")
@Tag(name = "Versions de groupes")
public class VersionController {

    private final GroupeService service;

    public VersionController(GroupeService service) { this.service = service; }

    @GetMapping
    public List<VersionResponse> lister() { return service.listerVersions(); }

    @GetMapping("/{id}")
    public VersionResponse lire(@PathVariable("id") UUID id) { return service.lireVersion(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public VersionResponse creer(@Valid @RequestBody VersionRequest r) { return service.enregistrer(r); }

    @PutMapping("/{id}")
    public VersionResponse modifier(@PathVariable("id") UUID id, @Valid @RequestBody VersionUpdateRequest r) { return service.modifierVersion(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") UUID id) { service.supprimerVersion(id); }

    @GetMapping("/historique/{projetId}")
    public List<VersionResponse> historique(@PathVariable("projetId") UUID projetId) { return service.historique(projetId); }

    @PostMapping("/{id}/deplacer")
    public VersionResponse deplacer(@PathVariable("id") UUID id, @Valid @RequestBody DeplacementRequest r) {
        return service.deplacer(id, r);
    }

    @PostMapping("/{id}/valider")
    public VersionResponse valider(@PathVariable("id") UUID id) { return service.valider(id); }

    @PostMapping("/{id}/publier")
    public VersionResponse publier(@PathVariable("id") UUID id) { return service.publier(id); }
}
