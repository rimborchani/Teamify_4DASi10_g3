package tn.esprit.skillexchange;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
@EnableFeignClients
@SpringBootApplication
@EnableDiscoveryClient
public class SkillExchangeApplication {
    public static void main(String[] args) {
        SpringApplication.run(SkillExchangeApplication.class, args);
    }
}