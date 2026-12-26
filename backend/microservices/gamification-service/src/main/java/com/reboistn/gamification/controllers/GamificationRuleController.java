package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.GamificationRule;
import com.reboistn.gamification.services.igamificationrule;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rules")
public class GamificationRuleController {
    private final igamificationrule service;

    public GamificationRuleController(igamificationrule service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GamificationRule create(@RequestBody GamificationRule item) {
        return service.create(item);
    }

    @GetMapping
    public List<GamificationRule> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public GamificationRule findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public GamificationRule update(@PathVariable Long id, @RequestBody GamificationRule item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
