package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.TeamPointTransaction;
import com.reboistn.gamification.services.iteampointtransaction;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/team-points")
public class TeamPointTransactionController {
    private final iteampointtransaction service;

    public TeamPointTransactionController(iteampointtransaction service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeamPointTransaction create(@RequestBody TeamPointTransaction item) {
        return service.create(item);
    }

    @GetMapping
    public List<TeamPointTransaction> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TeamPointTransaction findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TeamPointTransaction update(@PathVariable Long id, @RequestBody TeamPointTransaction item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
