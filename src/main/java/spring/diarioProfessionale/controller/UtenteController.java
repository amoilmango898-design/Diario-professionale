package spring.diarioProfessionale.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import spring.diarioProfessionale.model.*;
import spring.diarioProfessionale.repository.UtenteRepository;
import java.security.Principal;
import java.util.Comparator;
import java.util.List;

@Controller
public class UtenteController {

	@Autowired
	private UtenteRepository ur;

	@Autowired
	private PasswordEncoder pe;

	@GetMapping("/lista")
	public String listaUtenti(Principal principal, Model model) {

		List<Utente> utenti = ur.findAll().stream()
				.sorted(Comparator.comparing(Utente::getCognome, String.CASE_INSENSITIVE_ORDER)
						.thenComparing(Utente::getNome, String.CASE_INSENSITIVE_ORDER))
				.toList();

		model.addAttribute("utenti", utenti);

		model.addAttribute("adminUsername", principal.getName());

		return "utenti/lista";
	}

	/*
	 * Mostra il form vuoto per inserire un nuovo utente.
	 */
	@GetMapping("/nuovo")
	public String mostraFormInserimento(Principal principal, Model model) {

		model.addAttribute("utente", new Utente());

		model.addAttribute("sessi", Sesso.values());

		model.addAttribute("ruoli", Ruolo.values());

		model.addAttribute("modificaPersonale", false);

		model.addAttribute("adminUsername", principal.getName());

		return "utenti/form";
	}

	/*
	 * Salva un nuovo utente oppure modifica un utente esistente.
	 */
	@PostMapping("/salva")
	public String salvaUtente(@ModelAttribute Utente utente) {

		/*
		 * Creazione di un nuovo utente da parte dell'admin.
		 */
		if (utente.getId() == null) {

			utente.setPassword(pe.encode(utente.getPassword()));

			/*
			 * Se per qualche motivo il ruolo non viene inviato, assegniamo GUEST come
			 * valore predefinito.
			 */
			if (utente.getRuolo() == null) {
				utente.setRuolo(Ruolo.GUEST);
			}
		}

		/*
		 * Modifica di un utente esistente da parte dell'admin.
		 */
		else {

			Utente utenteEsistente = ur.findById(utente.getId())
					.orElseThrow(() -> new IllegalArgumentException("Utente non trovato con id: " + utente.getId()));

			/*
			 * Se la password è vuota, manteniamo quella attuale.
			 */
			if (utente.getPassword() == null || utente.getPassword().isBlank()) {

				utente.setPassword(utenteEsistente.getPassword());
			} else {

				utente.setPassword(pe.encode(utente.getPassword()));
			}

			/*
			 * Se il ruolo non è stato inviato, manteniamo quello precedente.
			 */
			if (utente.getRuolo() == null) {
				utente.setRuolo(utenteEsistente.getRuolo());
			}
		}

		ur.save(utente);

		return "redirect:/lista";
	}

	/*
	 * Recupera l'utente dal database e popola automaticamente il form di modifica.
	 */
	@GetMapping("/modifica/{id}")
	public String mostraFormModifica(@PathVariable Long id, Principal principal, Model model) {

		Utente utente = ur.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Utente non trovato con id: " + id));

		/*
		 * Non inviare al browser l'hash BCrypt. Il POST dovrà mantenere la vecchia
		 * password quando questo campo resta vuoto.
		 */
		utente.setPassword("");

		model.addAttribute("utente", utente);

		model.addAttribute("sessi", Sesso.values());

		model.addAttribute("ruoli", Ruolo.values());

		model.addAttribute("modificaPersonale", false);

		model.addAttribute("adminUsername", principal.getName());

		return "utenti/form";
	}

	/*
	 * Elimina un utente tramite il suo ID.
	 */
	@PostMapping("/elimina/{id}")
	public String eliminaUtente(@PathVariable Long id) {

		ur.deleteById(id);

		return "redirect:/lista";
	}

}
