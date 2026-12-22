package com.agri.web.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class Parcelle {
    private Long id;
    private String code;
    private Double superficie;
    private String typeSol;
    private Exploitation exploitation;
    /** Choix du formulaire. */
    private Long exploitationId;
}
