package com.example.stock.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.dto.InventaireLigne;
import com.example.stock.entity.MouvementStock;
import com.example.stock.entity.Produit;
import com.example.stock.entity.TypeDocument;
import com.example.stock.entity.TypeMouvement;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.StockInsuffisantException;
import com.example.stock.repository.MouvementStockRepository;
import com.example.stock.repository.ProduitRepository;

@Service
@Transactional(readOnly = true)
public class StockService {

    private final MouvementStockRepository mouvementStockRepository;
    private final ProduitRepository produitRepository;

    public StockService(
            MouvementStockRepository mouvementStockRepository,
            ProduitRepository produitRepository) {
        this.mouvementStockRepository = mouvementStockRepository;
        this.produitRepository = produitRepository;
    }

    public int calculerStockDisponible(Long produitId) {
        Integer stock = mouvementStockRepository.calculerStockProduit(produitId);
        return stock != null ? stock : 0;
    }

    public Map<Long, Integer> calculerStockTousProduits() {
        Map<Long, Integer> stocks = new HashMap<>();
        for (Object[] row : mouvementStockRepository.calculerStockTousProduits()) {
            Long produitId = (Long) row[0];
            Number total = (Number) row[1];
            stocks.put(produitId, total != null ? total.intValue() : 0);
        }
        return stocks;
    }

    @Transactional
    public MouvementStock enregistrerEntree(
            Produit produit,
            int quantite,
            TypeDocument typeDocument,
            String numeroDocument,
            Long documentId) {
        if (quantite <= 0) {
            throw new MetierException("La quantité d'entrée doit être strictement positive.");
        }
        MouvementStock mouvement = MouvementStock.builder()
                .date(LocalDateTime.now())
                .produit(produit)
                .type(TypeMouvement.ENTREE)
                .quantite(quantite)
                .typeDocument(typeDocument)
                .numeroDocument(numeroDocument)
                .documentId(documentId)
                .build();
        return mouvementStockRepository.save(mouvement);
    }

    @Transactional
    public MouvementStock enregistrerSortie(
            Produit produit,
            int quantite,
            TypeDocument typeDocument,
            String numeroDocument,
            Long documentId) {
        if (quantite <= 0) {
            throw new MetierException("La quantité de sortie doit être strictement positive.");
        }
        int disponible = calculerStockDisponible(produit.getId());
        if (quantite > disponible) {
            throw new StockInsuffisantException(produit.getDesignation(), quantite, disponible);
        }
        MouvementStock mouvement = MouvementStock.builder()
                .date(LocalDateTime.now())
                .produit(produit)
                .type(TypeMouvement.SORTIE)
                .quantite(quantite)
                .typeDocument(typeDocument)
                .numeroDocument(numeroDocument)
                .documentId(documentId)
                .build();
        return mouvementStockRepository.save(mouvement);
    }

    public List<MouvementStock> listerMouvements(Long produitId) {
        if (produitId != null) {
            return mouvementStockRepository.findByProduitIdOrderByDateDescIdDesc(produitId);
        }
        return mouvementStockRepository.findAllByOrderByDateDescIdDesc();
    }

    public List<InventaireLigne> genererInventaire() {
        Map<Long, Integer> stocks = calculerStockTousProduits();
        return produitRepository.findAllByOrderByDesignationAsc().stream()
                .map(produit -> {
                    int quantite = stocks.getOrDefault(produit.getId(), 0);
                    boolean enAlerte = quantite <= produit.getSeuilAlerte();
                    return new InventaireLigne(produit, quantite, enAlerte);
                })
                .toList();
    }
}
