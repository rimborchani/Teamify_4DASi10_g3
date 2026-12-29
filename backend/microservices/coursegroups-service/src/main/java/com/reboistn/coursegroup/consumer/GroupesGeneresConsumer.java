package com.reboistn.coursegroup.consumer;

import com.reboistn.coursegroup.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GroupesGeneresConsumer {
    public record Groupe(int numero, List<String> etudiantIds) { }
    public record GroupesGeneresEvent(
            String eventId, Long generationId, String idClasse, String cours,
            int nombreEtudiants, int nombreGroupes, List<Groupe> groupes) { }
    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void recevoir(GroupesGeneresEvent e) {
        System.out.println("===== NOUVEAUX GROUPES =====");
        System.out.println("Classe " + e.idClasse() + " (" + e.cours() + ") : "
                + e.nombreGroupes() + " groupes pour "
                + e.nombreEtudiants() + " étudiants");
        for (Groupe g : e.groupes()) {
            System.out.println(" Groupe " + g.numero() + " : " + g.etudiantIds());
        }
        System.out.println("============================");
    }
}