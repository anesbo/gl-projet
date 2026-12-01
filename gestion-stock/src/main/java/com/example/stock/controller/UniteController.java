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

import com.example.stock.entity.Unite;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.UniteService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/unites")
public class UniteController {

    private final UniteService uniteService;

    public UniteController(UniteService uniteService) {
        this.uniteService = uniteService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("unites", uniteService.listerToutes());
        return "unites/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("unite", new Unite());
        model.addAttribute("edition", false);
        return "unites/formulaire";
    }

    @PostMapping("/nouveau")
    public String ajouter(
            @Valid @ModelAttribute("unite") Unite unite,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("edition", false);
            return "unites/formulaire";
        }
        try {
            uniteService.ajouter(unite);
            redirectAttributes.addFlashAttribute("succes", "Unité ajoutée avec succès.");
            return "redirect:/unites";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", false);
            return "unites/formulaire";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("unite", uniteService.trouverParId(id));
            model.addAttribute("edition", true);
            return "unites/formulaire";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/unites";
        }
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute("unite") Unite unite,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            unite.setId(id);
            model.addAttribute("edition", true);
            return "unites/formulaire";
        }
        try {
            uniteService.modifier(id, unite);
            redirectAttributes.addFlashAttribute("succes", "Unité modifiée avec succès.");
            return "redirect:/unites";
        } catch (MetierException | RessourceIntrouvableException ex) {
            unite.setId(id);
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", true);
            return "unites/formulaire";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String confirmationSuppression(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("unite", uniteService.trouverParId(id));
            return "unites/confirmation-suppression";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/unites";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            uniteService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Unité supprimée avec succès.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/unites";
    }
}
