/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.cloud.openfeign.FeignClient
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 */
package com.reboistn.gamification.feignClient;

import com.reboistn.gamification.dto.EtudiantDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="PROFILING-SERVICE", url="${user-profile.url}")
public interface UserProfileClient {
    @GetMapping(value={"/api/etudiants/{id}"})
    public EtudiantDTO getEtudiantById(@PathVariable(value="id") String var1);
}

