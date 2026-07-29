package spring.diarioProfessionale.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

import spring.diarioProfessionale.model.*;
import spring.diarioProfessionale.repository.*;

@Controller
public class AccessoController {

	@Autowired
	private UtenteRepository ur;

	@Autowired
	private PasswordEncoder pe;

	@Autowired
	private EventoDiarioRepository eventoDiarioRepository;

	@Autowired
	private EventoStudioRepository eventoStudioRepository;

	@Autowired
	private EventoFormazioneRepository eventoFormazioneRepository;

	@Autowired
	private EventoEsperienzaRepository eventoEsperienzaRepository;

	@Autowired
	private AllegatoEventoRepository allegatoEventoRepository;
	

	
	 
	@GetMapping("/")
	public String home() {
		return "index";
	}

	@GetMapping("/login")
	public String login() {

		return "login";
	}

	@GetMapping("/registrazione")
	public String mostraRegistrazione(Model model) {

		model.addAttribute("utente", new Utente());
		model.addAttribute("sessi", Sesso.values());

		return "registrazione";
	}

	/*
	 * Riceve i dati inviati dal form e registra il nuovo utente.
	 */
	@PostMapping("/registrazione")
	public String registraUtente(@ModelAttribute Utente utente, RedirectAttributes redirectAttributes) {

		/*
		 * Controllo username duplicato.
		 */
		if (ur.existsByUsername(utente.getUsername())) {

			redirectAttributes.addFlashAttribute("errore", "Lo username è già utilizzato.");

			return "redirect:/registrazione";
		}

		/*
		 * Controllo email duplicata.
		 */
		if (ur.existsByEmail(utente.getEmail())) {

			redirectAttributes.addFlashAttribute("errore", "L'email è già registrata.");

			return "redirect:/registrazione";
		}

		/*
		 * Controllo codice fiscale duplicato.
		 */
		if (ur.existsByCodiceFiscale(utente.getCodiceFiscale())) {

			redirectAttributes.addFlashAttribute("errore", "Il codice fiscale è già registrato.");

			return "redirect:/registrazione";
		}

		/*
		 * La password non viene salvata in chiaro.
		 */
		utente.setPassword(pe.encode(utente.getPassword()));

		/*
		 * Un utente non può scegliere il proprio ruolo. Ogni nuovo registrato diventa
		 * GUEST.
		 */
		utente.setRuolo(Ruolo.GUEST);

		ur.save(utente);

		redirectAttributes.addFlashAttribute("registrazioneCompletata", "Registrazione completata. Ora puoi accedere.");

		return "redirect:/login";
	}

	@GetMapping("/profilo")
	public String mostraProfilo(Principal principal, Model model) {

		String username = principal.getName();

		Utente utente = ur.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Utente autenticato non trovato: " + username));

		model.addAttribute("utente", utente);

		return "utenti/profilo";
	}

	@GetMapping("/profilo/modifica")
	public String mostraModificaProfilo(Principal principal, Model model) {

		String username = principal.getName();

		Utente utente = ur.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Utente autenticato non trovato: " + username));

		/*
		 * Il browser non deve ricevere l'hash della password.
		 */
		utente.setPassword("");

		model.addAttribute("utente", utente);

		model.addAttribute("sessi", Sesso.values());

		model.addAttribute("modificaPersonale", true);

		return "utenti/form";
	}

