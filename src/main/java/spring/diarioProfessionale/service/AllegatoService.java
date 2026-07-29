package spring.diarioProfessionale.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import spring.diarioProfessionale.model.AllegatoEvento;
import spring.diarioProfessionale.model.EventoDiario;
import spring.diarioProfessionale.repository.AllegatoEventoRepository;

@Service
public class AllegatoService {

    private final AllegatoEventoRepository allegatoRepository;
    private final Path cartellaUpload;

    private static final Set<String> TIPI_AMMESSI = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );

    public AllegatoService(
            AllegatoEventoRepository allegatoRepository,
            @Value("${app.upload-dir}") String uploadDir) {

        this.allegatoRepository = allegatoRepository;

        this.cartellaUpload = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(this.cartellaUpload);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossibile creare la cartella degli allegati",
                    e
            );
        }
    }

    public AllegatoEvento salvaAllegato(
            EventoDiario evento,
            String titolo,
            String descrizione,
            MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Devi selezionare un file."
            );
        }

        String tipoFile = file.getContentType();

        if (tipoFile == null || !TIPI_AMMESSI.contains(tipoFile)) {
            throw new IllegalArgumentException(
                    "Formato non consentito. Sono ammessi PDF, JPG e PNG."
            );
        }

        String nomeOriginale = file.getOriginalFilename();

        if (nomeOriginale == null || nomeOriginale.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome del file non valido."
            );
        }

        nomeOriginale = Paths.get(nomeOriginale)
                .getFileName()
                .toString();

        String estensione = ricavaEstensione(nomeOriginale);

        String nomeSalvato = UUID.randomUUID() + estensione;

        Path destinazione = cartellaUpload
                .resolve(nomeSalvato)
                .normalize();

        if (!destinazione.startsWith(cartellaUpload)) {
            throw new IllegalArgumentException(
                    "Percorso del file non valido."
            );
        }

        try {
            Files.copy(
                    file.getInputStream(),
                    destinazione,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Errore durante il salvataggio del file.",
                    e
            );
        }

        AllegatoEvento allegato = new AllegatoEvento();

        allegato.setTitolo(titolo);
        allegato.setDescrizione(descrizione);
        allegato.setNomeFileOriginale(nomeOriginale);
        allegato.setNomeFileSalvato(nomeSalvato);
        allegato.setTipoFile(tipoFile);
        allegato.setDimensione(file.getSize());
        allegato.setEvento(evento);

        return allegatoRepository.save(allegato);
    }

    public Path recuperaFile(AllegatoEvento allegato) {

        Path file = cartellaUpload
                .resolve(allegato.getNomeFileSalvato())
                .normalize();

        if (!file.startsWith(cartellaUpload)) {
            throw new IllegalArgumentException(
                    "Percorso del file non valido."
            );
        }

        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException(
                    "File non trovato."
            );
        }

        return file;
    }

    private String ricavaEstensione(String nomeFile) {

        int ultimoPunto = nomeFile.lastIndexOf('.');

        if (ultimoPunto < 0) {
            return "";
        }

        return nomeFile
                .substring(ultimoPunto)
                .toLowerCase();
    }
    
    public void eliminaAllegato(AllegatoEvento allegato) {

        Path file = cartellaUpload
                .resolve(allegato.getNomeFileSalvato())
                .normalize();

        if (!file.startsWith(cartellaUpload)) {
            throw new IllegalArgumentException(
                    "Percorso del file non valido."
            );
        }

        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Errore durante l'eliminazione del file.",
                    e
            );
        }

        allegatoRepository.delete(allegato);
    }
    
    public AllegatoEvento modificaAllegato(
            AllegatoEvento allegato,
            String titolo,
            String descrizione,
            MultipartFile nuovoFile) {

        if (titolo == null || titolo.isBlank()) {
            throw new IllegalArgumentException(
                    "Il titolo dell'allegato è obbligatorio."
            );
        }

        allegato.setTitolo(titolo.trim());

        if (descrizione == null || descrizione.isBlank()) {
            allegato.setDescrizione(null);
        } else {
            allegato.setDescrizione(descrizione.trim());
        }

        /*
         * Se non è stato selezionato un nuovo file,
         * aggiorniamo soltanto titolo e descrizione.
         */
        if (nuovoFile == null || nuovoFile.isEmpty()) {
            return allegatoRepository.save(allegato);
        }

        /*
         * Validazione del nuovo file.
         */
        String nuovoTipoFile = nuovoFile.getContentType();

        if (nuovoTipoFile == null
                || !TIPI_AMMESSI.contains(nuovoTipoFile)) {

            throw new IllegalArgumentException(
                    "Formato non consentito. Sono ammessi PDF, JPG e PNG."
            );
        }

        String nuovoNomeOriginale =
                nuovoFile.getOriginalFilename();

        if (nuovoNomeOriginale == null
                || nuovoNomeOriginale.isBlank()) {

            throw new IllegalArgumentException(
                    "Nome del nuovo file non valido."
            );
        }

        nuovoNomeOriginale = Paths
                .get(nuovoNomeOriginale)
                .getFileName()
                .toString();

        String nuovaEstensione =
                ricavaEstensione(nuovoNomeOriginale);

        String nuovoNomeSalvato =
                UUID.randomUUID() + nuovaEstensione;

        Path nuovoPercorso = cartellaUpload
                .resolve(nuovoNomeSalvato)
                .normalize();

        if (!nuovoPercorso.startsWith(cartellaUpload)) {
            throw new IllegalArgumentException(
                    "Percorso del nuovo file non valido."
            );
        }

        /*
         * Conserviamo il percorso del vecchio file.
         */
        Path vecchioPercorso = cartellaUpload
                .resolve(allegato.getNomeFileSalvato())
                .normalize();

        /*
         * Prima salviamo il nuovo file.
         */
        try {
            Files.copy(
                    nuovoFile.getInputStream(),
                    nuovoPercorso,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Errore durante il salvataggio del nuovo file.",
                    e
            );
        }

        /*
         * Aggiorniamo i dati dell'allegato.
         */
        allegato.setNomeFileOriginale(
                nuovoNomeOriginale
        );

        allegato.setNomeFileSalvato(
                nuovoNomeSalvato
        );

        allegato.setTipoFile(
                nuovoTipoFile
        );

        allegato.setDimensione(
                nuovoFile.getSize()
        );

        try {

            AllegatoEvento allegatoAggiornato =
                    allegatoRepository.save(allegato);

            /*
             * Solo dopo il salvataggio nel database
             * eliminiamo il vecchio file.
             */
            if (vecchioPercorso.startsWith(cartellaUpload)) {
                Files.deleteIfExists(vecchioPercorso);
            }

            return allegatoAggiornato;

        } catch (Exception e) {

            /*
             * Se il database non viene aggiornato,
             * cancelliamo il nuovo file appena creato.
             */
            try {
                Files.deleteIfExists(nuovoPercorso);
            } catch (IOException ignored) {
            }

            throw new IllegalStateException(
                    "Errore durante la modifica dell'allegato.",
                    e
            );
        }
    }
}