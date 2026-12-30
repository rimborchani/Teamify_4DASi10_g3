package tn.esprit.ms5.service;
import tn.esprit.ms5.dto.ModerationStatistics;
import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.entity.Rapport;
import java.util.List;
import java.util.UUID;

public interface IrapportService
{
    List<Rapport> retrieveAllRapports();
    Rapport addRapport(Rapport r);
    Rapport updateRapport(Rapport r);
    Rapport retrieveRapport(Long idRapport);
    void removeRapport(Long idRapport);
    Rapport submitReport(Rapport r);
    List<Rapport> getPendingReports();
    Rapport assignModerator(Long reportId, UUID moderatorId);
    Rapport startInvestigation(Long reportId, UUID moderatorId);
    Rapport resolveReport(Long reportId, UUID moderatorId);
    Rapport rejectReport(Long reportId, UUID moderatorId);
    List<Rapport> getReportsByStudent(UUID studentId);
    ModerationStatistics getModerationStatistics();
    InteractionSociale getReportedContent(Long reportId);
    InteractionSociale hideReportedContent(Long reportId, UUID moderatorId);
}
