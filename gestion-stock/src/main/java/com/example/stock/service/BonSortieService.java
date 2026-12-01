package com.example.stock.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.BonSortie;
import com.example.stock.entity.LigneBonSortie;
import com.example.stock.entity.Produit;
import com.example.stock.entity.ServiceBeneficiaire;
import com.example.stock.entity.StatutBon;
import com.example.stock.entity.TypeDocument;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.exception.StockInsuffisantException;
import com.example.stock.repository.BonSortieRepository;

@Service
@Transactional(readOnly = true)
public class BonSortieService {

    private final BonSortieRepository bonSortieRepository;
    private final ServiceBeneficiaireService serviceBeneficiaireService;
    private final ProduitService produitService;
    private final StockService stockService;

    public BonSortieService(
            BonSortieRepository bonSortieRepository,
            ServiceBeneficiaireService serviceBeneficiaireService,
            ProduitService produitService,
            StockService stockService) {
        this.bonSortieRepository = bonSortieRepository;
        this.serviceBeneficiaireService = serviceBeneficiaireService;
        this.produitService = produitService;
        this.stockService = stockService;
    }

    public List<BonSortie> listerTous() {
        return bonSortieRepository.findAllByOrderByDateDescIdDesc();
    }

    public BonSortie trouverDetailParId(Long id) {
        return bonSortieRepository.findDetailById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Bon de sortie introuvable (id=" + id + ")."));
    }

    public String genererProchainNumero() {
        int annee = LocalDate.now().getYear();
        long compteur = bonSortieRepository.count() + 1;
        String candidat;
        do {
            candidat = String.format("BS-%d-%04d", annee, compteur++);
        } while (bonSortieRepository.existsByNumeroIgnoreCase(candidat));
        return candidat;
    }

    @Transactional
    public BonSortie creerBrouillon(
            String numero,
            LocalDate date,
            Long serviceId,
            List<Long> produitIds,
            List<Integer> quantites) {
        if (serviceId == null) {
            throw new MetierException("Veuillez sélectionner un service bénéficiaire.");
        }
        String numeroFinal = (numero == null || numero.isBlank()) ? genererProchainNumero() : numero.trim().toUpperCase();
        if (bonSortieRepository.existsByNumeroIgnoreCase(numeroFinal)) {
            throw new MetierException("Un bon de sortie portant le numéro « " + numeroFinal + " » existe déjà.");
        }
        ServiceBeneficiaire service = serviceBeneficiaireService.trouverParId(serviceId);
        BonSortie bon = BonSortie.builder()
                .numero(numeroFinal)
                .date(date != null ? date : LocalDate.now())
                .serviceBeneficiaire(service)
                .statut(StatutBon.BROUILLON)
                .build();

        if (produitIds != null) {
            for (int i = 0; i < produitIds.size(); i++) {
                Long produitId = produitIds.get(i);
                if (produitId == null) {
                    continue;
                }
                Integer qte = (quantites != null && i < quantites.size()) ? quantites.get(i) : null;
                validerQuantite(qte);
                Produit produit = produitService.trouverParId(produitId);
                bon.ajouterLigne(LigneBonSortie.builder()
                        .produit(produit)
                        .quantite(qte)
                        .build());
            }
        }
        return bonSortieRepository.save(bon);
    }

    @Transactional
    public BonSortie ajouterLigne(Long bonId, Long produitId, Integer quantite) {
        BonSortie bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        if (produitId == null) {
            throw new MetierException("Veuillez sélectionner un produit.");
        }
        validerQuantite(quantite);
        Produit produit = produitService.trouverParId(produitId);
        bon.ajouterLigne(LigneBonSortie.builder()
                .produit(produit)
                .quantite(quantite)
                .build());
        return bonSortieRepository.save(bon);
    }

    @Transactional
    public BonSortie modifierLigne(Long bonId, Long ligneId, Long produitId, Integer quantite) {
        BonSortie bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        validerQuantite(quantite);
        LigneBonSortie ligne = bon.getLignes().stream()
                .filter(l -> l.getId().equals(ligneId))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Ligne introuvable sur ce bon."));
        if (produitId != null) {
            ligne.setProduit(produitService.trouverParId(produitId));
        }
        ligne.setQuantite(quantite);
        return bonSortieRepository.save(bon);
    }

    @Transactional
    public BonSortie supprimerLigne(Long bonId, Long ligneId) {
        BonSortie bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        LigneBonSortie ligne = bon.getLignes().stream()
                .filter(l -> l.getId().equals(ligneId))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Ligne introuvable sur ce bon."));
        bon.supprimerLigne(ligne);
        return bonSortieRepository.save(bon);
    }

    @Transactional
    public BonSortie valider(Long bonId) {
        BonSortie bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        if (bon.getLignes().isEmpty()) {
            throw new MetierException("Impossible de valider un bon de sortie sans aucune ligne de produit.");
        }

        // Aggregate total requested quantity per product across all lines before recording exits
        Map<Long, Integer> demandeParProduit = new LinkedHashMap<>();
        Map<Long, Produit> produitsParId = new LinkedHashMap<>();
        for (LigneBonSortie ligne : bon.getLignes()) {
            Long produitId = ligne.getProduit().getId();
            demandeParProduit.merge(produitId, ligne.getQuantite(), Integer::sum);
            produitsParId.put(produitId, ligne.getProduit());
        }
        for (Map.Entry<Long, Integer> entry : demandeParProduit.entrySet()) {
            int disponible = stockService.calculerStockDisponible(entry.getKey());
            if (entry.getValue() > disponible) {
                throw new StockInsuffisantException(
                        produitsParId.get(entry.getKey()).getDesignation(),
                        entry.getValue(),
                        disponible);
            }
        }

        for (LigneBonSortie ligne : bon.getLignes()) {
            stockService.enregistrerSortie(
                    ligne.getProduit(),
                    ligne.getQuantite(),
                    TypeDocument.BON_SORTIE,
                    bon.getNumero(),
                    bon.getId());
        }
        bon.setStatut(StatutBon.VALIDE);
        return bonSortieRepository.save(bon);
    }

    @Transactional
    public BonSortie annuler(Long bonId) {
        BonSortie bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        bon.setStatut(StatutBon.ANNULE);
        return bonSortieRepository.save(bon);
    }

    private void verifierBrouillon(BonSortie bon) {
        if (bon.getStatut() != StatutBon.BROUILLON) {
            throw new MetierException(
                    "Opération refusée : le bon « " + bon.getNumero()
                            + " » est au statut " + bon.getStatut().getLibelle() + ".");
        }
    }

    private void validerQuantite(Integer quantite) {
        if (quantite == null || quantite < 1) {
            throw new MetierException("La quantité doit être supérieure ou égale à 1.");
        }
    }
}
