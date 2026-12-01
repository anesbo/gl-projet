package com.example.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.Unite;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.repository.ProduitRepository;
import com.example.stock.repository.UniteRepository;

@Service
@Transactional(readOnly = true)
public class UniteService {

    private final UniteRepository uniteRepository;
    private final ProduitRepository produitRepository;

    public UniteService(
            UniteRepository uniteRepository,
            ProduitRepository produitRepository) {
        this.uniteRepository = uniteRepository;
        this.produitRepository = produitRepository;
    }

    public List<Unite> listerToutes() {
        return uniteRepository.findAllByOrderByNomAsc();
    }

    public Unite trouverParId(Long id) {
        return uniteRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Unité introuvable (id=" + id + ")."));
    }

    @Transactional
    public Unite ajouter(Unite unite) {
        String nomNettoye = unite.getNom().trim();
        unite.setNom(nomNettoye);
        unite.setSymbole(unite.getSymbole().trim());
        if (uniteRepository.existsByNomIgnoreCase(nomNettoye)) {
            throw new MetierException("Une unité portant le nom « " + nomNettoye + " » existe déjà.");
        }
        return uniteRepository.save(unite);
    }

    @Transactional
    public Unite modifier(Long id, Unite donnees) {
        Unite existante = trouverParId(id);
        String nomNettoye = donnees.getNom().trim();
        if (uniteRepository.existsByNomIgnoreCaseAndIdNot(nomNettoye, id)) {
            throw new MetierException("Une autre unité porte déjà le nom « " + nomNettoye + " ».");
        }
        existante.setNom(nomNettoye);
        existante.setSymbole(donnees.getSymbole().trim());
        return uniteRepository.save(existante);
    }

    @Transactional
    public void supprimer(Long id) {
        Unite existante = trouverParId(id);
        if (produitRepository.existsByUniteId(id)) {
            throw new MetierException(
                    "Impossible de supprimer l'unité « " + existante.getNom()
                            + " » : elle est utilisée par au moins un produit.");
        }
        uniteRepository.delete(existante);
    }
}
