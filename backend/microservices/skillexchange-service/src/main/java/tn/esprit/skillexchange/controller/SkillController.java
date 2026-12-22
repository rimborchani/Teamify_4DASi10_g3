package tn.esprit.skillexchange.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.skillexchange.client.ProfilingClient;

@RestController
@RequestMapping("/api/skills")
@Tag(name = "Skills", description = "Skill exchange endpoints")
public class SkillController {
    private final ProfilingClient profilingClient;

    public SkillController(ProfilingClient profilingClient) {
        this.profilingClient = profilingClient;
    }

    @Operation(summary = "Get all skills")
    @GetMapping
    public String getAll() {
        return "Hello from my microservice skill exchange";
    }
    @GetMapping("/student/hello")
    @Operation(summary = "Say hello to profiling")
    @ApiResponse(responseCode = "200", description = "Profiling answered")
    public String helloProfiling() {
        return profilingClient.hello();
    }
}