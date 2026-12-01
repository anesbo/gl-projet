package com.example.stock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.stock.entity.Produit;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.CategorieService;
import com.example.stock.service.ProduitService;
import com.example.stock.service.StockService;
import com.example.stock.service.UniteService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/produits")
public class ProduitController {

    private final ProduitService produitService;
    private final CategorieService categorieService;
    private final UniteService uniteService;
    private final StockService stockService;

    public ProduitController(
            ProduitService produitService,
            CategorieService categorieService,
            UniteService uniteService,
            StockService stockService) {
        this.produitService = produitService;
        this.categorieService = categorieService;
        this.uniteService = uniteService;
        this.stockService = stockService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("produits", produitService.listerTous());
        model.addAttribute("stocks", stockService.calculerStockTousProduits());
        return "produits/liste";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("produit", produitService.trouverParId(id));
            model.addAttribute("stockActuel", stockService.calculerStockDisponible(id));
            return "produits/detail";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/produits";
        }
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("produit", new Produit());
        chargerListes(model, null, null);
        model.addAttribute("edition", false);
        return "produits/formulaire";
    }

    @PostMapping("/nouveau")
    public String ajouter(
            @Valid @ModelAttribute("produit") Produit produit,
            BindingResult bindingResult,
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) Long uniteId,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (categorieId == null) {
            bindingResult.reject("categorieId", "Veuillez sélectionner une catégorie.");
        }
        if (uniteId == null) {
            bindingResult.reject("uniteId", "Veuillez sélectionner une unité.");
        }
        if (bindingResult.hasErrors()) {
            chargerListes(model, categorieId, uniteId);
            model.addAttribute("edition", false);
            return "produits/formulaire";
        }
        try {
            produitService.ajouter(produit, categorieId, uniteId);
            redirectAttributes.addFlashAttribute("succes", "Produit ajouté avec succès.");
            return "redirect:/produits";
        } catch (MetierException | RessourceIntrouvableException ex) {
            model.addAttribute("erreur", ex.getMessage());
            chargerListes(model, categorieId, uniteId);
            model.addAttribute("edition", false);
            return "produits/formulaire";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Produit produit = produitService.trouverParId(id);
            model.addAttribute("produit", produit);
            chargerListes(model, produit.getCategorie().getId(), produit.getUnite().getId());
            model.addAttribute("edition", true);
            return "produits/formulaire";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/produits";
        }
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute("produit") Produit produit,
            BindingResult bindingResult,
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) Long uniteId,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (categorieId == null) {
            bindingResult.reject("categorieId", "Veuillez sélectionner une catégorie.");
        }
        if (uniteId == null) {
            bindingResult.reject("uniteId", "Veuillez sélectionner une unité.");
        }
        if (bindingResult.hasErrors()) {
            produit.setId(id);
            chargerListes(model, categorieId, uniteId);
            model.addAttribute("edition", true);
            return "produits/formulaire";
        }
        try {
            produitService.modifier(id, produit, categorieId, uniteId);
            redirectAttributes.addFlashAttribute("succes", "Produit modifié avec succès.");
            return "redirect:/produits";
        } catch (MetierException | RessourceIntrouvableException ex) {
            produit.setId(id);
            model.addAttribute("erreur", ex.getMessage());
            chargerListes(model, categorieId, uniteId);
            model.addAttribute("edition", true);
            return "produits/formulaire";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String confirmationSuppression(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("produit", produitService.trouverParId(id));
            return "produits/confirmation-suppression";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/produits";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            produitService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Produit supprimé avec succès.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/produits";
    }

    private void chargerListes(Model model, Long selectedCategorieId, Long selectedUniteId) {
        model.addAttribute("categories", categorieService.listerToutes());
        model.addAttribute("unites", uniteService.listerToutes());
        model.addAttribute("selectedCategorieId", selectedCategorieId);
        model.addAttribute("selectedUniteId", selectedUniteId);
    }
}
