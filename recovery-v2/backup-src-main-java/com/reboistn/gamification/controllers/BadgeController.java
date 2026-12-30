package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.Badge;
import com.reboistn.gamification.services.ibadge;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/badges")
public class BadgeController {
    private final ibadge service;

    public BadgeController(ibadge service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Badge create(@RequestBody Badge item) {
        return service.create(item);
    }

    @GetMapping
    public List<Badge> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Badge findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public Badge update(@PathVariable Long id, @RequestBody Badge item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
