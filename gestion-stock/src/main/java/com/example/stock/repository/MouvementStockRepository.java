package com.example.stock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.stock.entity.MouvementStock;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    @Query("""
            SELECT COALESCE(SUM(
                CASE WHEN m.type = com.example.stock.entity.TypeMouvement.ENTREE
                     THEN m.quantite
                     ELSE -m.quantite
                END
            ), 0)
            FROM MouvementStock m
            WHERE m.produit.id = :produitId
            """)
    Integer calculerStockProduit(@Param("produitId") Long produitId);

    @Query("""
            SELECT m.produit.id, COALESCE(SUM(
                CASE WHEN m.type = com.example.stock.entity.TypeMouvement.ENTREE
                     THEN m.quantite
                     ELSE -m.quantite
                END
            ), 0)
            FROM MouvementStock m
            GROUP BY m.produit.id
            """)
    List<Object[]> calculerStockTousProduits();

    @EntityGraph(attributePaths = {"produit", "produit.unite"})
    List<MouvementStock> findAllByOrderByDateDescIdDesc();

    @EntityGraph(attributePaths = {"produit", "produit.unite"})
    List<MouvementStock> findByProduitIdOrderByDateDescIdDesc(Long produitId);

    boolean existsByProduitId(Long produitId);
}
