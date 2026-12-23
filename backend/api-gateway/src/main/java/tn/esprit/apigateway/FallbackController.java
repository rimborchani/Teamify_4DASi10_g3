package tn.esprit.apigateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import java.util.Map;
@RestController
public class FallbackController {
    @GetMapping("/fallback/skills")
    public Mono<ResponseEntity<Map<String, Object>>> skillsFallback() {
        return Mono.just(ResponseEntity.ok(Map.of(
                "message", "Service SkillExchange temporairement indisponible",
                "degraded", true)));
    }
}
