# Gestion de Stock — Application Spring Boot (MVP)

Application web monolithique en couches réalisée selon les 12 étapes du TP *Génie Logiciel — Spring Boot : application de gestion de stock*.

## Environnement technique

- **Java** : OpenJDK 21 (Eclipse Temurin)
- **Framework** : Spring Boot 4.1.3 (Spring Web MVC, Spring Data JPA, Hibernate, Spring Validation, Spring Security, Spring Boot DevTools)
- **Base de données** : H2 en mode fichier local (`./data/gestion-stock`) avec console H2 (`/h2-console`)
- **Interface** : Thymeleaf, `thymeleaf-extras-springsecurity6`, Bootstrap 5.3, Bootstrap Icons, design épuré (`static/css/app.css`)
- **Utilitaires** : Lombok

## Lancer l'application

Depuis le dossier `gestion-stock` (PowerShell) :

```powershell
$env:JAVA_HOME = "C:\Users\anes\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.1+2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd spring-boot:run
```

Puis ouvrir `http://localhost:8080`.

## Comptes de démonstration (Spring Security)

| Rôle | Identifiant | Mot de passe | Droits |
|---|---|---|---|
| **ADMIN** | `admin` | `admin123` | Accès complet aux 7 modules (CRUD, validation/annulation des bons, console H2) |
| **USER** | `user` | `user123` | Consultation uniquement : Tableau de bord, Inventaire et Historique des mouvements |

## Lancer les tests automatisés

```powershell
.\mvnw.cmd test
```

## Documentation architecture & bilan pédagogique

Voir [ARCHITECTURE_ET_BILAN_PEDAGOGIQUE.md](./ARCHITECTURE_ET_BILAN_PEDAGOGIQUE.md) pour :
- Le schéma d'architecture multicouche des 7 modules (Étape 3)
- Le diagramme de classes des bons et mouvements (Étape 9.1)
- Le bilan théorique complet, la comparaison Java classique vs Spring Boot, les tableaux de synthèse et Lombok (Étape 12)
