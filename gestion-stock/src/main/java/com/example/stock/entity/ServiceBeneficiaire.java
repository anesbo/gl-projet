package com.example.stock.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "services_beneficiaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ServiceBeneficiaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du service est obligatoire.")
    @Size(max = 120, message = "Le nom ne doit pas dépasser 120 caractères.")
    @Column(nullable = false, unique = true, length = 120)
    private String nom;

    @NotBlank(message = "Le nom du responsable est obligatoire.")
    @Size(max = 120, message = "Le responsable ne doit pas dépasser 120 caractères.")
    @Column(nullable = false, length = 120)
    private String responsable;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères.")
    @Column(length = 30)
    private String telephone;
}
