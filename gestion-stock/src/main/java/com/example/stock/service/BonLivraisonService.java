package com.example.stock.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.BonLivraison;
import com.example.stock.entity.Fournisseur;
import com.example.stock.entity.LigneBonLivraison;
import com.example.stock.entity.Produit;
import com.example.stock.entity.StatutBon;
import com.example.stock.entity.TypeDocument;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.repository.BonLivraisonRepository;

@Service
@Transactional(readOnly = true)
public class BonLivraisonService {

    private final BonLivraisonRepository bonLivraisonRepository;
    private final FournisseurService fournisseurService;
    private final ProduitService produitService;
    private final StockService stockService;

    public BonLivraisonService(
            BonLivraisonRepository bonLivraisonRepository,
            FournisseurService fournisseurService,
            ProduitService produitService,
            StockService stockService) {
        this.bonLivraisonRepository = bonLivraisonRepository;
        this.fournisseurService = fournisseurService;
        this.produitService = produitService;
        this.stockService = stockService;
    }

    public List<BonLivraison> listerTous() {
        return bonLivraisonRepository.findAllByOrderByDateDescIdDesc();
    }

    public BonLivraison trouverDetailParId(Long id) {
        return bonLivraisonRepository.findDetailById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Bon de livraison introuvable (id=" + id + ")."));
    }

    public String genererProchainNumero() {
        int annee = LocalDate.now().getYear();
        long compteur = bonLivraisonRepository.count() + 1;
        String candidat;
        do {
            candidat = String.format("BL-%d-%04d", annee, compteur++);
        } while (bonLivraisonRepository.existsByNumeroIgnoreCase(candidat));
        return candidat;
    }

    @Transactional
    public BonLivraison creerBrouillon(
            String numero,
            LocalDate date,
            Long fournisseurId,
            List<Long> produitIds,
            List<Integer> quantites,
            List<BigDecimal> prixUnitaires) {
        if (fournisseurId == null) {
            throw new MetierException("Veuillez sélectionner un fournisseur.");
        }
        String numeroFinal = (numero == null || numero.isBlank()) ? genererProchainNumero() : numero.trim().toUpperCase();
        if (bonLivraisonRepository.existsByNumeroIgnoreCase(numeroFinal)) {
            throw new MetierException("Un bon de livraison portant le numéro « " + numeroFinal + " » existe déjà.");
        }
        Fournisseur fournisseur = fournisseurService.trouverParId(fournisseurId);
        BonLivraison bon = BonLivraison.builder()
                .numero(numeroFinal)
                .date(date != null ? date : LocalDate.now())
                .fournisseur(fournisseur)
                .statut(StatutBon.BROUILLON)
                .build();

        if (produitIds != null) {
            for (int i = 0; i < produitIds.size(); i++) {
                Long produitId = produitIds.get(i);
                if (produitId == null) {
                    continue;
                }
                Integer qte = (quantites != null && i < quantites.size()) ? quantites.get(i) : null;
                BigDecimal prix = (prixUnitaires != null && i < prixUnitaires.size()) ? prixUnitaires.get(i) : null;
                validerDonneesLigne(qte, prix);
                Produit produit = produitService.trouverParId(produitId);
                bon.ajouterLigne(LigneBonLivraison.builder()
                        .produit(produit)
                        .quantite(qte)
                        .prixUnitaire(prix)
                        .build());
            }
        }
        return bonLivraisonRepository.save(bon);
    }

    @Transactional
    public BonLivraison ajouterLigne(Long bonId, Long produitId, Integer quantite, BigDecimal prixUnitaire) {
        BonLivraison bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        if (produitId == null) {
            throw new MetierException("Veuillez sélectionner un produit.");
        }
        validerDonneesLigne(quantite, prixUnitaire);
        Produit produit = produitService.trouverParId(produitId);
        bon.ajouterLigne(LigneBonLivraison.builder()
                .produit(produit)
                .quantite(quantite)
                .prixUnitaire(prixUnitaire)
                .build());
        return bonLivraisonRepository.save(bon);
    }

    @Transactional
    public BonLivraison modifierLigne(
            Long bonId,
            Long ligneId,
            Long produitId,
            Integer quantite,
            BigDecimal prixUnitaire) {
        BonLivraison bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        validerDonneesLigne(quantite, prixUnitaire);
        LigneBonLivraison ligne = bon.getLignes().stream()
                .filter(l -> l.getId().equals(ligneId))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Ligne introuvable sur ce bon."));
        if (produitId != null) {
            ligne.setProduit(produitService.trouverParId(produitId));
        }
        ligne.setQuantite(quantite);
        ligne.setPrixUnitaire(prixUnitaire);
        return bonLivraisonRepository.save(bon);
    }

    @Transactional
    public BonLivraison supprimerLigne(Long bonId, Long ligneId) {
        BonLivraison bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        LigneBonLivraison ligne = bon.getLignes().stream()
                .filter(l -> l.getId().equals(ligneId))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Ligne introuvable sur ce bon."));
        bon.supprimerLigne(ligne);
        return bonLivraisonRepository.save(bon);
    }

    @Transactional
    public BonLivraison valider(Long bonId) {
        BonLivraison bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        if (bon.getLignes().isEmpty()) {
            throw new MetierException("Impossible de valider un bon de livraison sans aucune ligne de produit.");
        }
        for (LigneBonLivraison ligne : bon.getLignes()) {
            stockService.enregistrerEntree(
                    ligne.getProduit(),
                    ligne.getQuantite(),
                    TypeDocument.BON_LIVRAISON,
                    bon.getNumero(),
                    bon.getId());
        }
        bon.setStatut(StatutBon.VALIDE);
        return bonLivraisonRepository.save(bon);
    }

    @Transactional
    public BonLivraison annuler(Long bonId) {
        BonLivraison bon = trouverDetailParId(bonId);
        verifierBrouillon(bon);
        bon.setStatut(StatutBon.ANNULE);
        return bonLivraisonRepository.save(bon);
    }

    private void verifierBrouillon(BonLivraison bon) {
        if (bon.getStatut() != StatutBon.BROUILLON) {
            throw new MetierException(
                    "Opération refusée : le bon « " + bon.getNumero()
                            + " » est au statut " + bon.getStatut().getLibelle() + ".");
        }
    }

    private void validerDonneesLigne(Integer quantite, BigDecimal prixUnitaire) {
        if (quantite == null || quantite < 1) {
            throw new MetierException("La quantité doit être supérieure ou égale à 1.");
        }
        if (prixUnitaire == null || prixUnitaire.compareTo(BigDecimal.ZERO) < 0) {
            throw new MetierException("Le prix unitaire doit être positif ou nul.");
        }
    }
}
