package com.example.stock.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.stock.entity.BonLivraison;
import com.example.stock.entity.StatutBon;

public interface BonLivraisonRepository extends JpaRepository<BonLivraison, Long> {

    @EntityGraph(attributePaths = {"fournisseur", "lignes"})
    List<BonLivraison> findAllByOrderByDateDescIdDesc();

    @Query("""
            SELECT DISTINCT b FROM BonLivraison b
            JOIN FETCH b.fournisseur
            LEFT JOIN FETCH b.lignes l
            LEFT JOIN FETCH l.produit p
            LEFT JOIN FETCH p.unite
            WHERE b.id = :id
            """)
    Optional<BonLivraison> findDetailById(@Param("id") Long id);

    boolean existsByNumeroIgnoreCase(String numero);

    boolean existsByFournisseurId(Long fournisseurId);

    @Query("SELECT COUNT(l) > 0 FROM LigneBonLivraison l WHERE l.produit.id = :produitId")
    boolean existsLigneByProduitId(@Param("produitId") Long produitId);

    long countByStatut(StatutBon statut);
}
