package spring.diarioProfessionale.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="allegati_evento")
@Getter
@Setter
@NoArgsConstructor
public class AllegatoEvento {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false, length = 150)
	    private String titolo;

	    @Column(length = 500)
	    private String descrizione;

	    @Column(
	            name = "nome_file_originale",
	            nullable = false,
	            length = 255
	    )
	    private String nomeFileOriginale;

	    @Column(
	            name = "nome_file_salvato",
	            nullable = false,
	            unique = true,
	            length = 255
	    )
	    private String nomeFileSalvato;

	    @Column(
	            name = "tipo_file",
	            nullable = false,
	            length = 100
	    )
	    private String tipoFile;

	    @Column(nullable = false)
	    private Long dimensione;

	    @Column(name = "data_caricamento", nullable = false)
	    private LocalDateTime dataCaricamento;

	    /*
	     * Ogni allegato appartiene a un solo evento.
	     *
	     * Questa relazione crea la colonna evento_id
	     * nella tabella allegati_evento.
	     */
	    @ManyToOne(fetch = FetchType.LAZY, optional = false)
	    @JoinColumn(name = "evento_id", nullable = false)
	    private EventoDiario evento;

	    @PrePersist
	    private void impostaDataCaricamento() {

	        if (dataCaricamento == null) {
	            dataCaricamento = LocalDateTime.now();
	        }
	    }
}
