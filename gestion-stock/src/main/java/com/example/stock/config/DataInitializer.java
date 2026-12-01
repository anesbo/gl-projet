package com.example.stock.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.stock.entity.BonLivraison;
import com.example.stock.entity.BonSortie;
import com.example.stock.entity.Categorie;
import com.example.stock.entity.Fournisseur;
import com.example.stock.entity.Produit;
import com.example.stock.entity.ServiceBeneficiaire;
import com.example.stock.entity.Unite;
import com.example.stock.repository.CategorieRepository;
import com.example.stock.service.BonLivraisonService;
import com.example.stock.service.BonSortieService;
import com.example.stock.service.CategorieService;
import com.example.stock.service.FournisseurService;
import com.example.stock.service.ProduitService;
import com.example.stock.service.ServiceBeneficiaireService;
import com.example.stock.service.UniteService;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final CategorieRepository categorieRepository;
    private final CategorieService categorieService;
    private final UniteService uniteService;
    private final FournisseurService fournisseurService;
    private final ServiceBeneficiaireService serviceBeneficiaireService;
    private final ProduitService produitService;
    private final BonLivraisonService bonLivraisonService;
    private final BonSortieService bonSortieService;

    public DataInitializer(
            CategorieRepository categorieRepository,
            CategorieService categorieService,
            UniteService uniteService,
            FournisseurService fournisseurService,
            ServiceBeneficiaireService serviceBeneficiaireService,
            ProduitService produitService,
            BonLivraisonService bonLivraisonService,
            BonSortieService bonSortieService) {
        this.categorieRepository = categorieRepository;
        this.categorieService = categorieService;
        this.uniteService = uniteService;
        this.fournisseurService = fournisseurService;
        this.serviceBeneficiaireService = serviceBeneficiaireService;
        this.produitService = produitService;
        this.bonLivraisonService = bonLivraisonService;
        this.bonSortieService = bonSortieService;
    }

    @Override
    public void run(String... args) {
        if (categorieRepository.count() > 0) {
            return;
        }

        // 1. Catégories (6)
        Categorie catBureau = categorieService.ajouter(Categorie.builder()
                .nom("Fournitures de bureau")
                .description("Papeterie, ramettes, classeurs et fournitures administratives")
                .build());
        Categorie catInfo = categorieService.ajouter(Categorie.builder()
                .nom("Matériel informatique")
                .description("Périphériques, câbles réseau, stockage et consommables d'impression")
                .build());
        Categorie catEntretien = categorieService.ajouter(Categorie.builder()
                .nom("Produits d'entretien")
                .description("Nettoyage, désinfection et hygiène des locaux")
                .build());
        Categorie catLabo = categorieService.ajouter(Categorie.builder()
                .nom("Équipements de laboratoire")
                .description("Composants électroniques, instruments et consommables de TP")
                .build());
        Categorie catRepro = categorieService.ajouter(Categorie.builder()
                .nom("Imprimerie et reprographie")
                .description("Encres, papiers spéciaux et reliures")
                .build());
        Categorie catMobilier = categorieService.ajouter(Categorie.builder()
                .nom("Petit équipement et sécurité")
                .description("Rallonges, multiprises, éclairage et signalétique")
                .build());

        // 2. Unités (6)
        Unite uPiece = uniteService.ajouter(Unite.builder().nom("Pièce").symbole("pcs").build());
        Unite uRamette = uniteService.ajouter(Unite.builder().nom("Ramette").symbole("ram").build());
        Unite uLitre = uniteService.ajouter(Unite.builder().nom("Litre").symbole("L").build());
        Unite uBoite = uniteService.ajouter(Unite.builder().nom("Boîte").symbole("bte").build());
        Unite uKg = uniteService.ajouter(Unite.builder().nom("Kilogramme").symbole("kg").build());
        Unite uRouleau = uniteService.ajouter(Unite.builder().nom("Rouleau").symbole("rlx").build());

        // 3. Fournisseurs (6)
        Fournisseur fAtlas = fournisseurService.ajouter(Fournisseur.builder()
                .nom("Atlas Papeterie SARL")
                .telephone("034 47 12 80")
                .email("contact@atlas-papeterie.dz")
                .adresse("Zone industrielle Ouled Salah, Jijel")
                .build());
        Fournisseur fNumidia = fournisseurService.ajouter(Fournisseur.builder()
                .nom("Numidia Tech Distribution")
                .telephone("034 49 65 11")
                .email("ventes@numidia-tech.dz")
                .adresse("Boulevard de l'ALN, Jijel")
                .build());
        Fournisseur fBaraka = fournisseurService.ajouter(Fournisseur.builder()
                .nom("El-Baraka Hygiène Pro")
                .telephone("034 51 20 34")
                .email("commandes@elbaraka-hygiene.dz")
                .adresse("Rue Emir Abdelkader, Taher")
                .build());
        Fournisseur fMaghrebLab = fournisseurService.ajouter(Fournisseur.builder()
                .nom("Maghreb Lab & Électronique")
                .telephone("031 86 44 20")
                .email("devis@maghreblab.dz")
                .adresse("Zone d'activité Palma, Constantine")
                .build());
        Fournisseur fPrintEst = fournisseurService.ajouter(Fournisseur.builder()
                .nom("Print-Est Consommables")
                .telephone("036 92 18 05")
                .email("commercial@print-est.dz")
                .adresse("Cité Yahiaoui, Sétif")
                .build());
        fournisseurService.ajouter(Fournisseur.builder()
                .nom("BatiÉlec Services")
                .telephone("034 48 90 12")
                .email("appro@batielec-jijel.dz")
                .adresse("Route nationale 43, El Milia")
                .build());

        // 4. Services bénéficiaires (6)
        ServiceBeneficiaire sInfo = serviceBeneficiaireService.ajouter(ServiceBeneficiaire.builder()
                .nom("Département Informatique")
                .responsable("Dr. Karim Benali")
                .telephone("034 50 11 02")
                .build());
        ServiceBeneficiaire sScolarite = serviceBeneficiaireService.ajouter(ServiceBeneficiaire.builder()
                .nom("Service Scolarité")
                .responsable("Mme Nadia Meziane")
                .telephone("034 50 11 18")
                .build());
        ServiceBeneficiaire sBiblio = serviceBeneficiaireService.ajouter(ServiceBeneficiaire.builder()
                .nom("Bibliothèque Centrale")
                .responsable("M. Youssef Haddad")
                .telephone("034 50 11 45")
                .build());
        ServiceBeneficiaire sLabo = serviceBeneficiaireService.ajouter(ServiceBeneficiaire.builder()
                .nom("Laboratoire Systèmes & Réseaux")
                .responsable("Dr. Amine Boudiaf")
                .telephone("034 50 11 63")
                .build());
        ServiceBeneficiaire sAdmin = serviceBeneficiaireService.ajouter(ServiceBeneficiaire.builder()
                .nom("Administration Générale")
                .responsable("M. Rachid Khelifi")
                .telephone("034 50 11 09")
                .build());
        ServiceBeneficiaire sMaint = serviceBeneficiaireService.ajouter(ServiceBeneficiaire.builder()
                .nom("Service Maintenance")
                .responsable("M. Sofiane Mansouri")
                .telephone("034 50 11 77")
                .build());

        // 5. Produits (14)
        Produit pPapier = produitService.ajouter(
                Produit.builder().code("PAP-A4").designation("Papier A4 80g (500 feuilles)").seuilAlerte(25).build(),
                catBureau.getId(), uRamette.getId());
        Produit pMarqueur = produitService.ajouter(
                Produit.builder().code("MAR-TAB").designation("Marqueurs tableau blanc (lot de 10)").seuilAlerte(10).build(),
                catBureau.getId(), uBoite.getId());
        Produit pStylo = produitService.ajouter(
                Produit.builder().code("STY-BLEU").designation("Stylos bille bleus (boîte de 50)").seuilAlerte(8).build(),
                catBureau.getId(), uBoite.getId());
        Produit pChemise = produitService.ajouter(
                Produit.builder().code("CHM-A4").designation("Chemises cartonnées A4 (lot de 100)").seuilAlerte(10).build(),
                catBureau.getId(), uBoite.getId());
        Produit pToner85 = produitService.ajouter(
                Produit.builder().code("TON-85A").designation("Toner laser noir HP 85A").seuilAlerte(5).build(),
                catInfo.getId(), uPiece.getId());
        Produit pCable = produitService.ajouter(
                Produit.builder().code("CAB-RJ45").designation("Câble réseau RJ45 Cat6 3m").seuilAlerte(10).build(),
                catInfo.getId(), uPiece.getId());
        Produit pSouris = produitService.ajouter(
                Produit.builder().code("SOU-USB").designation("Souris optique filaire USB").seuilAlerte(6).build(),
                catInfo.getId(), uPiece.getId());
        Produit pCleUsb = produitService.ajouter(
                Produit.builder().code("USB-64G").designation("Clé USB 3.2 64 Go").seuilAlerte(8).build(),
                catInfo.getId(), uPiece.getId());
        Produit pDetergent = produitService.ajouter(
                Produit.builder().code("DET-5L").designation("Détergent multi-surfaces concentré").seuilAlerte(15).build(),
                catEntretien.getId(), uLitre.getId());
        Produit pGel = produitService.ajouter(
                Produit.builder().code("GEL-HYD").designation("Solution hydroalcoolique").seuilAlerte(10).build(),
                catEntretien.getId(), uLitre.getId());
        Produit pArduino = produitService.ajouter(
                Produit.builder().code("LAB-UNO").designation("Kit carte microcontrôleur + câbles").seuilAlerte(6).build(),
                catLabo.getId(), uPiece.getId());
        Produit pSoudure = produitService.ajouter(
                Produit.builder().code("LAB-ETA").designation("Fil d'étain électronique 0.8mm").seuilAlerte(4).build(),
                catLabo.getId(), uKg.getId());
        Produit pEncre = produitService.ajouter(
                Produit.builder().code("REP-ENC").designation("Cartouche encre copieur noir").seuilAlerte(4).build(),
                catRepro.getId(), uPiece.getId());
        Produit pMultiprise = produitService.ajouter(
                Produit.builder().code("SEC-MPR6").designation("Multiprise 6 postes avec parafoudre").seuilAlerte(5).build(),
                catMobilier.getId(), uPiece.getId());

        // 6. Bons de livraison (5 VALIDÉ, 1 BROUILLON, 1 ANNULÉ)
        BonLivraison bl1 = bonLivraisonService.creerBrouillon(
                "BL-2026-0001",
                LocalDate.now().minusDays(21),
                fAtlas.getId(),
                List.of(pPapier.getId(), pMarqueur.getId(), pStylo.getId(), pChemise.getId()),
                List.of(120, 22, 18, 25),
                List.of(new BigDecimal("850.00"), new BigDecimal("620.00"), new BigDecimal("1150.00"), new BigDecimal("940.00")));
        bonLivraisonService.valider(bl1.getId());

        BonLivraison bl2 = bonLivraisonService.creerBrouillon(
                "BL-2026-0002",
                LocalDate.now().minusDays(16),
                fNumidia.getId(),
                List.of(pToner85.getId(), pCable.getId(), pSouris.getId(), pCleUsb.getId()),
                List.of(10, 40, 20, 15),
                List.of(new BigDecimal("4200.00"), new BigDecimal("450.00"), new BigDecimal("980.00"), new BigDecimal("1350.00")));
        bonLivraisonService.valider(bl2.getId());

        BonLivraison bl3 = bonLivraisonService.creerBrouillon(
                "BL-2026-0003",
                LocalDate.now().minusDays(12),
                fBaraka.getId(),
                List.of(pDetergent.getId(), pGel.getId()),
                List.of(45, 25),
                List.of(new BigDecimal("310.00"), new BigDecimal("480.00")));
        bonLivraisonService.valider(bl3.getId());

        BonLivraison bl4 = bonLivraisonService.creerBrouillon(
                "BL-2026-0004",
                LocalDate.now().minusDays(8),
                fMaghrebLab.getId(),
                List.of(pArduino.getId(), pSoudure.getId(), pMultiprise.getId()),
                List.of(18, 6, 12),
                List.of(new BigDecimal("2650.00"), new BigDecimal("3400.00"), new BigDecimal("1450.00")));
        bonLivraisonService.valider(bl4.getId());

        BonLivraison bl5 = bonLivraisonService.creerBrouillon(
                "BL-2026-0005",
                LocalDate.now().minusDays(4),
                fPrintEst.getId(),
                List.of(pEncre.getId(), pPapier.getId()),
                List.of(8, 40),
                List.of(new BigDecimal("5900.00"), new BigDecimal("860.00")));
        bonLivraisonService.valider(bl5.getId());

        // Cancelled delivery note (demonstrates zero impact on stock)
        BonLivraison blAnnule = bonLivraisonService.creerBrouillon(
                "BL-2026-0006",
                LocalDate.now().minusDays(3),
                fNumidia.getId(),
                List.of(pToner85.getId()),
                List.of(12),
                List.of(new BigDecimal("4300.00")));
        bonLivraisonService.annuler(blAnnule.getId());

        // Open draft delivery note ready for editing, validation or cancellation
        bonLivraisonService.creerBrouillon(
                "BL-2026-0007",
                LocalDate.now(),
                fAtlas.getId(),
                List.of(pMarqueur.getId(), pToner85.getId(), pEncre.getId()),
                List.of(15, 8, 5),
                List.of(new BigDecimal("630.00"), new BigDecimal("4150.00"), new BigDecimal("5850.00")));

        // 7. Bons de sortie (4 VALIDÉ, 1 BROUILLON, 1 ANNULÉ)
        BonSortie bs1 = bonSortieService.creerBrouillon(
                "BS-2026-0001",
                LocalDate.now().minusDays(14),
                sScolarite.getId(),
                List.of(pPapier.getId(), pChemise.getId(), pToner85.getId()),
                List.of(55, 12, 4));
        bonSortieService.valider(bs1.getId());

        BonSortie bs2 = bonSortieService.creerBrouillon(
                "BS-2026-0002",
                LocalDate.now().minusDays(10),
                sInfo.getId(),
                List.of(pMarqueur.getId(), pCable.getId(), pSouris.getId(), pCleUsb.getId()),
                List.of(14, 18, 12, 10));
        bonSortieService.valider(bs2.getId());

        BonSortie bs3 = bonSortieService.creerBrouillon(
                "BS-2026-0003",
                LocalDate.now().minusDays(6),
                sLabo.getId(),
                List.of(pArduino.getId(), pSoudure.getId(), pMultiprise.getId()),
                List.of(10, 4, 8));
        bonSortieService.valider(bs3.getId());

        BonSortie bs4 = bonSortieService.creerBrouillon(
                "BS-2026-0004",
                LocalDate.now().minusDays(2),
                sAdmin.getId(),
                List.of(pPapier.getId(), pEncre.getId(), pToner85.getId(), pDetergent.getId()),
                List.of(40, 8, 3, 32));
        bonSortieService.valider(bs4.getId());

        // Cancelled exit note (zero impact on stock)
        BonSortie bsAnnule = bonSortieService.creerBrouillon(
                "BS-2026-0005",
                LocalDate.now().minusDays(1),
                sBiblio.getId(),
                List.of(pStylo.getId(), pPapier.getId()),
                List.of(5, 15));
        bonSortieService.annuler(bsAnnule.getId());

        // Open draft exit note ready for editing, validation or cancellation
        bonSortieService.creerBrouillon(
                "BS-2026-0006",
                LocalDate.now(),
                sMaint.getId(),
                List.of(pGel.getId(), pCable.getId()),
                List.of(6, 5));
    }
}
