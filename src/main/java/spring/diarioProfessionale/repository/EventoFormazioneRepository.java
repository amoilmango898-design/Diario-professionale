package spring.diarioProfessionale.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import spring.diarioProfessionale.model.EventoFormazione;
@Repository
public interface EventoFormazioneRepository extends JpaRepository<EventoFormazione, Long> {

	List<EventoFormazione> findByUtente_UsernameOrderByDataInizioDesc(
            String username
    );

    Optional<EventoFormazione> findByIdAndUtente_Username(
            Long id,
            String username
    );
    
    long countByUtente_Username(String username);
}
