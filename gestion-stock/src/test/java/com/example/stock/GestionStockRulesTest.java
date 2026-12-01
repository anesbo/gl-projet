package com.example.stock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.dto.TableauDeBordStats;
import com.example.stock.entity.BonLivraison;
import com.example.stock.entity.BonSortie;
import com.example.stock.entity.Categorie;
import com.example.stock.entity.Fournisseur;
import com.example.stock.entity.MouvementStock;
import com.example.stock.entity.Produit;
import com.example.stock.entity.ServiceBeneficiaire;
import com.example.stock.entity.StatutBon;
import com.example.stock.entity.TypeDocument;
import com.example.stock.entity.TypeMouvement;
import com.example.stock.entity.Unite;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.StockInsuffisantException;
import com.example.stock.service.BonLivraisonService;
import com.example.stock.service.BonSortieService;
import com.example.stock.service.CategorieService;
import com.example.stock.service.FournisseurService;
import com.example.stock.service.ProduitService;
import com.example.stock.service.ServiceBeneficiaireService;
import com.example.stock.service.StockService;
import com.example.stock.service.TableauDeBordService;
import com.example.stock.service.UniteService;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class GestionStockRulesTest {

    @Autowired private FournisseurService fournisseurService;
    @Autowired private ServiceBeneficiaireService serviceBeneficiaireService;
    @Autowired private CategorieService categorieService;
    @Autowired private UniteService uniteService;
    @Autowired private ProduitService produitService;
    @Autowired private BonLivraisonService bonLivraisonService;
    @Autowired private BonSortieService bonSortieService;
    @Autowired private StockService stockService;
    @Autowired private TableauDeBordService tableauDeBordService;

    @Test
    void refuseDoublonFournisseurEtSuppressionCategorieOuUniteUtilisee() {
        fournisseurService.ajouter(Fournisseur.builder().nom("Alpha Supply").build());
        assertThatThrownBy(() -> fournisseurService.ajouter(Fournisseur.builder().nom("alpha supply").build()))
                .isInstanceOf(MetierException.class);

        Categorie cat = categorieService.ajouter(Categorie.builder().nom("Papeterie").build());
        Unite unite = uniteService.ajouter(Unite.builder().nom("Ramette").symbole("ram").build());
        produitService.ajouter(
                Produit.builder().code("P-001").designation("Papier A4").seuilAlerte(10).build(),
                cat.getId(), unite.getId());

        assertThatThrownBy(() -> categorieService.supprimer(cat.getId()))
                .isInstanceOf(MetierException.class);
        assertThatThrownBy(() -> uniteService.supprimer(unite.getId()))
                .isInstanceOf(MetierException.class);
    }

    @Test
    void workflowCompletBonsStockInvariantsEtTableauDeBord() {
        Fournisseur fournisseur = fournisseurService.ajouter(Fournisseur.builder().nom("Fournisseur Test").build());
        ServiceBeneficiaire service = serviceBeneficiaireService.ajouter(
                ServiceBeneficiaire.builder().nom("Labo Info").responsable("M. Ali").build());
        Categorie cat = categorieService.ajouter(Categorie.builder().nom("Informatique").build());
        Unite unite = uniteService.ajouter(Unite.builder().nom("Pièce").symbole("pcs").build());

        Produit p1 = produitService.ajouter(
                Produit.builder().code("CLAV-01").designation("Clavier USB").seuilAlerte(5).build(),
                cat.getId(), unite.getId());
        Produit p2 = produitService.ajouter(
                Produit.builder().code("SOUR-01").designation("Souris optique").seuilAlerte(10).build(),
                cat.getId(), unite.getId());

        // Rule 1, 2, 3: Draft multi-line delivery does NOT modify stock before validation
        BonLivraison bl = bonLivraisonService.creerBrouillon(
                "BL-TEST-01", LocalDate.now(), fournisseur.getId(),
                List.of(p1.getId(), p2.getId()),
                List.of(12, 8),
                List.of(new BigDecimal("1500.00"), new BigDecimal("800.00")));
        assertThat(bl.getStatut()).isEqualTo(StatutBon.BROUILLON);
        assertThat(stockService.calculerStockDisponible(p1.getId())).isZero();

        // Draft line edit while BROUILLON
        Long premiereLigneId = bl.getLignes().get(0).getId();
        bonLivraisonService.modifierLigne(bl.getId(), premiereLigneId, p1.getId(), 15, new BigDecimal("1400.00"));

        // Validate delivery -> stock updated + movements traceable
        bonLivraisonService.valider(bl.getId());
        assertThat(stockService.calculerStockDisponible(p1.getId())).isEqualTo(15);
        assertThat(stockService.calculerStockDisponible(p2.getId())).isEqualTo(8);

        // Cannot modify validated bon
        assertThatThrownBy(() -> bonLivraisonService.ajouterLigne(bl.getId(), p1.getId(), 2, BigDecimal.TEN))
                .isInstanceOf(MetierException.class);

        // Rule 4: Cancelled bon generates zero stock movements
        BonLivraison blAnnule = bonLivraisonService.creerBrouillon(
                "BL-TEST-ANNULE", LocalDate.now(), fournisseur.getId(),
                List.of(p1.getId()), List.of(50), List.of(BigDecimal.TEN));
        bonLivraisonService.annuler(blAnnule.getId());
        assertThat(stockService.calculerStockDisponible(p1.getId())).isEqualTo(15);

        // Rule 6: Exit exceeding available stock (including split across 2 lines) is rejected
        BonSortie bsTropGrand = bonSortieService.creerBrouillon(
                "BS-TEST-ERR", LocalDate.now(), service.getId(),
                List.of(p1.getId(), p1.getId()),
                List.of(10, 6));
        assertThatThrownBy(() -> bonSortieService.valider(bsTropGrand.getId()))
                .isInstanceOf(StockInsuffisantException.class);
        assertThat(stockService.calculerStockDisponible(p1.getId())).isEqualTo(15);

        // Valid exit updates stock and creates traceable SORTIE movement
        BonSortie bsValide = bonSortieService.creerBrouillon(
                "BS-TEST-OK", LocalDate.now(), service.getId(),
                List.of(p1.getId()), List.of(10));
        bonSortieService.valider(bsValide.getId());
        assertThat(stockService.calculerStockDisponible(p1.getId())).isEqualTo(5);

        // Rule 5: Traceability check
        List<MouvementStock> mouvementsP1 = stockService.listerMouvements(p1.getId());
        assertThat(mouvementsP1).hasSize(2);
        assertThat(mouvementsP1).anyMatch(m -> m.getType() == TypeMouvement.ENTREE
                && m.getTypeDocument() == TypeDocument.BON_LIVRAISON
                && "BL-TEST-01".equals(m.getNumeroDocument()));
        assertThat(mouvementsP1).anyMatch(m -> m.getType() == TypeMouvement.SORTIE
                && m.getTypeDocument() == TypeDocument.BON_SORTIE
                && "BS-TEST-OK".equals(m.getNumeroDocument()));

        // Dashboard aggregation & alerts (p1=5 <= 5, p2=8 <= 10 -> both in alert)
        TableauDeBordStats stats = tableauDeBordService.calculerStatistiques();
        assertThat(stats.nbProduits()).isEqualTo(2);
        assertThat(stats.nbFournisseurs()).isEqualTo(1);
        assertThat(stats.nbServices()).isEqualTo(1);
        assertThat(stats.nbBonsLivraisonValides()).isEqualTo(1);
        assertThat(stats.nbBonsSortieValides()).isEqualTo(1);
        assertThat(stats.alertesStock()).hasSize(2);
    }
}
