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

import com.example.stock.entity.ServiceBeneficiaire;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.service.ServiceBeneficiaireService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/services")
public class ServiceBeneficiaireController {

    private final ServiceBeneficiaireService serviceBeneficiaireService;

    public ServiceBeneficiaireController(ServiceBeneficiaireService serviceBeneficiaireService) {
        this.serviceBeneficiaireService = serviceBeneficiaireService;
    }

    @GetMapping
    public String lister(Model model) {
        model.addAttribute("services", serviceBeneficiaireService.listerTous());
        return "services/liste";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("serviceBeneficiaire", serviceBeneficiaireService.trouverParId(id));
            return "services/detail";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/services";
        }
    }

    @GetMapping("/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("serviceBeneficiaire", new ServiceBeneficiaire());
        model.addAttribute("edition", false);
        return "services/formulaire";
    }

    @PostMapping("/nouveau")
    public String ajouter(
            @Valid @ModelAttribute("serviceBeneficiaire") ServiceBeneficiaire serviceBeneficiaire,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("edition", false);
            return "services/formulaire";
        }
        try {
            serviceBeneficiaireService.ajouter(serviceBeneficiaire);
            redirectAttributes.addFlashAttribute("succes", "Service bénéficiaire ajouté avec succès.");
            return "redirect:/services";
        } catch (MetierException ex) {
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", false);
            return "services/formulaire";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("serviceBeneficiaire", serviceBeneficiaireService.trouverParId(id));
            model.addAttribute("edition", true);
            return "services/formulaire";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/services";
        }
    }

    @PostMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            @Valid @ModelAttribute("serviceBeneficiaire") ServiceBeneficiaire serviceBeneficiaire,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            serviceBeneficiaire.setId(id);
            model.addAttribute("edition", true);
            return "services/formulaire";
        }
        try {
            serviceBeneficiaireService.modifier(id, serviceBeneficiaire);
            redirectAttributes.addFlashAttribute("succes", "Service bénéficiaire modifié avec succès.");
            return "redirect:/services";
        } catch (MetierException | RessourceIntrouvableException ex) {
            serviceBeneficiaire.setId(id);
            model.addAttribute("erreur", ex.getMessage());
            model.addAttribute("edition", true);
            return "services/formulaire";
        }
    }

    @GetMapping("/{id}/supprimer")
    public String confirmationSuppression(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("serviceBeneficiaire", serviceBeneficiaireService.trouverParId(id));
            return "services/confirmation-suppression";
        } catch (RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/services";
        }
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            serviceBeneficiaireService.supprimer(id);
            redirectAttributes.addFlashAttribute("succes", "Service bénéficiaire supprimé avec succès.");
        } catch (MetierException | RessourceIntrouvableException ex) {
            redirectAttributes.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/services";
    }
}
