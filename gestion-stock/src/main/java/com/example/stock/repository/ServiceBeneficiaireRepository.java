package com.example.stock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.stock.entity.ServiceBeneficiaire;

public interface ServiceBeneficiaireRepository extends JpaRepository<ServiceBeneficiaire, Long> {

    List<ServiceBeneficiaire> findAllByOrderByNomAsc();

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);
}
