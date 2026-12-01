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

import com.example.stock.entity.Fournisseur;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.FournisseurService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {

    private final FournisseurService fournisseurService;

    public FournisseurController(FournisseurService fournisseurService) {
        this.fournisseurService = fournisseurService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("fournisseurs", fournisseurService.listerTous());
        return "fournisseurs/liste";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("fournisseur", fournisseurService.trouverParId(id));
            return "fournisseurs/detail";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/fournisseurs";
        }
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        model.addAttribute("edition", false);
        return "fournisseurs/formulaire";
    }

    @PostMapping("/nouveau")
    public String ajouter(
            @Valid @ModelAttribute("fournisseur") Fournisseur fournisseur,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("edition", false);
            return "fournisseurs/formulaire";
        }
        try {
            fournisseurService.ajouter(fournisseur);
            redirectAttributes.addFlashAttribute("succes", "Fournisseur ajouté avec succès.");
            return "redirect:/fournisseurs";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", false);
            return "fournisseurs/formulaire";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("fournisseur", fournisseurService.trouverParId(id));
            model.addAttribute("edition", true);
            return "fournisseurs/formulaire";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/fournisseurs";
        }
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute("fournisseur") Fournisseur fournisseur,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            fournisseur.setId(id);
            model.addAttribute("edition", true);
            return "fournisseurs/formulaire";
        }
        try {
            fournisseurService.modifier(id, fournisseur);
            redirectAttributes.addFlashAttribute("succes", "Fournisseur modifié avec succès.");
            return "redirect:/fournisseurs";
        } catch (MetierException | RessourceIntrouvableException ex) {
            fournisseur.setId(id);
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", true);
            return "fournisseurs/formulaire";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String confirmationSuppression(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("fournisseur", fournisseurService.trouverParId(id));
            return "fournisseurs/confirmation-suppression";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/fournisseurs";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            fournisseurService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Fournisseur supprimé avec succès.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/fournisseurs";
    }
}
