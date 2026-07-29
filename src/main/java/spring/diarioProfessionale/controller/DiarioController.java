package spring.diarioProfessionale.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import spring.diarioProfessionale.model.EventoDiario;
import spring.diarioProfessionale.model.EventoEsperienza;
import spring.diarioProfessionale.model.EventoFormazione;
import spring.diarioProfessionale.model.EventoStudio;
import spring.diarioProfessionale.model.ModalitaFormazione;
import spring.diarioProfessionale.model.TipoEsperienza;
import spring.diarioProfessionale.model.TipoTitoloStudio;
import spring.diarioProfessionale.model.Utente;
import spring.diarioProfessionale.repository.*;

@Controller
public class DiarioController {

	@Autowired
	private EventoDiarioRepository edr;

	@Autowired
	private EventoStudioRepository esr;

	@Autowired
	private EventoFormazioneRepository efr;

	@Autowired
	private EventoEsperienzaRepository eer;

	@Autowired
	private UtenteRepository ur;

	/*
	 * Mostra tutti gli eventi appartenenti all'utente autenticato.
	 */
	@GetMapping("/profilo/diario")
	public String mostraDiario(
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    List<EventoDiario> eventi =
	            edr.findByUtente_UsernameOrderByDataInizioDesc(username);

	    model.addAttribute("utente", utente);
	    model.addAttribute("eventi", eventi);

	    return "diario/lista";
	}

	/*
	 * Mostra il form vuoto per aggiungere un evento di studio.
	 */
	@GetMapping("/profilo/diario/studio/nuovo")
	public String mostraFormStudio(
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute(
	            "eventoStudio",
	            new EventoStudio()
	    );

	    model.addAttribute(
	            "tipiTitoloStudio",
	            TipoTitoloStudio.values()
	    );

	    model.addAttribute(
	            "utente",
	            utente
	    );

	    return "diario/studio-form";
	}

	/*
	 * Salva un nuovo evento di studio.
	 */
	@PostMapping("/profilo/diario/studio/salva")
	public String salvaStudio(@ModelAttribute EventoStudio eventoForm, Principal principal,
			RedirectAttributes redirectAttributes) {

		String username = principal.getName();

		Utente utente = ur.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Utente autenticato non trovato: " + username));

		/*
		 * Controllo date.
		 */
		if (eventoForm.getDataFine() != null && eventoForm.getDataInizio() != null
				&& eventoForm.getDataFine().isBefore(eventoForm.getDataInizio())) {

			redirectAttributes.addFlashAttribute("errore",
					"La data di fine non può essere precedente alla data di inizio.");

			if (eventoForm.getId() == null) {
				return "redirect:/profilo/diario/studio/nuovo";
			}

			return "redirect:/profilo/diario/studio/modifica/" + eventoForm.getId();
		}

		/*
		 * Se l'evento è ancora in corso, la data di fine viene eliminata.
		 */
		if (eventoForm.isInCorso()) {
			eventoForm.setDataFine(null);
		}

		/*
		 * NUOVO EVENTO
		 */
		if (eventoForm.getId() == null) {

			eventoForm.setUtente(utente);

			esr.save(eventoForm);

			redirectAttributes.addFlashAttribute("successo", "Evento di studio aggiunto correttamente.");
		}

		/*
		 * MODIFICA EVENTO ESISTENTE
		 */
		else {

			EventoStudio eventoEsistente = esr.findByIdAndUtente_Username(eventoForm.getId(), username)
					.orElseThrow(() -> new IllegalArgumentException(
							"Evento di studio non trovato o non autorizzato: " + eventoForm.getId()));

			eventoEsistente.setTitolo(eventoForm.getTitolo());

			eventoEsistente.setDataInizio(eventoForm.getDataInizio());

			eventoEsistente.setDataFine(eventoForm.getDataFine());

			eventoEsistente.setInCorso(eventoForm.isInCorso());

			eventoEsistente.setSede(eventoForm.getSede());

			eventoEsistente.setLocalita(eventoForm.getLocalita());

			eventoEsistente.setPaese(eventoForm.getPaese());

			eventoEsistente.setDescrizione(eventoForm.getDescrizione());

			eventoEsistente.setTipoTitoloStudio(eventoForm.getTipoTitoloStudio());

			eventoEsistente.setIndirizzoStudio(eventoForm.getIndirizzoStudio());

			eventoEsistente.setVotoFinale(eventoForm.getVotoFinale());

			esr.save(eventoEsistente);

			redirectAttributes.addFlashAttribute("successo", "Evento di studio modificato correttamente.");
		}

		return "redirect:/profilo/diario";
	}

	@GetMapping("/profilo/diario/studio/modifica/{id}")
	public String mostraModificaStudio(
	        @PathVariable Long id,
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    EventoStudio eventoStudio = esr
	            .findByIdAndUtente_Username(id, username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Evento di studio non trovato o non autorizzato: " + id
	                    )
	            );

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute(
	            "eventoStudio",
	            eventoStudio
	    );

