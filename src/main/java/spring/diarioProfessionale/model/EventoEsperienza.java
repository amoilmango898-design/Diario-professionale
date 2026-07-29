package spring.diarioProfessionale.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="eventi_esperienza")
@Getter
@Setter
@NoArgsConstructor
public class EventoEsperienza extends EventoDiario {

	@Column(nullable=false, length=150)
	private String Ruolo;
	
	@Column(nullable=false, length=150)
	private String settore;
	
	@Enumerated(EnumType.STRING)
	@Column(name="tipo_esperienza", nullable=false, length=30 )
	private TipoEsperienza tipoEsperienza;
	
	@Column(name = "tipo_contratto", length = 100)
	private String tipoContratto;
	
}
