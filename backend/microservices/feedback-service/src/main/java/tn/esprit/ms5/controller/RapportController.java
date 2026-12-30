package tn.esprit.ms5.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.ms5.dto.ModerationStatistics;
import tn.esprit.ms5.dto.SubmitReportRequest;
import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.entity.Rapport;
import tn.esprit.ms5.service.IrapportService;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/rapport")
public class RapportController
{
    final IrapportService irapport;

    @PostMapping("/AddRapport")
    public Rapport AddRapport(@RequestBody Rapport r) {
        return irapport.addRapport(r);
    }

    @GetMapping("/listRapports")
    public List<Rapport> getRapports() {
        return irapport.retrieveAllRapports();
    }

    @GetMapping("/retrieveRapport/{idR}")
    public Rapport retrieveRapport(@PathVariable Long idR) {
        return irapport.retrieveRapport(idR);
    }

    @PostMapping("/DeleteRapport/{idR}")
    public void DeleteRapport(@PathVariable Long idR) {
        irapport.removeRapport(idR);
    }

    @PutMapping("/UpdateRapport")
    public Rapport UpdateRapport(@RequestBody Rapport r) {
        return irapport.updateRapport(r);
    }


    @PostMapping("/submit")
    public Rapport submitReport(
            @RequestBody SubmitReportRequest request) {

        Rapport r = new Rapport();

        r.setStudentId(request.getStudentId());
        r.setGroupId(request.getGroupId());
        r.setType(request.getType());
        r.setDescription(request.getDescription());
        r.setReportedContentId(request.getReportedContentId());

        return irapport.submitReport(r);
    }


    @GetMapping("/pending")
    public List<Rapport> getPendingReports() {
        return irapport.getPendingReports();
    }


    @PutMapping("/{idR}/assign/{moderatorId}")
    public Rapport assignModerator(
            @PathVariable Long idR,
            @PathVariable UUID moderatorId) {

        return irapport.assignModerator(idR, moderatorId);
    }


    @PutMapping("/{idR}/investigate/{moderatorId}")
    public Rapport startInvestigation(
            @PathVariable Long idR,
            @PathVariable UUID moderatorId) {

        return irapport.startInvestigation(idR, moderatorId);
    }

    @PutMapping("/{idR}/resolve/{moderatorId}")
    public Rapport resolveReport(
            @PathVariable Long idR,
            @PathVariable UUID moderatorId) {

        return irapport.resolveReport(idR, moderatorId);
    }


    @PutMapping("/{idR}/reject/{moderatorId}")
    public Rapport rejectReport(
            @PathVariable Long idR,
            @PathVariable UUID moderatorId) {

        return irapport.rejectReport(idR, moderatorId);
    }


    @GetMapping("/student/{studentId}")
    public List<Rapport> getReportsByStudent(
            @PathVariable UUID studentId) {

        return irapport.getReportsByStudent(studentId);
    }

    @GetMapping("/statistics")
    public ModerationStatistics getModerationStatistics() {

        return irapport.getModerationStatistics();
    }


    @GetMapping("/{idR}/reported-content")
    public InteractionSociale getReportedContent(
            @PathVariable Long idR) {

        return irapport.getReportedContent(idR);
    }

    @PutMapping("/{idR}/hide-content/{moderatorId}")
    public InteractionSociale hideReportedContent(
            @PathVariable Long idR,
            @PathVariable UUID moderatorId) {

        return irapport.hideReportedContent(idR, moderatorId);
    }

}