	    model.addAttribute(
	            "tipiTitoloStudio",
	            TipoTitoloStudio.values()
	    );

	    model.addAttribute(
	            "utente",
	            utente
	    );

	    return "diario/studio-form";
	}

	@GetMapping("/profilo/diario/{id}")
	public String mostraDettaglioEvento(
	        @PathVariable Long id,
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    EventoDiario evento = edr
	            .findByIdAndUtente_Username(id, username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Evento non trovato o non autorizzato: " + id
	                    )
	            );

	    Utente utente = ur
	            .findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute("evento", evento);
	    model.addAttribute("utente", utente);

	    return "diario/dettaglio";
	}

	@PostMapping("/profilo/diario/studio/elimina/{id}")
	public String eliminaStudio(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {

		String username = principal.getName();

		EventoStudio eventoStudio = esr.findByIdAndUtente_Username(id, username).orElseThrow(
				() -> new IllegalArgumentException("Evento di studio non trovato o non autorizzato: " + id));

		esr.delete(eventoStudio);

		redirectAttributes.addFlashAttribute("successo", "Evento di studio eliminato correttamente.");

		return "redirect:/profilo/diario";
	}

	@GetMapping("/profilo/diario/formazione/nuovo")
	public String mostraFormFormazione(
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute(
	            "eventoFormazione",
	            new EventoFormazione()
	    );

	    model.addAttribute(
	            "modalitaFormazione",
	            ModalitaFormazione.values()
	    );

	    model.addAttribute(
	            "utente",
	            utente
	    );

	    return "diario/formazione-form";
	}

	@PostMapping("/profilo/diario/formazione/salva")
	public String salvaFormazione(@ModelAttribute EventoFormazione eventoForm, Principal principal,
			RedirectAttributes redirectAttributes) {

		String username = principal.getName();

		Utente utente = ur.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Utente autenticato non trovato: " + username));

		if (eventoForm.getDataFine() != null && eventoForm.getDataInizio() != null
				&& eventoForm.getDataFine().isBefore(eventoForm.getDataInizio())) {

			redirectAttributes.addFlashAttribute("errore",
					"La data di fine non può essere precedente alla data di inizio.");

			if (eventoForm.getId() == null) {
				return "redirect:/profilo/diario/formazione/nuovo";
			}

			return "redirect:/profilo/diario/formazione/modifica/" + eventoForm.getId();
		}

		if (eventoForm.isInCorso()) {
			eventoForm.setDataFine(null);
		}

		if (!eventoForm.isCertificazioneOttenuta()) {
			eventoForm.setCodiceCertificazione(null);
		}

		if (eventoForm.getId() == null) {

			eventoForm.setUtente(utente);

			efr.save(eventoForm);

			redirectAttributes.addFlashAttribute("successo", "Evento di formazione aggiunto correttamente.");

		} else {

			EventoFormazione eventoEsistente = efr.findByIdAndUtente_Username(eventoForm.getId(), username)
					.orElseThrow(() -> new IllegalArgumentException(
							"Evento di formazione non trovato o non autorizzato: " + eventoForm.getId()));

			eventoEsistente.setTitolo(eventoForm.getTitolo());
			eventoEsistente.setDataInizio(eventoForm.getDataInizio());
			eventoEsistente.setDataFine(eventoForm.getDataFine());
			eventoEsistente.setInCorso(eventoForm.isInCorso());
			eventoEsistente.setSede(eventoForm.getSede());
			eventoEsistente.setLocalita(eventoForm.getLocalita());
			eventoEsistente.setPaese(eventoForm.getPaese());
			eventoEsistente.setDescrizione(eventoForm.getDescrizione());

			eventoEsistente.setDurataOre(eventoForm.getDurataOre());
			eventoEsistente.setModalita(eventoForm.getModalita());
			eventoEsistente.setCertificazioneOttenuta(eventoForm.isCertificazioneOttenuta());
			eventoEsistente.setCodiceCertificazione(eventoForm.getCodiceCertificazione());

			efr.save(eventoEsistente);

			redirectAttributes.addFlashAttribute("successo", "Evento di formazione modificato correttamente.");
		}

		return "redirect:/profilo/diario";
	}

	
	@GetMapping("/profilo/diario/formazione/modifica/{id}")
	public String mostraModificaFormazione(
	        @PathVariable Long id,
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    EventoFormazione eventoFormazione = efr
	            .findByIdAndUtente_Username(id, username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Evento di formazione non trovato o non autorizzato: " + id
	                    )
	            );

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute(
	            "eventoFormazione",
	            eventoFormazione
	    );

	    model.addAttribute(
	            "modalitaFormazione",
	            ModalitaFormazione.values()
	    );

	    model.addAttribute(
	            "utente",
	            utente
	    );

	    return "diario/formazione-form";
	}

	@PostMapping("/profilo/diario/formazione/elimina/{id}")
	public String eliminaFormazione(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {

		String username = principal.getName();

		EventoFormazione eventoFormazione = efr.findByIdAndUtente_Username(id, username).orElseThrow(
				() -> new IllegalArgumentException("Evento di formazione non trovato o non autorizzato: " + id));

		efr.delete(eventoFormazione);

		redirectAttributes.addFlashAttribute("successo", "Evento di formazione eliminato correttamente.");

		return "redirect:/profilo/diario";
	}

	@GetMapping("/profilo/diario/esperienza/nuovo")
	public String mostraFormEsperienza(
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute(
	            "eventoEsperienza",
	            new EventoEsperienza()
	    );

	    model.addAttribute(
	            "tipiEsperienza",
	            TipoEsperienza.values()
	    );

	    model.addAttribute(
	            "utente",
	            utente
	    );

	    return "diario/esperienza-form";
	}

	@PostMapping("/profilo/diario/esperienza/salva")
	public String salvaEsperienza(@ModelAttribute EventoEsperienza eventoForm, Principal principal,
			RedirectAttributes redirectAttributes) {

		String username = principal.getName();

		Utente utente = ur.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("Utente autenticato non trovato: " + username));

		if (eventoForm.getDataFine() != null && eventoForm.getDataInizio() != null
				&& eventoForm.getDataFine().isBefore(eventoForm.getDataInizio())) {

			redirectAttributes.addFlashAttribute("errore",
					"La data di fine non può essere precedente alla data di inizio.");

			if (eventoForm.getId() == null) {
				return "redirect:/profilo/diario/esperienza/nuovo";
			}

			return "redirect:/profilo/diario/esperienza/modifica/" + eventoForm.getId();
		}

		if (eventoForm.isInCorso()) {
			eventoForm.setDataFine(null);
		}

		if (eventoForm.getId() == null) {

			eventoForm.setUtente(utente);

			eer.save(eventoForm);

			redirectAttributes.addFlashAttribute("successo", "Esperienza aggiunta correttamente.");

		} else {

			EventoEsperienza eventoEsistente = eer.findByIdAndUtente_Username(eventoForm.getId(), username)
					.orElseThrow(() -> new IllegalArgumentException(
							"Esperienza non trovata o non autorizzata: " + eventoForm.getId()));

			eventoEsistente.setTitolo(eventoForm.getTitolo());
			eventoEsistente.setDataInizio(eventoForm.getDataInizio());
			eventoEsistente.setDataFine(eventoForm.getDataFine());
			eventoEsistente.setInCorso(eventoForm.isInCorso());
			eventoEsistente.setSede(eventoForm.getSede());
			eventoEsistente.setLocalita(eventoForm.getLocalita());
			eventoEsistente.setPaese(eventoForm.getPaese());
			eventoEsistente.setDescrizione(eventoForm.getDescrizione());

			eventoEsistente.setRuolo(eventoForm.getRuolo());
			eventoEsistente.setSettore(eventoForm.getSettore());
			eventoEsistente.setTipoEsperienza(eventoForm.getTipoEsperienza());
			eventoEsistente.setTipoContratto(eventoForm.getTipoContratto());

			eer.save(eventoEsistente);

			redirectAttributes.addFlashAttribute("successo", "Esperienza modificata correttamente.");
		}

		return "redirect:/profilo/diario";
	}

	@GetMapping("/profilo/diario/esperienza/modifica/{id}")
	public String mostraModificaEsperienza(
	        @PathVariable Long id,
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    EventoEsperienza eventoEsperienza = eer
	            .findByIdAndUtente_Username(id, username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Esperienza non trovata o non autorizzata: " + id
	                    )
	            );

	    Utente utente = ur.findByUsername(username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Utente autenticato non trovato: " + username
	                    )
	            );

	    model.addAttribute(
	            "eventoEsperienza",
	            eventoEsperienza
	    );

	    model.addAttribute(
	            "tipiEsperienza",
	            TipoEsperienza.values()
	    );

	    model.addAttribute(
	            "utente",
	            utente
	    );

	    return "diario/esperienza-form";
	}
	
	@PostMapping("/profilo/diario/esperienza/elimina/{id}")
	public String eliminaEsperienza(
	        @PathVariable Long id,
	        Principal principal,
	        RedirectAttributes redirectAttributes) {

	    String username = principal.getName();

	    EventoEsperienza eventoEsperienza = eer
	            .findByIdAndUtente_Username(id, username)
	            .orElseThrow(() ->
	                    new IllegalArgumentException(
	                            "Esperienza non trovata o non autorizzata: " + id
	                    )
	            );

	    eer.delete(eventoEsperienza);

	    redirectAttributes.addFlashAttribute(
	            "successo",
	            "Esperienza eliminata correttamente."
	    );

	    return "redirect:/profilo/diario";
	}
}
