package com.teamify.profiling_service.service;

import com.teamify.profiling_service.dto.AuthDto.*;
import com.teamify.profiling_service.entity.Utilisateur;
import com.teamify.profiling_service.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final Duration DUREE_CODE = Duration.ofHours(24);
    private static final Duration DUREE_SESSION = Duration.ofHours(8);
    private static final int MAX_TENTATIVES = 5;
    private static final String NEUTRE =
            "Si vos informations figurent dans la liste, un code d'activation vous a été envoyé.";

    private final UtilisateurRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public Message demanderCode(DemandeActivation req) {
        repository.findByEmailIgnoreCase(req.email().trim())
                .filter(u -> !Boolean.TRUE.equals(u.getActif()))
                .filter(u -> u.getNom().equalsIgnoreCase(req.nom().trim())
                        && u.getPrenom().equalsIgnoreCase(req.prenom().trim()))
                // pas de nouveau code pendant la minute qui suit le précédent
                .filter(u -> u.getCodeExpiration() == null || u.getCodeExpiration()
                        .isBefore(Instant.now().plus(DUREE_CODE).minusSeconds(60)))
                .ifPresent(u -> {
                    StringBuilder code = new StringBuilder();
                    for (int i = 0; i < 8; i++) {
                        code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
                    }
                    u.setCodeActivationHash(encoder.encode(code));
                    u.setCodeExpiration(Instant.now().plus(DUREE_CODE));
                    u.setTentativesCode(0);
                    // DÉVELOPPEMENT UNIQUEMENT : à remplacer par un envoi d'e-mail
                    log.warn("Code d'activation pour {} : {}", u.getEmail(), code);
                });
        return new Message(NEUTRE);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public Message confirmer(ConfirmationActivation req) {
        Utilisateur u = repository.findByEmailIgnoreCase(req.email().trim()).orElseThrow(this::codeInvalide);
        int tentatives = u.getTentativesCode() == null ? 0 : u.getTentativesCode();
        if (Boolean.TRUE.equals(u.getActif()) || u.getCodeActivationHash() == null
                || u.getCodeExpiration().isBefore(Instant.now()) || tentatives >= MAX_TENTATIVES) {
            throw codeInvalide();
        }
        if (!encoder.matches(req.code().trim().toUpperCase(), u.getCodeActivationHash())) {
            u.setTentativesCode(tentatives + 1);
            throw codeInvalide();
        }
        u.setMotDePasseHash(encoder.encode(req.motDePasse()));
        u.setActif(true);
        u.setCodeActivationHash(null);
        u.setCodeExpiration(null);
        return new Message("Compte activé. Vous pouvez vous connecter.");
    }

    @Transactional
    public Session connecter(Connexion req) {
        Utilisateur u = repository.findByEmailIgnoreCase(req.email().trim())
                .filter(x -> Boolean.TRUE.equals(x.getActif()))
                .filter(x -> encoder.matches(req.motDePasse(), x.getMotDePasseHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "E-mail ou mot de passe incorrect"));
        byte[] octets = new byte[32];
        random.nextBytes(octets);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        u.setJetonHash(sha256(jeton));
        u.setJetonExpiration(Instant.now().plus(DUREE_SESSION));
        return new Session(jeton, profil(u));
    }

    @Transactional(readOnly = true)
    public Profil moi(String autorisation) {
        return profil(depuisJeton(autorisation));
    }

    @Transactional
    public void deconnecter(String autorisation) {
        Utilisateur u = depuisJeton(autorisation);
        u.setJetonHash(null);
        u.setJetonExpiration(null);
    }

    private Utilisateur depuisJeton(String autorisation) {
        if (autorisation != null && autorisation.startsWith("Bearer ")) {
            var u = repository.findByJetonHash(sha256(autorisation.substring(7)))
                    .filter(x -> x.getJetonExpiration() != null && x.getJetonExpiration().isAfter(Instant.now()));
            if (u.isPresent()) {
                return u.get();
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session absente ou expirée");
    }

    private ResponseStatusException codeInvalide() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code invalide ou expiré");
    }

    private static Profil profil(Utilisateur u) {
        return new Profil(u.getId(), u.getEmail(), u.getNom(), u.getPrenom(), u.getRole());
    }

    private static String sha256(String texte) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texte.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
