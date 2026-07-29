package spring.diarioProfessionale.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import spring.diarioProfessionale.model.AllegatoEvento;

@Repository
public interface AllegatoEventoRepository extends JpaRepository<AllegatoEvento, Long>{
	 /*
     * Recupera tutti gli allegati di un evento.
     */
    List<AllegatoEvento> findByEvento_IdOrderByDataCaricamentoDesc(
            Long eventoId
    );

    /*
     * Recupera un allegato verificando anche
     * il proprietario dell'evento.
     */
    Optional<AllegatoEvento>
            findByIdAndEvento_Utente_Username(
                    Long id,
                    String username
            );

    /*
     * Recupera un allegato verificando:
     * - ID allegato;
     * - ID evento;
     * - proprietario dell'evento.
     */
    Optional<AllegatoEvento>
            findByIdAndEvento_IdAndEvento_Utente_Username(
                    Long id,
                    Long eventoId,
                    String username
            );
    
    long countByEvento_Utente_Username(String username);
}
