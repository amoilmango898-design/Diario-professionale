package spring.diarioProfessionale.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "utenti")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utente {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;
    
    @Column(nullable=false, length=50)
    private String nome;
    
    @Column(nullable=false, length=50)
    private String cognome;
    
    @Column(nullable=false, unique=true, length=16)
    private String codiceFiscale;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate dataNascita;
    
    @Column(nullable = false, length = 100)
    private String luogoNascita;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 1)
    private Sesso sesso;

    @Column(nullable = false, length = 50)
    private String nazionalita;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Ruolo ruolo;
    
    
	
}
