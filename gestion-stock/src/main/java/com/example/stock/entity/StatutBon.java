package com.example.stock.entity;

public enum StatutBon {
    BROUILLON("Brouillon"),
    VALIDE("Validé"),
    ANNULE("Annulé");

    private final String libelle;

    StatutBon(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
