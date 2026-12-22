package com.agri.recolte.event;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publie un evenement et attend la confirmation du broker. Appele dans une methode @Transactional,
 * un echec annule aussi l'enregistrement en base : pas de donnee sans son evenement.
 */
@Component
@RequiredArgsConstructor
public class EvenementPublisher {

    private final KafkaTemplate<String, Object> kafka;

    /** La cle garantit l'ordre des evenements d'un meme objet (meme partition). */
    public void publier(String sujet, Long cle, Object evenement) {
        try {
            kafka.send(sujet, cle.toString(), evenement).get(10, TimeUnit.SECONDS);
        } catch (ExecutionException | TimeoutException e) {
            throw new KafkaException("Publication impossible sur " + sujet, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new KafkaException("Publication interrompue sur " + sujet, e);
        }
    }
}
