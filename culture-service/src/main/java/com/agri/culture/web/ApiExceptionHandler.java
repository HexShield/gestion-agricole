package com.agri.culture.web;

import com.agri.culture.client.ServiceIndisponibleException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.kafka.KafkaException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Transforme les exceptions en reponses JSON : { "message": "...", "champs": { "champ": "erreur" } }. */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    public record Erreur(String message, Map<String, String> champs) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Erreur> validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> champs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, String.join(" ; ", champs.values()), champs);
    }

    @ExceptionHandler(ChampInvalideException.class)
    public ResponseEntity<Erreur> champ(ChampInvalideException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of(e.getChamp(), e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Erreur> regle(IllegalArgumentException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Erreur> illisible(Exception e) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête invalide", Map.of());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Erreur> introuvable(NoSuchElementException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Erreur> interdit(AccessDeniedException e) {
        return reponse(HttpStatus.FORBIDDEN, e.getMessage(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Erreur> conflit(DataIntegrityViolationException e) {
        log.warn("Conflit de donnees : {}", e.getMostSpecificCause().getMessage());
        return reponse(HttpStatus.CONFLICT, "Opération impossible : donnée déjà existante ou encore utilisée", Map.of());
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    public ResponseEntity<Erreur> indisponible(ServiceIndisponibleException e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), Map.of());
    }

    @ExceptionHandler(KafkaException.class)
    public ResponseEntity<Erreur> broker(KafkaException e) {
        log.error("Broker d'evenements injoignable", e);
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, "Messagerie temporairement indisponible, rien n'a été enregistré", Map.of());
    }

    private static ResponseEntity<Erreur> reponse(HttpStatus statut, String message, Map<String, String> champs) {
        return ResponseEntity.status(statut).body(new Erreur(message, champs));
    }
}
