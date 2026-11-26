package tn.esprit.skillexchange.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/skills")
@Tag(name = "Skills", description = "Skill exchange endpoints")
public class SkillController {

    @Operation(summary = "Get all skills")
    @GetMapping
    public String getAll() {
        return "Hello from my microservice skill exchange";
    }
}