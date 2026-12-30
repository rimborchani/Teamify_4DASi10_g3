package tn.esprit.skillexchange.messaging;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class AffectationsConsumer {

    public record Item(String idEtudiant, String idEquipe, String nomEquipe) {}
    public record Event(String versionId, String projetId, List<Item> affectations) {}

    // latest published teams for each project
    private final Map<String, Event> teams = new ConcurrentHashMap<>();

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "skillexchange.affectations", durable = "true"),
            exchange = @Exchange(value = "teamify.events", type = ExchangeTypes.TOPIC),
            key = "affectations.publiees"))
    public void recevoir(Event event) {
        teams.put(event.projetId(), event);
        System.out.println("Teams received: " + event);
    }

    public boolean sameTeam(UUID a, UUID b) {
        return teams.values().stream().anyMatch(ev -> ev.affectations().stream()
                .filter(x -> x.idEtudiant().equals(a.toString()))
                .anyMatch(x -> ev.affectations().stream().anyMatch(y ->
                        y.idEtudiant().equals(b.toString())
                                && y.idEquipe().equals(x.idEquipe()))));
    }

    @GetMapping("/api/skills/affectations")
    public Collection<Event> list() {
        return teams.values();
    }
}