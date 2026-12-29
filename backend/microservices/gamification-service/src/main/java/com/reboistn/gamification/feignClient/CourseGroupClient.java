/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.cloud.openfeign.FeignClient
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 */
package com.reboistn.gamification.feignClient;

import com.reboistn.gamification.dto.AffectationResponse;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="course-group-service")
public interface CourseGroupClient {
    @GetMapping(value={"/api/groups/affectations/{id}"})
    public AffectationResponse findAffectationById(@PathVariable(value="id") UUID var1);
}

