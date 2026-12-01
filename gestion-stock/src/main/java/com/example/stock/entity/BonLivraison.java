package com.example.stock.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "bons_livraison")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"fournisseur", "lignes"})
public class BonLivraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le numéro du bon est obligatoire.")
    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @NotNull(message = "La date est obligatoire.")
    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutBon statut = StatutBon.BROUILLON;

    @OneToMany(mappedBy = "bonLivraison", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    @Builder.Default
    private List<LigneBonLivraison> lignes = new ArrayList<>();

    public void ajouterLigne(LigneBonLivraison ligne) {
        lignes.add(ligne);
        ligne.setBonLivraison(this);
    }

    public void supprimerLigne(LigneBonLivraison ligne) {
        lignes.remove(ligne);
        ligne.setBonLivraison(null);
    }

    public BigDecimal getMontantTotal() {
        return lignes.stream()
                .map(LigneBonLivraison::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
