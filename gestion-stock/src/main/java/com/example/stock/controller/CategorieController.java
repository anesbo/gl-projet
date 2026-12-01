package com.example.stock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.stock.entity.Categorie;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.CategorieService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("categories", categorieService.listerToutes());
        return "categories/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("categorie", new Categorie());
        model.addAttribute("edition", false);
        return "categories/formulaire";
    }

    @PostMapping("/nouveau")
    public String ajouter(
            @Valid @ModelAttribute("categorie") Categorie categorie,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("edition", false);
            return "categories/formulaire";
        }
        try {
            categorieService.ajouter(categorie);
            redirectAttributes.addFlashAttribute("succes", "Catégorie ajoutée avec succès.");
            return "redirect:/categories";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", false);
            return "categories/formulaire";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("categorie", categorieService.trouverParId(id));
            model.addAttribute("edition", true);
            return "categories/formulaire";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/categories";
        }
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute("categorie") Categorie categorie,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            categorie.setId(id);
            model.addAttribute("edition", true);
            return "categories/formulaire";
        }
        try {
            categorieService.modifier(id, categorie);
            redirectAttributes.addFlashAttribute("succes", "Catégorie modifiée avec succès.");
            return "redirect:/categories";
        } catch (MetierException | RessourceIntrouvableException ex) {
            categorie.setId(id);
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", true);
            return "categories/formulaire";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String confirmationSuppression(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("categorie", categorieService.trouverParId(id));
            return "categories/confirmation-suppression";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/categories";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categorieService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Catégorie supprimée avec succès.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
