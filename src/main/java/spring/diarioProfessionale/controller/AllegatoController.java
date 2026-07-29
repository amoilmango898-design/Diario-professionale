package spring.diarioProfessionale.controller;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.security.Principal;

import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import spring.diarioProfessionale.model.AllegatoEvento;
import spring.diarioProfessionale.model.EventoDiario;
import spring.diarioProfessionale.model.Utente;
import spring.diarioProfessionale.repository.AllegatoEventoRepository;
import spring.diarioProfessionale.repository.EventoDiarioRepository;
import spring.diarioProfessionale.repository.UtenteRepository;
import spring.diarioProfessionale.service.AllegatoService;

@Controller
public class AllegatoController {

	private final EventoDiarioRepository eventoDiarioRepository;
	private final AllegatoService allegatoService;
	private final AllegatoEventoRepository allegatoRepository;
	private final UtenteRepository utenteRepository;

	
	public AllegatoController(
	        EventoDiarioRepository eventoDiarioRepository,
	        AllegatoEventoRepository allegatoRepository,
	        AllegatoService allegatoService,
	        UtenteRepository utenteRepository) {

	    this.eventoDiarioRepository = eventoDiarioRepository;
	    this.allegatoRepository = allegatoRepository;
	    this.allegatoService = allegatoService;
	    this.utenteRepository = utenteRepository;
	}

	@PostMapping("/profilo/diario/{eventoId}/allegati")
	public String caricaAllegato(@PathVariable Long eventoId, @RequestParam String titolo,
			@RequestParam(required = false) String descrizione, @RequestParam("file") MultipartFile file,
			Principal principal, RedirectAttributes redirectAttributes) {

		String username = principal.getName();

		EventoDiario evento = eventoDiarioRepository.findByIdAndUtente_Username(eventoId, username)
				.orElseThrow(() -> new IllegalArgumentException("Evento non trovato o non autorizzato: " + eventoId));

		try {

			allegatoService.salvaAllegato(evento, titolo, descrizione, file);

			redirectAttributes.addFlashAttribute("successo", "Allegato caricato correttamente.");

		} catch (IllegalArgumentException | IllegalStateException e) {

			redirectAttributes.addFlashAttribute("errore", e.getMessage());
		}

		return "redirect:/profilo/diario/" + eventoId;
	}

	@GetMapping("/profilo/diario/allegati/{id}/visualizza")
	public ResponseEntity<Resource> visualizzaAllegato(@PathVariable Long id, Principal principal) {

		String username = principal.getName();

		AllegatoEvento allegato = allegatoRepository.findByIdAndEvento_Utente_Username(id, username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Allegato non trovato"));

		Path percorsoFile;

		try {
			percorsoFile = allegatoService.recuperaFile(allegato);
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
		}

		Resource risorsa;

		try {
			risorsa = new UrlResource(percorsoFile.toUri());
		} catch (MalformedURLException e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Impossibile leggere il file", e);
		}

		MediaType tipoContenuto;

		try {
			tipoContenuto = MediaType.parseMediaType(allegato.getTipoFile());
		} catch (Exception e) {
			tipoContenuto = MediaType.APPLICATION_OCTET_STREAM;
		}

		String nomeOriginale = allegato.getNomeFileOriginale().replace("\"", "");

		return ResponseEntity.ok().contentType(tipoContenuto)
				.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nomeOriginale + "\"").body(risorsa);
	}
	
	@PostMapping("/profilo/diario/allegati/{id}/elimina")
	public String eliminaAllegato(
	        @PathVariable Long id,
	        Principal principal,
	        RedirectAttributes redirectAttributes) {

	    String username = principal.getName();

	    AllegatoEvento allegato = allegatoRepository
	            .findByIdAndEvento_Utente_Username(id, username)
	            .orElseThrow(() ->
	                    new ResponseStatusException(
	                            HttpStatus.NOT_FOUND,
	                            "Allegato non trovato"
	                    )
	            );

	    Long eventoId = allegato.getEvento().getId();

	    try {

	        allegatoService.eliminaAllegato(allegato);

	        redirectAttributes.addFlashAttribute(
	                "successo",
	                "Allegato eliminato correttamente."
	        );

	    } catch (IllegalArgumentException | IllegalStateException e) {

	        redirectAttributes.addFlashAttribute(
	                "errore",
	                e.getMessage()
	        );
	    }

	    return "redirect:/profilo/diario/" + eventoId;
	}
	
	@GetMapping("/profilo/diario/allegati/{id}/modifica")
	public String mostraModificaAllegato(
	        @PathVariable Long id,
	        Principal principal,
	        Model model) {

	    String username = principal.getName();

	    AllegatoEvento allegato = allegatoRepository
	            .findByIdAndEvento_Utente_Username(id, username)
	            .orElseThrow(() ->
	                    new ResponseStatusException(
	                            HttpStatus.NOT_FOUND,
	                            "Allegato non trovato"
	                    )
	            );

	    Utente utente = utenteRepository
	            .findByUsername(username)
	            .orElseThrow(() ->
	                    new ResponseStatusException(
	                            HttpStatus.NOT_FOUND,
	                            "Utente autenticato non trovato"
	                    )
	            );

	    model.addAttribute("allegato", allegato);
	    model.addAttribute("utente", utente);

	    return "diario/allegato-form";
	}
	
	@PostMapping("/profilo/diario/allegati/{id}/modifica")
	public String modificaAllegato(
	        @PathVariable Long id,
	        @RequestParam String titolo,
	        @RequestParam(required = false) String descrizione,
	        @RequestParam(
	                name = "file",
	                required = false
	        ) MultipartFile file,
	        Principal principal,
	        RedirectAttributes redirectAttributes) {

	    String username = principal.getName();

	    AllegatoEvento allegato = allegatoRepository
	            .findByIdAndEvento_Utente_Username(
	                    id,
	                    username
	            )
	            .orElseThrow(() ->
	                    new ResponseStatusException(
	                            HttpStatus.NOT_FOUND,
	                            "Allegato non trovato"
	                    )
	            );

	    Long eventoId = allegato.getEvento().getId();

	    try {

	        allegatoService.modificaAllegato(
	                allegato,
	                titolo,
	                descrizione,
	                file
	        );

	        redirectAttributes.addFlashAttribute(
	                "successo",
	                "Allegato modificato correttamente."
	        );

	        return "redirect:/profilo/diario/"
	                + eventoId;

	    } catch (IllegalArgumentException
	             | IllegalStateException e) {

	        redirectAttributes.addFlashAttribute(
	                "errore",
	                e.getMessage()
	        );

	        return "redirect:/profilo/diario/allegati/"
	                + id + "/modifica";
	    }
	}
}
