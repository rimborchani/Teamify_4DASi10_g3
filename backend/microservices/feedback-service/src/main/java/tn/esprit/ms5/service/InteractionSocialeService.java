package tn.esprit.ms5.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.ms5.entity.InteractionSociale;
import tn.esprit.ms5.repository.InteractionSocialeRepository;

import java.util.List;


@Service
@RequiredArgsConstructor
public class InteractionSocialeService implements IinteractionSocialeService
{
    final InteractionSocialeRepository ISR;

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
}
