package tn.esprit.ms5.service;
import tn.esprit.ms5.dto.CreateInteractionRequest;
import tn.esprit.ms5.dto.ReplyRequest;
import tn.esprit.ms5.entity.InteractionSociale;
import java.util.List;
import java.util.UUID;

public interface IinteractionSocialeService
{
    List<InteractionSociale> retrieveAllInteractionsSociales();
    InteractionSociale addInteractionSociale(InteractionSociale isociale);
    InteractionSociale updateInteractionSociale(InteractionSociale isociale);
    InteractionSociale retrieveInteractionSociale(Long idInteractionSociale);
    void removeInteractionSociale(Long idInteractionSociale);
    InteractionSociale createDiscussion(CreateInteractionRequest request);
    InteractionSociale replyToInteraction(Long parentId, ReplyRequest request);
    List<InteractionSociale> getInteractionReplies(Long parentId);
    List<InteractionSociale> getGroupFeed(UUID groupId);
    List<InteractionSociale> getStudentActivity(UUID studentId);
    InteractionSociale closeInteraction(Long interactionId);
    InteractionSociale hideInteraction(Long interactionId);
    List<InteractionSociale> searchInteractions(UUID groupId, String keyword);

}



