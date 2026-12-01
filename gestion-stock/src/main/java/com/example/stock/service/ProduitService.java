package com.example.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.Categorie;
import com.example.stock.entity.Produit;
import com.example.stock.entity.Unite;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.repository.BonLivraisonRepository;
import com.example.stock.repository.BonSortieRepository;
import com.example.stock.repository.MouvementStockRepository;
import com.example.stock.repository.ProduitRepository;

@Service
@Transactional(readOnly = true)
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieService categorieService;
    private final UniteService uniteService;
    private final BonLivraisonRepository bonLivraisonRepository;
    private final BonSortieRepository bonSortieRepository;
    private final MouvementStockRepository mouvementStockRepository;

    public ProduitService(
            ProduitRepository produitRepository,
            CategorieService categorieService,
            UniteService uniteService,
            BonLivraisonRepository bonLivraisonRepository,
            BonSortieRepository bonSortieRepository,
            MouvementStockRepository mouvementStockRepository) {
        this.produitRepository = produitRepository;
        this.categorieService = categorieService;
        this.uniteService = uniteService;
        this.bonLivraisonRepository = bonLivraisonRepository;
        this.bonSortieRepository = bonSortieRepository;
        this.mouvementStockRepository = mouvementStockRepository;
    }

    public List<Produit> listerTous() {
        return produitRepository.findAllByOrderByDesignationAsc();
    }

    public Produit trouverParId(Long id) {
        return produitRepository.findWithDetailsById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Produit introuvable (id=" + id + ")."));
    }

    @Transactional
    public Produit ajouter(Produit produit, Long categorieId, Long uniteId) {
        String codeNettoye = produit.getCode().trim().toUpperCase();
        produit.setCode(codeNettoye);
        produit.setDesignation(produit.getDesignation().trim());
        if (produitRepository.existsByCodeIgnoreCase(codeNettoye)) {
            throw new MetierException("Un produit portant le code « " + codeNettoye + " » existe déjà.");
        }
        Categorie categorie = categorieService.trouverParId(categorieId);
        Unite unite = uniteService.trouverParId(uniteId);
        produit.setCategorie(categorie);
        produit.setUnite(unite);
        return produitRepository.save(produit);
    }

    @Transactional
    public Produit modifier(Long id, Produit donnees, Long categorieId, Long uniteId) {
        Produit existant = trouverParId(id);
        String codeNettoye = donnees.getCode().trim().toUpperCase();
        if (produitRepository.existsByCodeIgnoreCaseAndIdNot(codeNettoye, id)) {
            throw new MetierException("Un autre produit porte déjà le code « " + codeNettoye + " ».");
        }
        existant.setCode(codeNettoye);
        existant.setDesignation(donnees.getDesignation().trim());
        existant.setSeuilAlerte(donnees.getSeuilAlerte());
        existant.setCategorie(categorieService.trouverParId(categorieId));
        existant.setUnite(uniteService.trouverParId(uniteId));
        return produitRepository.save(existant);
    }

    @Transactional
    public void supprimer(Long id) {
        Produit existant = trouverParId(id);
        if (bonLivraisonRepository.existsLigneByProduitId(id)
                || bonSortieRepository.existsLigneByProduitId(id)
                || mouvementStockRepository.existsByProduitId(id)) {
            throw new MetierException(
                    "Impossible de supprimer le produit « " + existant.getDesignation()
                            + " » : il est référencé dans un bon ou un mouvement de stock.");
        }
        produitRepository.delete(existant);
    }
}
