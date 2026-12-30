package tn.esprit.ms5.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.ms5.dto.CreateInteractionRequest;
import tn.esprit.ms5.dto.ReplyRequest;
import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.service.IinteractionSocialeService;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/interactionsociale")
public class InteractionSocialeController
{
    final IinteractionSocialeService iinteractionSociale;

    @PostMapping("/AddInteractionSociale")
    public InteractionSociale AddInteractionSociale(@RequestBody InteractionSociale isociale) {
        return iinteractionSociale.addInteractionSociale(isociale);
    }

    @GetMapping("/listInteractionsSociales")
    public List<InteractionSociale> getInteractionSociale() {
        return iinteractionSociale.retrieveAllInteractionsSociales();
    }

    @GetMapping("/retrieveInteractionSociale/{idIS}")
    public InteractionSociale retrieveInteractionSociale(@PathVariable Long idIS) {
        return iinteractionSociale.retrieveInteractionSociale(idIS);
    }

    @PostMapping("/DeleteInteractionSociale/{idIS}")
    public void DeleteInteractionSociale(@PathVariable Long idIS) {
        iinteractionSociale.removeInteractionSociale(idIS);
    }

    @PutMapping("/UpdateInteractionSociale")
    public InteractionSociale UpdateInteractionSociale(@RequestBody InteractionSociale isociale) {
        return iinteractionSociale.updateInteractionSociale(isociale);
    }


    @PostMapping("/discussions")
    public InteractionSociale createDiscussion(
            @RequestBody CreateInteractionRequest request) {

        return iinteractionSociale.createDiscussion(request);
    }


    @PostMapping("/{id}/reply")
    public InteractionSociale replyToInteraction(
            @PathVariable Long id,
            @RequestBody ReplyRequest request) {

        return iinteractionSociale.replyToInteraction(id, request);
    }



    @GetMapping("/{id}/replies")
    public List<InteractionSociale> getInteractionReplies(
            @PathVariable Long id) {

        return iinteractionSociale.getInteractionReplies(id);
    }



    @GetMapping("/group/{groupId}/feed")
    public List<InteractionSociale> getGroupFeed(
            @PathVariable UUID groupId) {

        return iinteractionSociale.getGroupFeed(groupId);
    }



    @GetMapping("/student/{studentId}/activity")
    public List<InteractionSociale> getStudentActivity(
            @PathVariable UUID studentId) {

        return iinteractionSociale.getStudentActivity(studentId);
    }



    @PutMapping("/{id}/close")
    public InteractionSociale closeInteraction(
            @PathVariable Long id) {

        return iinteractionSociale.closeInteraction(id);
    }



    @PutMapping("/{id}/hide")
    public InteractionSociale hideInteraction(
            @PathVariable Long id) {

        return iinteractionSociale.hideInteraction(id);
    }



    @GetMapping("/group/{groupId}/search")
    public List<InteractionSociale> searchInteractions(
            @PathVariable UUID groupId,
            @RequestParam String keyword) {

        return iinteractionSociale.searchInteractions(groupId, keyword);
    }

}
