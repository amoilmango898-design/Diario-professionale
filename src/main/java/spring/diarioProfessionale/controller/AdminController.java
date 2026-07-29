package spring.diarioProfessionale.controller;

import java.util.List;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import java.security.Principal;
import java.util.Comparator;

import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import spring.diarioProfessionale.model.*;
import spring.diarioProfessionale.repository.*;
import spring.diarioProfessionale.service.*;

@Controller
public class AdminController {

	private final AllegatoEventoRepository allegatoRepository;
	private final AllegatoService allegatoService;
	private final AdminEventoService adminEventoService;
    private final UtenteRepository utenteRepository;
    private final EventoDiarioRepository eventoDiarioRepository;

    public AdminController(
            UtenteRepository utenteRepository,
            EventoDiarioRepository eventoDiarioRepository,
            AllegatoEventoRepository allegatoRepository,
            AllegatoService allegatoService,
            AdminEventoService adminEventoService) {

        this.utenteRepository = utenteRepository;
        this.eventoDiarioRepository = eventoDiarioRepository;
        this.allegatoRepository = allegatoRepository;
        this.allegatoService = allegatoService;
        this.adminEventoService = adminEventoService;
    }

    @GetMapping("/admin/utenti/{id}")
    public String dettaglioUtente(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Utente utente = utenteRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Utente non trovato"
                        )
                );

        List<EventoDiario> eventi =
                eventoDiarioRepository
                        .findByUtente_IdOrderByDataInizioDesc(id);

        long numeroStudio = eventi.stream()
                .filter(EventoStudio.class::isInstance)
                .count();

        long numeroFormazione = eventi.stream()
                .filter(EventoFormazione.class::isInstance)
                .count();

        long numeroEsperienze = eventi.stream()
                .filter(EventoEsperienza.class::isInstance)
                .count();

        long numeroAllegati = eventi.stream()
                .mapToLong(evento -> evento.getAllegati().size())
                .sum();

        model.addAttribute(
                "adminUsername",
                principal.getName()
        );

        model.addAttribute(
                "utente",
                utente
        );

        model.addAttribute(
                "eventi",
                eventi
        );

        model.addAttribute(
                "numeroEventi",
                eventi.size()
        );

        model.addAttribute(
                "numeroStudio",
                numeroStudio
        );

        model.addAttribute(
                "numeroFormazione",
                numeroFormazione
        );

        model.addAttribute(
                "numeroEsperienze",
                numeroEsperienze
        );

        model.addAttribute(
                "numeroAllegati",
                numeroAllegati
        );

        return "admin/utente-dettaglio";
    }
    
    @GetMapping("/admin/utenti/{utenteId}/eventi/{eventoId}")
    public String dettaglioEvento(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            Principal principal,
            Model model) {

        Utente utente = utenteRepository
                .findById(utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Utente non trovato"
                        )
                );

        EventoDiario evento = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        model.addAttribute(
                "adminUsername",
                principal.getName()
        );

        model.addAttribute(
                "utente",
                utente
        );

        model.addAttribute(
                "evento",
                evento
        );

        return "admin/evento-dettaglio";
    }
    
    @GetMapping("/admin/allegati/{id}/visualizza")
    public ResponseEntity<Resource> visualizzaAllegato(
            @PathVariable Long id) {

        AllegatoEvento allegato = allegatoRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Allegato non trovato"
                        )
                );

        Path percorsoFile;

        try {

            percorsoFile = allegatoService.recuperaFile(allegato);

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    e.getMessage()
            );
        }

        Resource risorsa;

        try {

            risorsa = new UrlResource(percorsoFile.toUri());

        } catch (MalformedURLException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Impossibile leggere il file",
                    e
            );
        }

        if (!risorsa.exists() || !risorsa.isReadable()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "File non disponibile"
            );
        }

        MediaType tipoContenuto;

        try {

            tipoContenuto = MediaType.parseMediaType(
                    allegato.getTipoFile()
            );

        } catch (Exception e) {

            tipoContenuto = MediaType.APPLICATION_OCTET_STREAM;
        }

        String contentDisposition = ContentDisposition
                .inline()
                .filename(
                        allegato.getNomeFileOriginale(),
                        StandardCharsets.UTF_8
                )
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(tipoContenuto)
                .contentLength(allegato.getDimensione())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition
                )
                .body(risorsa);
    }
    
    @GetMapping("/admin/allegati/{id}/modifica")
    public String mostraModificaAllegato(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        AllegatoEvento allegato = allegatoRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Allegato non trovato"
                        )
                );

        /*
         * Verifica anche che evento e utente associati esistano.
         * Questi dati sono necessari per i collegamenti del template.
         */
        EventoDiario evento = allegato.getEvento();

        if (evento == null || evento.getUtente() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "L'allegato non è associato correttamente a un evento"
            );
        }

        model.addAttribute(
                "adminUsername",
                principal.getName()
        );

        model.addAttribute(
                "allegato",
                allegato
        );

        return "admin/allegato-form";
    }
    
    @PostMapping("/admin/allegati/{id}/modifica")
    public String modificaAllegato(
            @PathVariable Long id,
            @RequestParam String titolo,
            @RequestParam(required = false) String descrizione,
            @RequestParam(
                    name = "file",
                    required = false
            ) MultipartFile file,
            RedirectAttributes redirectAttributes) {

        AllegatoEvento allegato = allegatoRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Allegato non trovato"
                        )
                );

        if (allegato.getEvento() == null
                || allegato.getEvento().getUtente() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "L'allegato non è associato correttamente a un evento"
            );
        }

        Long eventoId =
                allegato.getEvento().getId();

        Long utenteId =
                allegato.getEvento().getUtente().getId();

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

            return "redirect:/admin/utenti/"
                    + utenteId
                    + "/eventi/"
                    + eventoId;

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errore",
                    e.getMessage()
            );

            return "redirect:/admin/allegati/"
                    + id
                    + "/modifica";
        }
    }
    
    @PostMapping("/admin/allegati/{id}/elimina")
    public String eliminaAllegato(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        AllegatoEvento allegato = allegatoRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Allegato non trovato"
                        )
                );

        if (allegato.getEvento() == null
                || allegato.getEvento().getUtente() == null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "L'allegato non è associato correttamente a un evento"
            );
        }

        Long eventoId =
                allegato.getEvento().getId();

        Long utenteId =
                allegato.getEvento().getUtente().getId();

        try {

            allegatoService.eliminaAllegato(
                    allegato
            );

            redirectAttributes.addFlashAttribute(
                    "successo",
                    "Allegato eliminato correttamente."
            );

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errore",
                    e.getMessage()
            );
        }

        return "redirect:/admin/utenti/"
                + utenteId
                + "/eventi/"
                + eventoId;
    }
    
    @PostMapping("/admin/utenti/{utenteId}/eventi/{eventoId}/elimina")
    public String eliminaEvento(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            RedirectAttributes redirectAttributes) {

        EventoDiario evento = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        try {

            adminEventoService.eliminaEvento(evento);

            redirectAttributes.addFlashAttribute(
                    "successo",
                    "Evento eliminato correttamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errore",
                    e.getMessage()
            );
        }

        return "redirect:/admin/utenti/" + utenteId;
    }
    
    @GetMapping("/admin/utenti/{utenteId}/eventi/studio/{eventoId}/modifica")
    public String mostraModificaStudio(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            Model model) {

        EventoDiario evento = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        if (!(evento instanceof EventoStudio eventoStudio)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'evento selezionato non è un evento di studio"
            );
        }

        model.addAttribute("eventoStudio", eventoStudio);

        /*
         * Deve avere lo stesso nome usato nel th:each
         * di studio-form.html.
         */
        model.addAttribute(
                "tipiTitoloStudio",
                TipoTitoloStudio.values()
        );

        model.addAttribute("modificaAdmin", true);
        model.addAttribute("utenteId", utenteId);

        return "diario/studio-form";
    }
    
    @GetMapping("/admin/utenti/{utenteId}/eventi/formazione/{eventoId}/modifica")
    public String mostraModificaFormazione(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            Model model) {

        EventoDiario evento = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        if (!(evento instanceof EventoFormazione eventoFormazione)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'evento selezionato non è un evento di formazione"
            );
        }

        model.addAttribute(
                "eventoFormazione",
                eventoFormazione
        );

        /*
         * Usa esattamente il nome richiesto
         * da formazione-form.html.
         */
        model.addAttribute(
                "modalitaFormazione",
                ModalitaFormazione.values()
        );

        model.addAttribute("modificaAdmin", true);
        model.addAttribute("utenteId", utenteId);

        return "diario/formazione-form";
    }
    
    @GetMapping("/admin/utenti/{utenteId}/eventi/esperienza/{eventoId}/modifica")
    public String mostraModificaEsperienza(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            Model model) {

        EventoDiario evento = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        if (!(evento instanceof EventoEsperienza eventoEsperienza)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'evento selezionato non è un'esperienza"
            );
        }

        model.addAttribute(
                "eventoEsperienza",
                eventoEsperienza
        );

        model.addAttribute(
                "tipiEsperienza",
                TipoEsperienza.values()
        );

        model.addAttribute("modificaAdmin", true);
        model.addAttribute("utenteId", utenteId);

        return "diario/esperienza-form";
    }
    
    private void aggiornaCampiComuni(
            EventoDiario eventoEsistente,
            EventoDiario eventoModificato) {

        eventoEsistente.setTitolo(
                eventoModificato.getTitolo()
        );

        eventoEsistente.setDataInizio(
                eventoModificato.getDataInizio()
        );

        eventoEsistente.setDataFine(
                eventoModificato.getDataFine()
        );

        eventoEsistente.setInCorso(
                eventoModificato.isInCorso()
        );

        eventoEsistente.setDescrizione(
                eventoModificato.getDescrizione()
        );

        eventoEsistente.setSede(
                eventoModificato.getSede()
        );

        eventoEsistente.setLocalita(
                eventoModificato.getLocalita()
        );

        eventoEsistente.setPaese(
                eventoModificato.getPaese()
        );
    }
    
    @PostMapping("/admin/utenti/{utenteId}/eventi/studio/{eventoId}/modifica")
    public String modificaStudio(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            @ModelAttribute EventoStudio eventoModificato,
            RedirectAttributes redirectAttributes) {

        EventoDiario eventoEsistente = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        if (!(eventoEsistente instanceof EventoStudio eventoStudio)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'evento selezionato non è un evento di studio"
            );
        }

        aggiornaCampiComuni(eventoStudio, eventoModificato);

        eventoStudio.setTipoTitoloStudio(
                eventoModificato.getTipoTitoloStudio()
        );

        eventoStudio.setIndirizzoStudio(
                eventoModificato.getIndirizzoStudio()
        );

        eventoStudio.setVotoFinale(
                eventoModificato.getVotoFinale()
        );

        eventoDiarioRepository.save(eventoStudio);

        redirectAttributes.addFlashAttribute(
                "successo",
                "Evento di studio modificato correttamente."
        );

        return "redirect:/admin/utenti/"
                + utenteId
                + "/eventi/"
                + eventoId;
    }
    
    @PostMapping("/admin/utenti/{utenteId}/eventi/formazione/{eventoId}/modifica")
    public String modificaFormazione(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            @ModelAttribute EventoFormazione eventoModificato,
            RedirectAttributes redirectAttributes) {

        EventoDiario eventoEsistente = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        if (!(eventoEsistente instanceof EventoFormazione eventoFormazione)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'evento selezionato non è un evento di formazione"
            );
        }

        aggiornaCampiComuni(eventoFormazione, eventoModificato);

        eventoFormazione.setDurataOre(
                eventoModificato.getDurataOre()
        );

        eventoFormazione.setModalita(
                eventoModificato.getModalita()
        );

        eventoFormazione.setCertificazioneOttenuta(
                eventoModificato.isCertificazioneOttenuta()
        );

        eventoFormazione.setCodiceCertificazione(
                eventoModificato.getCodiceCertificazione()
        );

        eventoDiarioRepository.save(eventoFormazione);

        redirectAttributes.addFlashAttribute(
                "successo",
                "Evento di formazione modificato correttamente."
        );

        return "redirect:/admin/utenti/"
                + utenteId
                + "/eventi/"
                + eventoId;
    }
    
    @PostMapping("/admin/utenti/{utenteId}/eventi/esperienza/{eventoId}/modifica")
    public String modificaEsperienza(
            @PathVariable Long utenteId,
            @PathVariable Long eventoId,
            @ModelAttribute EventoEsperienza eventoModificato,
            RedirectAttributes redirectAttributes) {

        EventoDiario eventoEsistente = eventoDiarioRepository
                .findByIdAndUtente_Id(eventoId, utenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Evento non trovato"
                        )
                );

        if (!(eventoEsistente instanceof EventoEsperienza eventoEsperienza)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "L'evento selezionato non è un'esperienza"
            );
        }

        aggiornaCampiComuni(eventoEsperienza, eventoModificato);

        eventoEsperienza.setRuolo(
                eventoModificato.getRuolo()
        );

        eventoEsperienza.setSettore(
                eventoModificato.getSettore()
        );

        eventoEsperienza.setTipoEsperienza(
                eventoModificato.getTipoEsperienza()
        );

        eventoEsperienza.setTipoContratto(
                eventoModificato.getTipoContratto()
        );

        eventoDiarioRepository.save(eventoEsperienza);

        redirectAttributes.addFlashAttribute(
                "successo",
                "Esperienza modificata correttamente."
        );

        return "redirect:/admin/utenti/"
                + utenteId
                + "/eventi/"
                + eventoId;
    }
    
    @GetMapping("/dashboard")
    public String dashboardAdmin(
            Principal principal,
            Model model) {

        List<Utente> utenti = utenteRepository.findAll();

        List<EventoDiario> eventi =
                eventoDiarioRepository.findAll();

        long totaleUtenti = utenti.size();
        long totaleEventi = eventi.size();
        long totaleAllegati = allegatoRepository.count();

        long totaleStudio = eventi.stream()
                .filter(EventoStudio.class::isInstance)
                .count();

        long totaleFormazione = eventi.stream()
                .filter(EventoFormazione.class::isInstance)
                .count();

        long totaleEsperienze = eventi.stream()
                .filter(EventoEsperienza.class::isInstance)
                .count();

        double mediaEventiPerUtente =
                totaleUtenti == 0
                        ? 0
                        : (double) totaleEventi / totaleUtenti;

        List<Utente> ultimiUtenti = utenti.stream()
                .sorted(
                        Comparator.comparing(
                                Utente::getId,
                                Comparator.nullsLast(
                                        Comparator.reverseOrder()
                                )
                        )
                )
                .limit(6)
                .toList();

        model.addAttribute(
                "adminUsername",
                principal.getName()
        );

        model.addAttribute(
                "totaleUtenti",
                totaleUtenti
        );

        model.addAttribute(
                "totaleEventi",
                totaleEventi
        );

        model.addAttribute(
                "totaleAllegati",
                totaleAllegati
        );

        model.addAttribute(
                "totaleStudio",
                totaleStudio
        );

        model.addAttribute(
                "totaleFormazione",
                totaleFormazione
        );

        model.addAttribute(
                "totaleEsperienze",
                totaleEsperienze
        );

        model.addAttribute(
                "mediaEventiPerUtente",
                String.format(
                        java.util.Locale.ITALY,
                        "%.1f",
                        mediaEventiPerUtente
                )
        );

        model.addAttribute(
                "ultimiUtenti",
                ultimiUtenti
        );

        return "admin/dashboard";
    }
}
