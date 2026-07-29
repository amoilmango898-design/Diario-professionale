package spring.diarioProfessionale.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

import spring.diarioProfessionale.model.EventoEsperienza;
@Repository
public interface EventoEsperienzaRepository extends JpaRepository<EventoEsperienza, Long>{

	List<EventoEsperienza> findByUtente_UsernameOrderByDataInizioDesc(
            String username
    );

    Optional<EventoEsperienza> findByIdAndUtente_Username(
            Long id,
            String username
    );
    
    long countByUtente_Username(String username);
    
    
}
