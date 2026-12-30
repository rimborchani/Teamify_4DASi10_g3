
package tn.esprit.ms5.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.ms5.dto.Etudiant;
import tn.esprit.ms5.dto.ModerationStatistics;

import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.entity.ReportStatus;
import tn.esprit.ms5.entity.Rapport;

import tn.esprit.ms5.feignClient.EtudiantClient;

import tn.esprit.ms5.messaging.ReportEventPublisher;
import tn.esprit.ms5.repository.InteractionSocialeRepository;
import tn.esprit.ms5.repository.RapportRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RapportService implements IrapportService {

    private final RapportRepository RR;
    private final InteractionSocialeRepository ISR;
    private final EtudiantClient etudiantClient;
    private final ReportEventPublisher reportEventPublisher;

    @Override
    public List<Rapport> retrieveAllRapports() {
        return (List<Rapport>) RR.findAll();
    }

    @Override
    public Rapport addRapport(Rapport r) {
        return RR.save(r);
    }

    @Override
    public Rapport updateRapport(Rapport r) {
        return RR.save(r);
    }

    @Override
    public Rapport retrieveRapport(Long idRapport) {
        return RR.findById(idRapport).orElse(null);
    }

    @Override
    public void removeRapport(Long idRapport) {
        RR.deleteById(idRapport);
    }

    private Rapport findReport(Long reportId) {

        return RR.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Report not found"
                ));
    }

    // Verify that the moderator is assigned to this report
    private Rapport verifyAssignedModerator(
            Long reportId,
            UUID moderatorId) {

        Rapport report = findReport(reportId);

        if (report.getModeratorId() == null ||
                !report.getModeratorId().equals(moderatorId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not the moderator assigned to this report"
            );
        }

        return report;
    }

    // Submit a new report
    @Override
    public Rapport submitReport(Rapport r) {

        if (r.getStudentId() == null ||
                r.getGroupId() == null ||
                r.getType() == null ||
                r.getReportedContentId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student, group, report type and reported content are required"
            );
        }

        // Verify that the student exists in Profiling Service
        Etudiant etudiant =
                etudiantClient.getEtudiant(r.getStudentId());

        // Verify that the reported interaction exists in MS5
        InteractionSociale interaction = ISR.findById(
                r.getReportedContentId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Reported interaction not found"
        ));

        if (!interaction.getGroupId().equals(r.getGroupId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The reported interaction does not belong to this group"
            );
        }

        if (r.getDescription() == null ||
                r.getDescription().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Report description is required"
            );
        }

        r.setInteractionSociale(interaction);
        r.setStatus(ReportStatus.PENDING);
        r.setCreatedAt(LocalDateTime.now());
        r.setModeratorId(null);

        return RR.save(r);
    }

    @Override
    public List<Rapport> getPendingReports() {

        return RR.findByStatusOrderByCreatedAtAsc(
                ReportStatus.PENDING
        );
    }


    @Override
    public Rapport assignModerator(Long reportId, UUID moderatorId) {

        Rapport report = findReport(reportId);

        if (report.getStatus() != ReportStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending reports can be assigned"
            );
        }

        if (moderatorId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Moderator ID is required"
            );
        }

        report.setModeratorId(moderatorId);

        Rapport savedReport = RR.save(report);

        reportEventPublisher.publishReportAssigned(savedReport);

        return savedReport;
    }


    @Override
    public Rapport startInvestigation(
            Long reportId,
            UUID moderatorId) {

        Rapport report = verifyAssignedModerator(
                reportId,
                moderatorId
        );

        if (report.getStatus() != ReportStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending reports can enter investigation"
            );
        }

        report.setStatus(ReportStatus.UNDER_REVIEW);

        return RR.save(report);
    }

    @Override
    public Rapport resolveReport(
            Long reportId,
            UUID moderatorId) {

        Rapport report = verifyAssignedModerator(
                reportId,
                moderatorId
        );

        if (report.getStatus() != ReportStatus.UNDER_REVIEW) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only reports under review can be resolved"
            );
        }

        report.setStatus(ReportStatus.RESOLVED);

        return RR.save(report);
    }

    @Override
    public Rapport rejectReport(
            Long reportId,
            UUID moderatorId) {

        Rapport report = verifyAssignedModerator(
                reportId,
                moderatorId
        );

        if (report.getStatus() != ReportStatus.UNDER_REVIEW) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only reports under review can be rejected"
            );
        }

        report.setStatus(ReportStatus.REJECTED);

        return RR.save(report);
    }

    @Override
    public List<Rapport> getReportsByStudent(UUID studentId) {

        return RR.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Override
    public ModerationStatistics getModerationStatistics() {

        long pending = RR.countByStatus(
                ReportStatus.PENDING
        );

        long underReview = RR.countByStatus(
                ReportStatus.UNDER_REVIEW
        );

        long resolved = RR.countByStatus(
                ReportStatus.RESOLVED
        );

        long rejected = RR.countByStatus(
                ReportStatus.REJECTED
        );

        long total = pending + underReview + resolved + rejected;

        return new ModerationStatistics(
                total,
                pending,
                underReview,
                resolved,
                rejected
        );
    }

    @Override
    public InteractionSociale getReportedContent(Long reportId) {

        Rapport report = findReport(reportId);

        if (report.getInteractionSociale() == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reported content not found"
            );
        }

        return report.getInteractionSociale();
    }

    @Override
    public InteractionSociale hideReportedContent(
            Long reportId,
            UUID moderatorId) {

        Rapport report = verifyAssignedModerator(
                reportId,
                moderatorId
        );

        if (report.getStatus() != ReportStatus.UNDER_REVIEW) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The report must be under review before hiding content"
            );
        }

        InteractionSociale interaction =
                report.getInteractionSociale();

        if (interaction == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reported interaction not found"
            );
        }

        interaction.setStatus(
                tn.esprit.ms5.entity.InteractionStatus.HIDDEN
        );

        return ISR.save(interaction);
    }
}