	@PostMapping("/profilo/modifica")
	public String modificaProfilo(
	        @ModelAttribute("utente") Utente datiForm,
	        Principal principal,
	        Authentication authentication,
	        HttpServletRequest request,
	        HttpServletResponse response,
	        RedirectAttributes redirectAttributes,
	        Model model) {

	    String usernameAutenticato = principal.getName();

	    Utente utenteEsistente = ur.findByUsername(usernameAutenticato)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: "
	                                    + usernameAutenticato
	                    )
	            );

	    String passwordSalvata = utenteEsistente.getPassword();
	    Ruolo ruoloSalvato = utenteEsistente.getRuolo();

	    String nuovoUsername = datiForm.getUsername().trim();

	    boolean usernameModificato =
	            !usernameAutenticato.equals(nuovoUsername);

	    /*
	     * Verifica che il nuovo username non appartenga
	     * già a un altro utente.
	     */
	    if (usernameModificato
	            && ur.existsByUsername(nuovoUsername)) {

	        datiForm.setPassword("");

	        model.addAttribute("utente", datiForm);
	        model.addAttribute("sessi", Sesso.values());
	        model.addAttribute("modificaPersonale", true);
	        model.addAttribute(
	                "errore",
	                "Lo username scelto è già utilizzato."
	        );

	        return "utenti/form";
	    }

	    /*
	     * Manteniamo l'identità e il ruolo dell'utente
	     * autenticato, senza fidarci dei dati nascosti
	     * inviati dal browser.
	     */
	    datiForm.setId(utenteEsistente.getId());
	    datiForm.setRuolo(ruoloSalvato);
	    datiForm.setUsername(nuovoUsername);

	    if (datiForm.getPassword() == null
	            || datiForm.getPassword().isBlank()) {

	        datiForm.setPassword(passwordSalvata);

	    } else {

	        datiForm.setPassword(
	                pe.encode(datiForm.getPassword())
	        );
	    }

	    try {

	        ur.save(datiForm);

	    } catch (Exception ex) {

	        /*
	         * Non rimandiamo al browser la password salvata
	         * o appena codificata.
	         */
	        datiForm.setPassword("");

	        model.addAttribute("utente", datiForm);
	        model.addAttribute("sessi", Sesso.values());
	        model.addAttribute("modificaPersonale", true);

	        model.addAttribute(
	                "errore",
	                "Impossibile salvare il profilo. "
	                        + "Controlla email, username e codice fiscale."
	        );

	        return "utenti/form";
	    }

	    /*
	     * Lo username è cambiato: chiudiamo la sessione
	     * perché l'autenticazione contiene ancora quello vecchio.
	     */
	    if (usernameModificato) {

	        new SecurityContextLogoutHandler()
	                .logout(
	                        request,
	                        response,
	                        authentication
	                );

	        return "redirect:/login?usernameModificato";
	    }

	    redirectAttributes.addFlashAttribute(
	            "successo",
	            "Profilo aggiornato correttamente."
	    );

	    return "redirect:/profilo";
	}

	@GetMapping("/profilo/dashboard")
	public String mostraDashboardUtente(Principal principal, Model model) {

		String username = principal.getName();

		Utente utente = ur.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Utente autenticato non trovato: " + username));

		long totaleEventi = eventoDiarioRepository.countByUtente_Username(username);

		long totaleStudio = eventoStudioRepository.countByUtente_Username(username);

		long totaleFormazione = eventoFormazioneRepository.countByUtente_Username(username);

		long totaleEsperienze = eventoEsperienzaRepository.countByUtente_Username(username);

		long totaleAllegati = allegatoEventoRepository.countByEvento_Utente_Username(username);

		List<EventoDiario> ultimiEventi = eventoDiarioRepository.findByUtente_UsernameOrderByDataInizioDesc(username)
				.stream().limit(5).toList();

		/*
		 * Completamento iniziale del percorso:
		 *
		 * 20% dati personali; 20% almeno uno studio; 20% almeno una formazione; 20%
		 * almeno un'esperienza; 20% almeno un allegato.
		 */
		int completamentoProfilo = 20;

		if (totaleStudio > 0) {
			completamentoProfilo += 20;
		}

		if (totaleFormazione > 0) {
			completamentoProfilo += 20;
		}

		if (totaleEsperienze > 0) {
			completamentoProfilo += 20;
		}

		if (totaleAllegati > 0) {
			completamentoProfilo += 20;
		}

		model.addAttribute("utente", utente);
		model.addAttribute("totaleEventi", totaleEventi);
		model.addAttribute("totaleStudio", totaleStudio);
		model.addAttribute("totaleFormazione", totaleFormazione);
		model.addAttribute("totaleEsperienze", totaleEsperienze);
		model.addAttribute("totaleAllegati", totaleAllegati);
		model.addAttribute("ultimiEventi", ultimiEventi);
		model.addAttribute("completamentoProfilo", completamentoProfilo);

		return "utenti/dashboard";
	}
}
