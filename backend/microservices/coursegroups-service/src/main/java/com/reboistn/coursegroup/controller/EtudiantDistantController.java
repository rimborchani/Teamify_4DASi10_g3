package com.reboistn.coursegroup.controller;

import com.reboistn.coursegroup.client.EtudiantDto;
import com.reboistn.coursegroup.client.ProfilingClient;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class EtudiantDistantController {

    private final ProfilingClient profilingClient;

    public EtudiantDistantController(ProfilingClient profilingClient) {
        this.profilingClient = profilingClient;
    }

    @GetMapping("/etudiant/{id}")
    public EtudiantDto getEtudiant(@PathVariable("id") UUID id) {
        return profilingClient.findEtudiant(id);
    }
}