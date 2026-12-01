package com.example.stock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.stock.service.TableauDeBordService;

@Controller
public class AccueilController {

    private final TableauDeBordService tableauDeBordService;

    public AccueilController(TableauDeBordService tableauDeBordService) {
        this.tableauDeBordService = tableauDeBordService;
    }

    @GetMapping({"/", "/tableau-de-bord"})
    public String tableauDeBord(Model model) {
        model.addAttribute("stats", tableauDeBordService.calculerStatistiques());
        return "tableau-de-bord";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse() {
        return "acces-refuse";
    }
}
