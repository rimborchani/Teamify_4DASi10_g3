package tn.esprit.ms5.service;
import tn.esprit.ms5.entity.InteractionSociale;
import java.util.List;

public interface IinteractionSocialeService
{
    List<InteractionSociale> retrieveAllInteractionsSociales();
    InteractionSociale addInteractionSociale(InteractionSociale isociale);
    InteractionSociale updateInteractionSociale(InteractionSociale isociale);
    InteractionSociale retrieveInteractionSociale(Long idInteractionSociale);
    void removeInteractionSociale(Long idInteractionSociale);
}
