package spring.diarioProfessionale.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="eventi_studio")
@Getter
@Setter
@NoArgsConstructor
public class EventoStudio extends EventoDiario {

	@Enumerated(EnumType.STRING)
    @Column(
            name = "tipo_titolo_studio",
            nullable = false,
            length = 40
    )
    private TipoTitoloStudio tipoTitoloStudio;
	
	@Column(name = "indirizzo_studio", length = 150)
    private String indirizzoStudio;

    /*
     * String perché il voto può avere formati differenti:
     * 90/100, 105/110, Ottimo ecc.
     */
    @Column(name = "voto_finale", length = 30)
    private String votoFinale;
}
