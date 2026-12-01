package com.example.stock.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.stock.entity.BonLivraison;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.BonLivraisonService;
import com.example.stock.service.FournisseurService;
import com.example.stock.service.ProduitService;

@Controller
@RequestMapping("/bons-livraison")
public class BonLivraisonController {

    private final BonLivraisonService bonLivraisonService;
    private final FournisseurService fournisseurService;
    private final ProduitService produitService;

    public BonLivraisonController(
            BonLivraisonService bonLivraisonService,
            FournisseurService fournisseurService,
            ProduitService produitService) {
        this.bonLivraisonService = bonLivraisonService;
        this.fournisseurService = fournisseurService;
        this.produitService = produitService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("bons", bonLivraisonService.listerTous());
        return "bons-livraison/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("numeroSuggere", bonLivraisonService.genererProchainNumero());
        model.addAttribute("dateAujourdhui", LocalDate.now());
        model.addAttribute("fournisseurs", fournisseurService.listerTous());
        model.addAttribute("produits", produitService.listerTous());
        return "bons-livraison/formulaire";
    }

    @PostMapping("/nouveau")
    public String creerBrouillon(
            @RequestParam(required = false) String numero,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long fournisseurId,
            @RequestParam(required = false) List<Long> produitIds,
            @RequestParam(required = false) List<Integer> quantites,
            @RequestParam(required = false) List<BigDecimal> prixUnitaires,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            BonLivraison bon = bonLivraisonService.creerBrouillon(
                    numero, date, fournisseurId, produitIds, quantites, prixUnitaires);
            redirectAttributes.addFlashAttribute("succes", "Brouillon " + bon.getNumero() + " créé.");
            return "redirect:/bons-livraison/" + bon.getId();
        } catch (MetierException | RessourceIntrouvableException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("numeroSuggere", numero != null && !numero.isBlank() ? numero : bonLivraisonService.genererProchainNumero());
            model.addAttribute("dateAujourdhui", date != null ? date : LocalDate.now());
            model.addAttribute("selectedFournisseurId", fournisseurId);
            model.addAttribute("fournisseurs", fournisseurService.listerTous());
            model.addAttribute("produits", produitService.listerTous());
            return "bons-livraison/formulaire";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("bon", bonLivraisonService.trouverDetailParId(id));
            model.addAttribute("produits", produitService.listerTous());
            return "bons-livraison/detail";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/bons-livraison";
        }
    }

    @PostMapping("/{id}/lignes")
    public String ajouterLigne(
            @PathVariable Long id,
            @RequestParam Long produitId,
            @RequestParam Integer quantite,
            @RequestParam BigDecimal prixUnitaire,
            RedirectAttributes redirectAttributes) {
        try {
            bonLivraisonService.ajouterLigne(id, produitId, quantite, prixUnitaire);
            redirectAttributes.addFlashAttribute("succes", "Ligne ajoutée au brouillon.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-livraison/" + id;
    }

    @PostMapping("/{id}/lignes/{ligneId}/modifier")
    public String modifierLigne(
            @PathVariable Long id,
            @PathVariable Long ligneId,
            @RequestParam Long produitId,
            @RequestParam Integer quantite,
            @RequestParam BigDecimal prixUnitaire,
            RedirectAttributes redirectAttributes) {
        try {
            bonLivraisonService.modifierLigne(id, ligneId, produitId, quantite, prixUnitaire);
            redirectAttributes.addFlashAttribute("succes", "Ligne mise à jour.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-livraison/" + id;
    }

    @PostMapping("/{id}/lignes/{ligneId}/supprimer")
    public String supprimerLigne(
            @PathVariable Long id,
            @PathVariable Long ligneId,
            RedirectAttributes redirectAttributes) {
        try {
            bonLivraisonService.supprimerLigne(id, ligneId);
            redirectAttributes.addFlashAttribute("succes", "Ligne supprimée du brouillon.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-livraison/" + id;
    }

    @PostMapping("/{id}/valider")
    public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonLivraison bon = bonLivraisonService.valider(id);
            redirectAttributes.addFlashAttribute(
                    "succes", "Bon de livraison " + bon.getNumero() + " validé et entrées en stock enregistrées.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-livraison/" + id;
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonLivraison bon = bonLivraisonService.annuler(id);
            redirectAttributes.addFlashAttribute(
                    "succes", "Bon de livraison " + bon.getNumero() + " annulé (aucun impact sur le stock).");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-livraison/" + id;
    }
}
