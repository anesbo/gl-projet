package com.example.stock.controller;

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

import com.example.stock.entity.BonSortie;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.BonSortieService;
import com.example.stock.service.ProduitService;
import com.example.stock.service.ServiceBeneficiaireService;
import com.example.stock.service.StockService;

@Controller
@RequestMapping("/bons-sortie")
public class BonSortieController {

    private final BonSortieService bonSortieService;
    private final ServiceBeneficiaireService serviceBeneficiaireService;
    private final ProduitService produitService;
    private final StockService stockService;

    public BonSortieController(
            BonSortieService bonSortieService,
            ServiceBeneficiaireService serviceBeneficiaireService,
            ProduitService produitService,
            StockService stockService) {
        this.bonSortieService = bonSortieService;
        this.serviceBeneficiaireService = serviceBeneficiaireService;
        this.produitService = produitService;
        this.stockService = stockService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("bons", bonSortieService.listerTous());
        return "bons-sortie/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireCreation(Model model) {
        model.addAttribute("numeroSuggere", bonSortieService.genererProchainNumero());
        model.addAttribute("dateAujourdhui", LocalDate.now());
        model.addAttribute("services", serviceBeneficiaireService.listerTous());
        model.addAttribute("produits", produitService.listerTous());
        model.addAttribute("stocks", stockService.calculerStockTousProduits());
        return "bons-sortie/formulaire";
    }

    @PostMapping("/nouveau")
    public String creerBrouillon(
            @RequestParam(required = false) String numero,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) List<Long> produitIds,
            @RequestParam(required = false) List<Integer> quantites,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            BonSortie bon = bonSortieService.creerBrouillon(numero, date, serviceId, produitIds, quantites);
            redirectAttributes.addFlashAttribute("succes", "Brouillon " + bon.getNumero() + " créé.");
            return "redirect:/bons-sortie/" + bon.getId();
        } catch (MetierException | RessourceIntrouvableException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("numeroSuggere", numero != null && !numero.isBlank() ? numero : bonSortieService.genererProchainNumero());
            model.addAttribute("dateAujourdhui", date != null ? date : LocalDate.now());
            model.addAttribute("selectedServiceId", serviceId);
            model.addAttribute("services", serviceBeneficiaireService.listerTous());
            model.addAttribute("produits", produitService.listerTous());
            model.addAttribute("stocks", stockService.calculerStockTousProduits());
            return "bons-sortie/formulaire";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("bon", bonSortieService.trouverDetailParId(id));
            model.addAttribute("produits", produitService.listerTous());
            model.addAttribute("stocks", stockService.calculerStockTousProduits());
            return "bons-sortie/detail";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/bons-sortie";
        }
    }

    @PostMapping("/{id}/lignes")
    public String ajouterLigne(
            @PathVariable Long id,
            @RequestParam Long produitId,
            @RequestParam Integer quantite,
            RedirectAttributes redirectAttributes) {
        try {
            bonSortieService.ajouterLigne(id, produitId, quantite);
            redirectAttributes.addFlashAttribute("succes", "Ligne ajoutée au brouillon.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-sortie/" + id;
    }

    @PostMapping("/{id}/lignes/{ligneId}/modifier")
    public String modifierLigne(
            @PathVariable Long id,
            @PathVariable Long ligneId,
            @RequestParam Long produitId,
            @RequestParam Integer quantite,
            RedirectAttributes redirectAttributes) {
        try {
            bonSortieService.modifierLigne(id, ligneId, produitId, quantite);
            redirectAttributes.addFlashAttribute("succes", "Ligne mise à jour.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-sortie/" + id;
    }

    @PostMapping("/{id}/lignes/{ligneId}/supprimer")
    public String supprimerLigne(
            @PathVariable Long id,
            @PathVariable Long ligneId,
            RedirectAttributes redirectAttributes) {
        try {
            bonSortieService.supprimerLigne(id, ligneId);
            redirectAttributes.addFlashAttribute("succes", "Ligne supprimée du brouillon.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-sortie/" + id;
    }

    @PostMapping("/{id}/valider")
    public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonSortie bon = bonSortieService.valider(id);
            redirectAttributes.addFlashAttribute(
                    "succes", "Bon de sortie " + bon.getNumero() + " validé et sorties de stock enregistrées.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-sortie/" + id;
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonSortie bon = bonSortieService.annuler(id);
            redirectAttributes.addFlashAttribute(
                    "succes", "Bon de sortie " + bon.getNumero() + " annulé (aucun impact sur le stock).");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/bons-sortie/" + id;
    }
}
