package tn.esprit.ms5.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.ms5.entity.Rapport;
import tn.esprit.ms5.repository.RapportRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RapportService implements IrapportService
{
    final RapportRepository RR;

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
}
