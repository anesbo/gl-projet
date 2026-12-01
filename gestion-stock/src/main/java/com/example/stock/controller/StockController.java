package com.example.stock.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.stock.service.ProduitService;
import com.example.stock.service.StockService;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stockService;
    private final ProduitService produitService;

    public StockController(StockService stockService, ProduitService produitService) {
        this.stockService = stockService;
        this.produitService = produitService;
    }

    @GetMapping
    public String inventaire(Model model) {
        model.addAttribute("inventaire", stockService.genererInventaire());
        return "stock/inventaire";
    }

    @GetMapping("/mouvements")
    public String mouvements(
            @RequestParam(required = false) Long produitId,
            Model model) {
        model.addAttribute("mouvements", stockService.listerMouvements(produitId));
        model.addAttribute("produits", produitService.listerTous());
        model.addAttribute("selectedProduitId", produitId);
        return "stock/mouvements";
    }
}
