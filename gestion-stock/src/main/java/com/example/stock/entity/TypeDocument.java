package com.example.stock.entity;

public enum TypeDocument {
    BON_LIVRAISON("Bon de livraison"),
    BON_SORTIE("Bon de sortie");

    private final String libelle;

    TypeDocument(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
