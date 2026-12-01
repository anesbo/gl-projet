package com.example.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.Fournisseur;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.repository.BonLivraisonRepository;
import com.example.stock.repository.FournisseurRepository;

@Service
@Transactional(readOnly = true)
public class FournisseurService {

    private final FournisseurRepository fournisseurRepository;
    private final BonLivraisonRepository bonLivraisonRepository;

    public FournisseurService(
            FournisseurRepository fournisseurRepository,
            BonLivraisonRepository bonLivraisonRepository) {
        this.fournisseurRepository = fournisseurRepository;
        this.bonLivraisonRepository = bonLivraisonRepository;
    }

    public List<Fournisseur> listerTous() {
        return fournisseurRepository.findAllByOrderByNomAsc();
    }

    public Fournisseur trouverParId(Long id) {
        return fournisseurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Fournisseur introuvable (id=" + id + ")."));
    }

    @Transactional
    public Fournisseur ajouter(Fournisseur fournisseur) {
        String nomNettoye = fournisseur.getNom().trim();
        fournisseur.setNom(nomNettoye);
        if (fournisseurRepository.existsByNomIgnoreCase(nomNettoye)) {
            throw new MetierException("Un fournisseur portant le nom « " + nomNettoye + " » existe déjà.");
        }
        return fournisseurRepository.save(fournisseur);
    }

    @Transactional
    public Fournisseur modifier(Long id, Fournisseur donnees) {
        Fournisseur existant = trouverParId(id);
        String nomNettoye = donnees.getNom().trim();
        if (fournisseurRepository.existsByNomIgnoreCaseAndIdNot(nomNettoye, id)) {
            throw new MetierException("Un autre fournisseur porte déjà le nom « " + nomNettoye + " ».");
        }
        existant.setNom(nomNettoye);
        existant.setTelephone(donnees.getTelephone());
        existant.setEmail(donnees.getEmail());
        existant.setAdresse(donnees.getAdresse());
        return fournisseurRepository.save(existant);
    }

    @Transactional
    public void supprimer(Long id) {
        Fournisseur existant = trouverParId(id);
        if (bonLivraisonRepository.existsByFournisseurId(id)) {
            throw new MetierException(
                    "Impossible de supprimer le fournisseur « " + existant.getNom()
                            + " » : il est associé à au moins un bon de livraison.");
        }
        fournisseurRepository.delete(existant);
    }
}
