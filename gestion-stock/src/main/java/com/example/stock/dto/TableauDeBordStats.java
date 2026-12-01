package com.example.stock.dto;

import java.util.List;

public record TableauDeBordStats(
        long nbProduits,
        long nbFournisseurs,
        long nbServices,
        long nbBonsLivraisonValides,
        long nbBonsSortieValides,
        List<InventaireLigne> alertesStock) {
}
