package com.teamify.profiling_service.config;

import com.teamify.profiling_service.entity.Administrateur;
import com.teamify.profiling_service.entity.Role;
import com.teamify.profiling_service.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** Crée le premier administrateur si la variable d'environnement ADMIN_PASSWORD est définie. */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UtilisateurRepository repository;
    private final String email;
    private final String motDePasse;

    public AdminSeeder(UtilisateurRepository repository,
                       @Value("${ADMIN_EMAIL:admin@teamify.tn}") String email,
                       @Value("${ADMIN_PASSWORD:}") String motDePasse) {
        this.repository = repository;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(String... args) {
        if (motDePasse.isBlank() || repository.existsByEmailIgnoreCase(email)) {
            return;
        }
        Administrateur admin = new Administrateur();
        admin.setEmail(email.toLowerCase());
        admin.setNom("Admin");
        admin.setPrenom("TeamiFy");
        admin.setRole(Role.ADMINISTRATEUR);
        admin.setActif(true);
        admin.setMotDePasseHash(new BCryptPasswordEncoder().encode(motDePasse));
        repository.save(admin);
    }
}
