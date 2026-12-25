package tn.esprit.ms5.feignClient;
import org.springframework.cloud.openfeign.FeignClient;


import org.springframework.web.bind.annotation.GetMapping;


@FeignClient(name = "PROFILING-SERVICE")
public interface EtudiantClient
{
    @GetMapping("/hello")
    String hello();
}  


