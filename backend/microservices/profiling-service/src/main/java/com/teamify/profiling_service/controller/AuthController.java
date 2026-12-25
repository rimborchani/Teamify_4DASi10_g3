package com.teamify.profiling_service.controller;

import com.teamify.profiling_service.dto.AuthDto.*;
import com.teamify.profiling_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/activation/demande")
    public Message demander(@Valid @RequestBody DemandeActivation req) {
        return authService.demanderCode(req);
    }

    @PostMapping("/activation/confirmer")
    public Message confirmer(@Valid @RequestBody ConfirmationActivation req) {
        return authService.confirmer(req);
    }

    @PostMapping("/login")
    public Session login(@Valid @RequestBody Connexion req) {
        return authService.connecter(req);
    }

    @GetMapping("/me")
    public Profil moi(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorisation) {
        return authService.moi(autorisation);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorisation) {
        authService.deconnecter(autorisation);
    }
}
