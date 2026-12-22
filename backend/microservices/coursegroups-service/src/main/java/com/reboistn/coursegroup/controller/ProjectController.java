package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.dto.*;
import com.reboistn.coursegroup.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/courses/projets")
@Tag(name = "Projets")
public class ProjectController {

    private final ProjectService service;

    public ProjectController(ProjectService service) { this.service = service; }

    @GetMapping
    public List<ProjectResponse> lister() { return service.lister(); }

    @GetMapping("/{id}")
    public ProjectResponse lire(@PathVariable("id") UUID id) { return service.lire(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse creer(@Valid @RequestBody ProjectRequest r) { return service.creer(r); }

    @PutMapping("/{id}")
    public ProjectResponse modifier(@PathVariable("id") UUID id, @Valid @RequestBody ProjectRequest r) { return service.modifier(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") UUID id) { service.supprimer(id); }
}
