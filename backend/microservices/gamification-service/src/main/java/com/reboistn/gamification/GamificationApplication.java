/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.amqp.rabbit.annotation.EnableRabbit
 *  org.springframework.boot.SpringApplication
 *  org.springframework.boot.autoconfigure.SpringBootApplication
 *  org.springframework.boot.autoconfigure.domain.EntityScan
 *  org.springframework.cloud.openfeign.EnableFeignClients
 *  org.springframework.data.jpa.repository.config.EnableJpaRepositories
 */
package com.reboistn.gamification;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableFeignClients
@EnableRabbit
@EntityScan(basePackages={"com.reboistn.gamification.entities"})
@EnableJpaRepositories(basePackages={"com.reboistn.gamification.repositories"})
public class GamificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(GamificationApplication.class, (String[])args);
    }
}

