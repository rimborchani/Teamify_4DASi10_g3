package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/groups/demandes")
@Tag(name = "Demandes de constitution")
public class DemandeController {

    private final DemandeService service;

    public DemandeController(DemandeService service) { this.service = service; }

    @GetMapping
    public List<DemandeResponse> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public DemandeResponse lire(@PathVariable("id") UUID id) { return service.lire(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public DemandeResponse creer(@Valid @RequestBody DemandeRequest r) { return service.creer(r); }

    @PutMapping("/{id}")
    public DemandeResponse modifier(@PathVariable("id") UUID id, @Valid @RequestBody DemandeUpdateRequest r) { return service.modifier(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") UUID id) { service.supprimer(id); }

    @PostMapping("/{id}/soumettre")
    public DemandeResponse soumettre(@PathVariable("id") UUID id) { return service.soumettre(id); }
}
