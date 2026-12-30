package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.StudentBadge;
import com.reboistn.gamification.services.istudentbadge;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/student-badges")
public class StudentBadgeController {
    private final istudentbadge service;

    public StudentBadgeController(istudentbadge service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentBadge create(@RequestBody StudentBadge item) {
        return service.create(item);
    }

    @GetMapping
    public List<StudentBadge> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public StudentBadge findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public StudentBadge update(@PathVariable Long id, @RequestBody StudentBadge item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
