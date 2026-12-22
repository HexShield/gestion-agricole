package com.agri.web.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter @RequiredArgsConstructor
public enum Unite {
    KG("kg"), QUINTAL("quintal"), TONNE("tonne");

    private final String label;
}
