package com.agri.culture.event;

/** Sujet "annulations" : le stock a ete retire (stock-service), l'annulation est definitive. */
public record AnnulationConfirmee(Long recolteId, Long cultureId) {}
