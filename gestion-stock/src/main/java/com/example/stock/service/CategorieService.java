package com.example.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.Categorie;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.repository.CategorieRepository;
import com.example.stock.repository.ProduitRepository;

@Service
@Transactional(readOnly = true)
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public CategorieService(
            CategorieRepository categorieRepository,
            ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    public List<Categorie> listerToutes() {
        return categorieRepository.findAllByOrderByNomAsc();
    }

    public Categorie trouverParId(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable (id=" + id + ")."));
    }

    @Transactional
    public Categorie ajouter(Categorie categorie) {
        String nomNettoye = categorie.getNom().trim();
        categorie.setNom(nomNettoye);
        if (categorieRepository.existsByNomIgnoreCase(nomNettoye)) {
            throw new MetierException("Une catégorie portant le nom « " + nomNettoye + " » existe déjà.");
        }
        return categorieRepository.save(categorie);
    }

    @Transactional
    public Categorie modifier(Long id, Categorie donnees) {
        Categorie existante = trouverParId(id);
        String nomNettoye = donnees.getNom().trim();
        if (categorieRepository.existsByNomIgnoreCaseAndIdNot(nomNettoye, id)) {
            throw new MetierException("Une autre catégorie porte déjà le nom « " + nomNettoye + " ».");
        }
        existante.setNom(nomNettoye);
        existante.setDescription(donnees.getDescription());
        return categorieRepository.save(existante);
    }

    @Transactional
    public void supprimer(Long id) {
        Categorie existante = trouverParId(id);
        if (produitRepository.existsByCategorieId(id)) {
            throw new MetierException(
                    "Impossible de supprimer la catégorie « " + existante.getNom()
                            + " » : elle est utilisée par au moins un produit.");
        }
        categorieRepository.delete(existante);
    }
}
