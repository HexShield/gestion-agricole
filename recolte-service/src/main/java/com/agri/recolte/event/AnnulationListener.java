package com.agri.recolte.event;

import com.agri.recolte.service.RecolteService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Fin de la Saga d'annulation : reponse de stock-service. */
@Component
@RequiredArgsConstructor
@KafkaListener(topics = "annulations", groupId = "recolte-service")
public class AnnulationListener {

    private final RecolteService service;

    @KafkaHandler
    public void surConfirmation(AnnulationConfirmee e) {
        service.confirmerAnnulation(e.recolteId());
    }

    @KafkaHandler
    public void surRefus(AnnulationRefusee e) {
        service.refuserAnnulation(e.recolteId(), e.motif());
    }
}
