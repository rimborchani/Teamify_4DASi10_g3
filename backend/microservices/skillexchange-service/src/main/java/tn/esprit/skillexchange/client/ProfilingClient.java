package tn.esprit.skillexchange.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "profiling-service")
public interface ProfilingClient {

    @GetMapping("/api/etudiants/hello")
    String hello();

}