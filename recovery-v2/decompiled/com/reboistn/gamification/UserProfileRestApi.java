/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  feign.FeignException
 *  feign.FeignException$NotFound
 *  feign.codec.DecodeException
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.ExceptionHandler
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.reboistn.gamification;

import com.reboistn.gamification.dto.EtudiantDTO;
import com.reboistn.gamification.feignClient.UserProfileClient;
import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/etudiants"})
public class UserProfileRestApi {
    private final UserProfileClient userProfileClient;

    public UserProfileRestApi(UserProfileClient userProfileClient) {
        this.userProfileClient = userProfileClient;
    }

    @GetMapping(value={"/{id}"})
    public EtudiantDTO getEtudiant(@PathVariable(value="id") String id) {
        return this.userProfileClient.getEtudiantById(id);
    }

    @ExceptionHandler(value={FeignException.NotFound.class})
    public ResponseEntity<String> etudiantNotFound(FeignException.NotFound e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body((Object)"\u00c9tudiant introuvable dans User-Profile");
    }

    @ExceptionHandler(value={DecodeException.class})
    public ResponseEntity<String> responseUnreadable(DecodeException e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.BAD_GATEWAY).body((Object)("R\u00e9ponse de User-Profile illisible : " + e.getMessage()));
    }

    @ExceptionHandler(value={FeignException.class})
    public ResponseEntity<String> userProfileUnavailable(FeignException e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.SERVICE_UNAVAILABLE).body((Object)("Microservice User-Profile indisponible : " + e.getMessage()));
    }
}

