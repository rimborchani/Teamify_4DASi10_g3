package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.GamificationEvent;
import com.reboistn.gamification.services.igamificationevent;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class GamificationEventController {
    private final igamificationevent service;

    public GamificationEventController(igamificationevent service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GamificationEvent create(@RequestBody GamificationEvent item) {
        return service.create(item);
    }

    @GetMapping
    public List<GamificationEvent> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public GamificationEvent findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public GamificationEvent update(@PathVariable Long id, @RequestBody GamificationEvent item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
