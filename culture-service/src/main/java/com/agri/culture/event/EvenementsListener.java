package com.agri.culture.event;

import com.agri.culture.service.CultureService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Evenements des autres services qui concernent les cultures. */
@Component
@RequiredArgsConstructor
@KafkaListener(topics = {"recoltes", "annulations", "parcelles"}, groupId = "culture-service")
public class EvenementsListener {

    private final CultureService service;

    @KafkaHandler
    public void surRecolte(RecolteEnregistree e) {
        service.recolteEnregistree(e.recolteId(), e.cultureId());
    }

    @KafkaHandler
    public void surAnnulation(AnnulationConfirmee e) {
        service.recolteAnnulee(e.recolteId(), e.cultureId());
    }

    @KafkaHandler
    public void surParcelle(ParcelleModifiee e) {
        service.parcelleModifiee(e.parcelleId(), e.code());
    }

    /** RecolteAnnulee (simple demande) et AnnulationRefusee : le statut de la culture ne change pas. */
    @KafkaHandler(isDefault = true)
    public void ignorer(Object e) {
    }
}
