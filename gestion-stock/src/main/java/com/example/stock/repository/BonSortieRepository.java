package com.example.stock.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.stock.entity.BonSortie;
import com.example.stock.entity.StatutBon;

public interface BonSortieRepository extends JpaRepository<BonSortie, Long> {

    @EntityGraph(attributePaths = {"serviceBeneficiaire", "lignes"})
    List<BonSortie> findAllByOrderByDateDescIdDesc();

    @Query("""
            SELECT DISTINCT b FROM BonSortie b
            JOIN FETCH b.serviceBeneficiaire
            LEFT JOIN FETCH b.lignes l
            LEFT JOIN FETCH l.produit p
            LEFT JOIN FETCH p.unite
            WHERE b.id = :id
            """)
    Optional<BonSortie> findDetailById(@Param("id") Long id);

    boolean existsByNumeroIgnoreCase(String numero);

    boolean existsByServiceBeneficiaireId(Long serviceBeneficiaireId);

    @Query("SELECT COUNT(l) > 0 FROM LigneBonSortie l WHERE l.produit.id = :produitId")
    boolean existsLigneByProduitId(@Param("produitId") Long produitId);

    long countByStatut(StatutBon statut);
}
