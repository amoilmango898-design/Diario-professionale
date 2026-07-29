package spring.diarioProfessionale.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import spring.diarioProfessionale.model.EventoStudio;
@Repository
public interface EventoStudioRepository extends JpaRepository<EventoStudio, Long> {

	List<EventoStudio> findByUtente_UsernameOrderByDataInizioDesc(
            String username
    );

    Optional<EventoStudio> findByIdAndUtente_Username(
            Long id,
            String username
    );
    
    long countByUtente_Username(String username);
}
