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

import com.reboistn.gamification.dto.AffectationResponse;
import com.reboistn.gamification.feignClient.CourseGroupClient;
import feign.FeignException;
import feign.codec.DecodeException;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/mic-gamification/course-group"})
public class CourseGroupRestApi {
    private final CourseGroupClient courseGroupClient;

    public CourseGroupRestApi(CourseGroupClient courseGroupClient) {
        this.courseGroupClient = courseGroupClient;
    }

    @GetMapping(value={"/hello"})
    public String sayHello() {
        return "Hello Im microservice Gamification!";
    }

    @GetMapping(value={"/affectation/{id}"})
    public AffectationResponse getAffectation(@PathVariable(value="id") UUID id) {
        return this.courseGroupClient.findAffectationById(id);
    }

    @ExceptionHandler(value={FeignException.NotFound.class})
    public ResponseEntity<String> affectationNotFound(FeignException.NotFound e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body((Object)"Affectation introuvable dans Course Group");
    }

    @ExceptionHandler(value={DecodeException.class})
    public ResponseEntity<String> affectationUnreadable(DecodeException e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.BAD_GATEWAY).body((Object)("R\u00e9ponse de Course Group illisible : " + e.getMessage()));
    }

    @ExceptionHandler(value={FeignException.class})
    public ResponseEntity<String> courseGroupUnavailable(FeignException e) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.SERVICE_UNAVAILABLE).body((Object)("Microservice Course Group indisponible : " + e.getMessage()));
    }
}

