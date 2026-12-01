package com.example.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.dto.InventaireLigne;
import com.example.stock.dto.TableauDeBordStats;
import com.example.stock.entity.StatutBon;
import com.example.stock.repository.BonLivraisonRepository;
import com.example.stock.repository.BonSortieRepository;
import com.example.stock.repository.FournisseurRepository;
import com.example.stock.repository.ProduitRepository;
import com.example.stock.repository.ServiceBeneficiaireRepository;

@Service
@Transactional(readOnly = true)
public class TableauDeBordService {

    private final ProduitRepository produitRepository;
    private final FournisseurRepository fournisseurRepository;
    private final ServiceBeneficiaireRepository serviceBeneficiaireRepository;
    private final BonLivraisonRepository bonLivraisonRepository;
    private final BonSortieRepository bonSortieRepository;
    private final StockService stockService;

    public TableauDeBordService(
            ProduitRepository produitRepository,
            FournisseurRepository fournisseurRepository,
            ServiceBeneficiaireRepository serviceBeneficiaireRepository,
            BonLivraisonRepository bonLivraisonRepository,
            BonSortieRepository bonSortieRepository,
            StockService stockService) {
        this.produitRepository = produitRepository;
        this.fournisseurRepository = fournisseurRepository;
        this.serviceBeneficiaireRepository = serviceBeneficiaireRepository;
        this.bonLivraisonRepository = bonLivraisonRepository;
        this.bonSortieRepository = bonSortieRepository;
        this.stockService = stockService;
    }

    public TableauDeBordStats calculerStatistiques() {
        List<InventaireLigne> alertes = stockService.genererInventaire().stream()
                .filter(InventaireLigne::enAlerte)
                .toList();

        return new TableauDeBordStats(
                produitRepository.count(),
                fournisseurRepository.count(),
                serviceBeneficiaireRepository.count(),
                bonLivraisonRepository.countByStatut(StatutBon.VALIDE),
                bonSortieRepository.countByStatut(StatutBon.VALIDE),
                alertes);
    }
}
