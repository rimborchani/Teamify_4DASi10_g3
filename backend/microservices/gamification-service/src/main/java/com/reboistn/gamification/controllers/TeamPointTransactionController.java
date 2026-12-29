/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.http.HttpStatus
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.ResponseStatus
 *  org.springframework.web.bind.annotation.RestController
 */
package com.reboistn.gamification.controllers;

import com.reboistn.gamification.entities.TeamPointTransaction;
import com.reboistn.gamification.services.iteampointtransaction;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/team-points"})
public class TeamPointTransactionController {
    private final iteampointtransaction service;

    public TeamPointTransactionController(iteampointtransaction service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(value=HttpStatus.CREATED)
    public TeamPointTransaction create(@RequestBody TeamPointTransaction item) {
        return this.service.create(item);
    }

    @GetMapping
    public List<TeamPointTransaction> findAll() {
        return this.service.findAll();
    }

    @GetMapping(value={"/{id}"})
    public TeamPointTransaction findById(@PathVariable Long id) {
        return this.service.findById(id);
    }

    @PutMapping(value={"/{id}"})
    public TeamPointTransaction update(@PathVariable Long id, @RequestBody TeamPointTransaction item) {
        return this.service.update(id, item);
    }

    @DeleteMapping(value={"/{id}"})
    @ResponseStatus(value=HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        this.service.delete(id);
    }
}

