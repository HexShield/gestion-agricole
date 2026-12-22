package com.agri.web.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter @RequiredArgsConstructor
public enum Role {
    ADMIN("Administrateur", "danger"),
    GESTIONNAIRE("Gestionnaire", "primary"),
    OUVRIER("Ouvrier", "secondary");

    private final String label;
    private final String couleur;
}
