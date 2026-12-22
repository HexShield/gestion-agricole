package com.agri.culture.web;

import lombok.Getter;

/** Regle metier non respectee, rattachee a un champ du formulaire. */
@Getter
public class ChampInvalideException extends IllegalArgumentException {

    private final String champ;

    public ChampInvalideException(String champ, String message) {
        super(message);
        this.champ = champ;
    }
}
