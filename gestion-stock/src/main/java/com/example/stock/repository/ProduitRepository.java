package com.example.stock.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.stock.entity.Produit;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    @EntityGraph(attributePaths = {"categorie", "unite"})
    List<Produit> findAllByOrderByDesignationAsc();

    @EntityGraph(attributePaths = {"categorie", "unite"})
    Optional<Produit> findWithDetailsById(Long id);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByCategorieId(Long categorieId);

    boolean existsByUniteId(Long uniteId);
}
