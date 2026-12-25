package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/courses/classes")
@Tag(name = "Classes")
public class ClassRoomController {

    private final ClassRoomService service;

    public ClassRoomController(ClassRoomService service) { this.service = service; }

    @GetMapping
    public List<ClassRoomResponse> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public ClassRoomResponse lire(@PathVariable("id") UUID id) { return service.lire(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ClassRoomResponse creer(@Valid @RequestBody ClassRoomRequest r) { return service.creer(r); }

    @PutMapping("/{id}")
    public ClassRoomResponse modifier(@PathVariable("id") UUID id, @Valid @RequestBody ClassRoomRequest r) { return service.modifier(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") UUID id) { service.supprimer(id); }

    @PostMapping("/{id}/etudiants")
    public ClassRoomResponse ajouter(@PathVariable("id") UUID id, @Valid @RequestBody EtudiantRequest r) {
        return service.ajouterEtudiant(id, r.idEtudiant());
    }

    @DeleteMapping("/{id}/etudiants/{idEtudiant}")
    public ClassRoomResponse retirer(@PathVariable("id") UUID id, @PathVariable("idEtudiant") String idEtudiant) {
        return service.retirerEtudiant(id, idEtudiant);
    }
}
