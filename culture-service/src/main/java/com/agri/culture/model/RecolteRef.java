package com.agri.culture.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Copie locale minimale des recoltes (appartenant a recolte-service), tenue a jour par evenements.
 * Sert a savoir s'il reste des recoltes sur une culture. Une recolte annulee est conservee avec
 * annulee=true : les evenements peuvent arriver en double ou dans le desordre.
 */
@Entity
@Getter @NoArgsConstructor @AllArgsConstructor
public class RecolteRef {

    @Id
    private Long recolteId;

    @Column(nullable = false)
    private Long cultureId;

    private boolean annulee;
}
