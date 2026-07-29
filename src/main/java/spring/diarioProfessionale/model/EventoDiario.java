package spring.diarioProfessionale.model;

import java.time.LocalDate;
import java.util.*;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "eventi_diario")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
public abstract class EventoDiario {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable=false, length=150)
	private String titolo;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(nullable=false)
	private LocalDate dataInizio;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column
	private LocalDate dataFine;
	
	@Column(nullable = false)
	private boolean inCorso;
	
	@Column(nullable=false, length=150)
	private String sede;
	
	@Column(nullable=false, length=150)
	private String localita;
	
	@Column(nullable=false, length=150)
	private String paese;
	
	@Column(columnDefinition = "TEXT")
	private String descrizione;
	
	/*
     * Ogni evento appartiene a un solo utente.
     *
     * Nel database verrà creata la colonna utente_id.
     */
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utente_id", nullable = false)
	private Utente utente;
	
	 /*
     * Un evento può avere zero o più allegati.
     *
     * La colonna evento_id sarà presente nella tabella
     * allegati_evento, non nella tabella eventi_diario.
     */
    @OneToMany(
            mappedBy = "evento",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("dataCaricamento DESC")
    private List<AllegatoEvento> allegati = new ArrayList<>();
    
    public void aggiungiAllegato(AllegatoEvento allegato) {
        allegati.add(allegato);
        allegato.setEvento(this);
    }

    public void rimuoviAllegato(AllegatoEvento allegato) {
        allegati.remove(allegato);
        allegato.setEvento(null);
    }
}
