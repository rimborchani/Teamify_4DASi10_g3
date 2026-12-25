package com.teamify.profiling_service.dto;

import com.teamify.profiling_service.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public final class AuthDto {

    private AuthDto() {
    }

    public record DemandeActivation(@NotBlank String nom,
                                    @NotBlank String prenom,
                                    @NotBlank @Email String email) {
    }

    public record ConfirmationActivation(@NotBlank @Email String email,
                                         @NotBlank String code,
                                         @NotBlank @Size(min = 8, max = 64) String motDePasse) {
    }

    public record Connexion(@NotBlank @Email String email, @NotBlank String motDePasse) {
    }

    public record Message(String message) {
    }

    public record Profil(UUID id, String email, String nom, String prenom, Role role) {
    }

    public record Session(String jeton, Profil utilisateur) {
    }
}
