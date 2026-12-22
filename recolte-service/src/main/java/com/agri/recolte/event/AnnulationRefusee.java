package com.agri.recolte.event;

/** Sujet "annulations" : stock insuffisant (stock-service), la recolte doit etre retablie. */
public record AnnulationRefusee(Long recolteId, String motif) {}
