package spring.diarioProfessionale.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="eventi_formazione")
@Getter
@Setter
@NoArgsConstructor
public class EventoFormazione extends EventoDiario {
	
	@Column(name = "durata_ore")
	private Integer durataOre;
	
	@Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
	private ModalitaFormazione modalita;
	
	@Column(name = "certificazione_ottenuta", nullable = false)
	private boolean certificazioneOttenuta;
	
	@Column(name = "codice_certificazione", length = 100)
	private String codiceCertificazione;
}
