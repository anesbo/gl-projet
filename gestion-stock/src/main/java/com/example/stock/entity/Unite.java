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
@Table(name = "unites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Unite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'unité est obligatoire.")
    @Size(max = 60, message = "Le nom ne doit pas dépasser 60 caractères.")
    @Column(nullable = false, unique = true, length = 60)
    private String nom;

    @NotBlank(message = "Le symbole est obligatoire.")
    @Size(max = 20, message = "Le symbole ne doit pas dépasser 20 caractères.")
    @Column(nullable = false, length = 20)
    private String symbole;
}
