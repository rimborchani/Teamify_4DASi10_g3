package tn.esprit.ms5.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.ms5.dto.CreateInteractionRequest;
import tn.esprit.ms5.dto.ReplyRequest;
import tn.esprit.ms5.dto.Etudiant;
import tn.esprit.ms5.dto.EquipeResponse;

import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.entity.InteractionStatus;

import tn.esprit.ms5.feignClient.EquipeClient;
import tn.esprit.ms5.feignClient.EtudiantClient;

import tn.esprit.ms5.repository.InteractionSocialeRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InteractionSocialeService implements IinteractionSocialeService {

    private final InteractionSocialeRepository ISR;
    private final EtudiantClient etudiantClient;
    private final EquipeClient equipeClient;

    @Override
    public List<InteractionSociale> retrieveAllInteractionsSociales() {
        return (List<InteractionSociale>) ISR.findAll();
    }

    @Override
    public InteractionSociale addInteractionSociale(InteractionSociale isociale) {
        return ISR.save(isociale);
    }

    @Override
    public InteractionSociale updateInteractionSociale(InteractionSociale isociale) {
        return ISR.save(isociale);
    }

    @Override
    public InteractionSociale retrieveInteractionSociale(Long idInteractionSociale) {
        return ISR.findById(idInteractionSociale).orElse(null);
    }

    @Override
    public void removeInteractionSociale(Long idInteractionSociale) {
        ISR.deleteById(idInteractionSociale);
    }

    // Create a new main discussion
    @Override
    public InteractionSociale createDiscussion(CreateInteractionRequest request) {

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discussion title is required"
            );
        }

        if (request.getStudentId() == null ||
                request.getGroupId() == null ||
                request.getType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student, group and type are required"
            );
        }

        Etudiant etudiant =
                etudiantClient.getEtudiant(request.getStudentId());

        EquipeResponse equipe =
                equipeClient.getEquipe(request.getGroupId());

        InteractionSociale interaction = new InteractionSociale();

        interaction.setStudentId(request.getStudentId());
        interaction.setGroupId(request.getGroupId());
        interaction.setType(request.getType());
        interaction.setTitle(request.getTitle());
        interaction.setContent(request.getContent());

        interaction.setCreatedAt(LocalDateTime.now());
        interaction.setStatus(InteractionStatus.ACTIVE);

        interaction.setParentInteractionId(null);

        return ISR.save(interaction);
    }

    @Override
    public InteractionSociale replyToInteraction(
            Long parentId,
            ReplyRequest request) {

        InteractionSociale parent = ISR.findById(parentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Parent interaction not found"
                ));

        if (parent.getStatus() != InteractionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot reply to a closed or hidden interaction"
            );
        }

        if (request.getStudentId() == null ||
                request.getContent() == null ||
                request.getContent().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID and reply content are required"
            );
        }

        Etudiant etudiant =
                etudiantClient.getEtudiant(request.getStudentId());

        InteractionSociale reply = new InteractionSociale();

        reply.setStudentId(request.getStudentId());
        reply.setGroupId(parent.getGroupId());

        reply.setType(parent.getType());
        reply.setTitle("Re: " + parent.getTitle());
        reply.setContent(request.getContent());

        reply.setCreatedAt(LocalDateTime.now());
        reply.setStatus(InteractionStatus.ACTIVE);

        reply.setParentInteractionId(parentId);

        return ISR.save(reply);
    }

    @Override
    public List<InteractionSociale> getInteractionReplies(Long parentId) {

        if (!ISR.existsById(parentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Interaction not found"
            );
        }

        return ISR.findByParentInteractionIdAndStatusNotOrderByCreatedAtAsc(
                parentId,
                InteractionStatus.HIDDEN
        );
    }

    @Override
    public List<InteractionSociale> getGroupFeed(UUID groupId) {

        return ISR.findByGroupIdAndParentInteractionIdIsNullAndStatusNotOrderByCreatedAtDesc(
                groupId,
                InteractionStatus.HIDDEN
        );
    }

    @Override
    public List<InteractionSociale> getStudentActivity(UUID studentId) {

        return ISR.findByStudentIdAndStatusNotOrderByCreatedAtDesc(
                studentId,
                InteractionStatus.HIDDEN
        );
    }

    @Override
    public InteractionSociale closeInteraction(Long interactionId) {

        InteractionSociale interaction = ISR.findById(interactionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Interaction not found"
                ));

        if (interaction.getStatus() != InteractionStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only active interactions can be closed"
            );
        }

        interaction.setStatus(InteractionStatus.CLOSED);

        return ISR.save(interaction);
    }

    @Override
    public InteractionSociale hideInteraction(Long interactionId) {

        InteractionSociale interaction = ISR.findById(interactionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Interaction not found"
                ));

        interaction.setStatus(InteractionStatus.HIDDEN);

        return ISR.save(interaction);
    }

    @Override
    public List<InteractionSociale> searchInteractions(UUID groupId, String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword is required"
            );
        }

        return ISR.searchInteractions(
                groupId,
                keyword.trim(),
                InteractionStatus.HIDDEN
        );
    }
}
