package spring.diarioProfessionale.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.diarioProfessionale.model.AllegatoEvento;
import spring.diarioProfessionale.model.EventoDiario;
import spring.diarioProfessionale.repository.EventoDiarioRepository;

@Service
public class AdminEventoService {

    private final EventoDiarioRepository eventoDiarioRepository;
    private final AllegatoService allegatoService;

    public AdminEventoService(
            EventoDiarioRepository eventoDiarioRepository,
            AllegatoService allegatoService) {

        this.eventoDiarioRepository = eventoDiarioRepository;
        this.allegatoService = allegatoService;
    }

    @Transactional
    public void eliminaEvento(EventoDiario evento) {

        /*
         * Creiamo una copia dell'elenco per evitare
         * modifiche concorrenti durante l'eliminazione.
         */
        List<AllegatoEvento> allegati =
                new ArrayList<>(evento.getAllegati());

        /*
         * Elimina sia il file fisico sia il record
         * di ogni allegato.
         */
        for (AllegatoEvento allegato : allegati) {
            allegatoService.eliminaAllegato(allegato);
        }

        /*
         * Dopo aver rimosso gli allegati,
         * elimina l'evento.
         */
        eventoDiarioRepository.delete(evento);
    }
}
