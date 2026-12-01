package com.example.stock.dto;

import com.example.stock.entity.Produit;

public record InventaireLigne(
        Produit produit,
        int quantiteDisponible,
        boolean enAlerte) {
}
