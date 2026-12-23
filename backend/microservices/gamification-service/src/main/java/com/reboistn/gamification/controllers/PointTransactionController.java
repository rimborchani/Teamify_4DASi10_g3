package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.PointTransaction;
import com.reboistn.gamification.services.ipointtransaction;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/points")
public class PointTransactionController {
    private final ipointtransaction service;

    public PointTransactionController(ipointtransaction service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PointTransaction create(@RequestBody PointTransaction item) {
        return service.create(item);
    }

    @GetMapping
    public List<PointTransaction> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PointTransaction findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public PointTransaction update(@PathVariable Long id, @RequestBody PointTransaction item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
