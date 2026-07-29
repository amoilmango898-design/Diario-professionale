package spring.diarioProfessionale.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import spring.diarioProfessionale.model.EventoDiario;

@Repository
public interface EventoDiarioRepository extends JpaRepository<EventoDiario, Long> {

	 /*
     * Recupera tutti gli eventi di un utente,
     * ordinati dal più recente.
     */
    List<EventoDiario> findByUtente_UsernameOrderByDataInizioDesc(
            String username
    );

    /*
     * Recupera un evento soltanto se appartiene
     * all'utente autenticato.
     */
    Optional<EventoDiario> findByIdAndUtente_Username(
            Long id,
            String username
    );

    /*
     * Utile per verificare rapidamente
     * la proprietà di un evento.
     */
    boolean existsByIdAndUtente_Username(
            Long id,
            String username
    );
    
    List<EventoDiario> findByUtente_IdOrderByDataInizioDesc(
            Long utenteId
    );
    
    Optional<EventoDiario> findByIdAndUtente_Id(
            Long eventoId,
            Long utenteId
    );
    
    long countByUtente_Username(String username);
}
