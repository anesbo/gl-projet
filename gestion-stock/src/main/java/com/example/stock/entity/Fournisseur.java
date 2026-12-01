package com.example.stock.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "fournisseurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du fournisseur est obligatoire.")
    @Size(max = 120, message = "Le nom ne doit pas dépasser 120 caractères.")
    @Column(nullable = false, unique = true, length = 120)
    private String nom;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères.")
    @Column(length = 30)
    private String telephone;

    @Email(message = "L'adresse email n'est pas valide.")
    @Size(max = 120, message = "L'email ne doit pas dépasser 120 caractères.")
    @Column(length = 120)
    private String email;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères.")
    @Column(length = 255)
    private String adresse;
}
