package tn.esprit.ms5.service;
import tn.esprit.ms5.entity.Rapport;
import java.util.List;

public interface IrapportService
{
    List<Rapport> retrieveAllRapports();
    Rapport addRapport(Rapport r);
    Rapport updateRapport(Rapport r);
    Rapport retrieveRapport(Long idRapport);
    void removeRapport(Long idRapport);

}
