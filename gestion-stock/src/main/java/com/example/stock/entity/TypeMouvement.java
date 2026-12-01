package com.example.stock.entity;

public enum TypeMouvement {
    ENTREE("Entrée"),
    SORTIE("Sortie");

    private final String libelle;

    TypeMouvement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
