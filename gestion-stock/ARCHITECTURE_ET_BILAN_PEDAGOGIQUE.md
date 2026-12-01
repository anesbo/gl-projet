# Architecture, Modèle de Données et Bilan Pédagogique

Ce document regroupe les livrables de conception et de compréhension demandés aux **Étapes 3, 9.1 et 12** du TP *Gestion de Stock (Spring Boot)*.

---

## 1. Étape 3 — Architecture multicouche cible (7 modules)

```mermaid
flowchart TD
    UI["Présentation — Web\nThymeleaf · Bootstrap 5 · Controllers\n(reçoit les requêtes HTTP, prépare le modèle, choisit la vue)"]
    SVC["Métier — Service\nServices applicatifs · Règles de gestion · @Transactional\n(orchestre les opérations et garantit les invariants de stock)"]
    REPO["Accès aux données — Repository\nSpring Data JPA · Hibernate · Entités JPA\n(charge et persiste les objets)"]
    DB[("Persistance\nBase H2 locale ./data/gestion-stock")]

    UI --> SVC --> REPO --> DB
```

### Cartographie des 7 modules

| # | Module | Entity | Repository | Service | Controller | Vues Thymeleaf |
|---|---|---|---|---|---|---|
| 1 | **Fournisseurs** | `Fournisseur` | `FournisseurRepository` | `FournisseurService` | `FournisseurController` | `fournisseurs/{liste, detail, formulaire, confirmation-suppression}` |
| 2 | **Produits (Catégories & Unités)** | `Produit`, `Categorie`, `Unite` | `ProduitRepository`, `CategorieRepository`, `UniteRepository` | `ProduitService`, `CategorieService`, `UniteService` | `ProduitController`, `CategorieController`, `UniteController` | `produits/*`, `categories/*`, `unites/*` |
| 3 | **Services bénéficiaires** | `ServiceBeneficiaire` | `ServiceBeneficiaireRepository` | `ServiceBeneficiaireService` | `ServiceBeneficiaireController` | `services/{liste, detail, formulaire, confirmation-suppression}` |
| 4 | **Bons de livraison** | `BonLivraison`, `LigneBonLivraison`, `StatutBon` | `BonLivraisonRepository` | `BonLivraisonService` | `BonLivraisonController` | `bons-livraison/{liste, formulaire, detail}` |
| 5 | **Bons de sortie** | `BonSortie`, `LigneBonSortie`, `StatutBon` | `BonSortieRepository` | `BonSortieService` | `BonSortieController` | `bons-sortie/{liste, formulaire, detail}` |
| 6 | **Stock** | `MouvementStock`, `TypeMouvement`, `TypeDocument` | `MouvementStockRepository` | `StockService` | `StockController` | `stock/{inventaire, mouvements}` |
| 7 | **Tableau de bord** | *(Agrégation des entités)* | *(Via `TableauDeBordService` & `StockService`)* | `TableauDeBordService` | `AccueilController` | `tableau-de-bord`, `login`, `acces-refuse` |

### Où placer les validations et les modifications de stock ?
- **Validations de forme** (`@NotBlank`, `@Min`, `@Email`, `@Valid`) : déclarées sur les entités et vérifiées dans le **Controller** avant appel au Service.
- **Validations métier et modifications de stock** (unicité du nom/code, blocage de suppression si référencé, interdiction de modifier un bon hors `BROUILLON`, vérification du stock disponible avant sortie, création atomique des mouvements) : **exclusivement dans la couche Service**, protégées par `@Transactional` (notamment `BonLivraisonService.valider`, `BonSortieService.valider`, `StockService.enregistrerEntree/Sortie`). Les Controllers ne manipulent jamais directement les Repositories et ne modifient jamais le stock.

---

## 2. Étape 9.1 — Modèle de données des bons et mouvements

```mermaid
classDiagram
    class Fournisseur {
        +Long id
        +String nom
        +String telephone
        +String email
        +String adresse
    }
    class ServiceBeneficiaire {
        +Long id
        +String nom
        +String responsable
        +String telephone
    }
    class Produit {
        +Long id
        +String code
        +String designation
        +Integer seuilAlerte
    }
    class StatutBon {
        <<enumeration>>
        BROUILLON
        VALIDE
        ANNULE
    }
    class BonLivraison {
        +Long id
        +String numero
        +LocalDate date
        +StatutBon statut
        +ajouterLigne()
        +supprimerLigne()
        +getMontantTotal()
    }
    class LigneBonLivraison {
        +Long id
        +Integer quantite
        +BigDecimal prixUnitaire
        +getSousTotal()
    }
    class BonSortie {
        +Long id
        +String numero
        +LocalDate date
        +StatutBon statut
        +ajouterLigne()
        +supprimerLigne()
    }
    class LigneBonSortie {
        +Long id
        +Integer quantite
    }
    class MouvementStock {
        +Long id
        +LocalDateTime date
        +TypeMouvement type
        +Integer quantite
        +TypeDocument typeDocument
        +String numeroDocument
        +Long documentId
    }

    Fournisseur "1" --> "0..*" BonLivraison : fournit
    BonLivraison "1" *-- "1..*" LigneBonLivraison : cascade ALL / orphanRemoval
    LigneBonLivraison "0..*" --> "1" Produit : concerne

    ServiceBeneficiaire "1" --> "0..*" BonSortie : bénéficie
    BonSortie "1" *-- "1..*" LigneBonSortie : cascade ALL / orphanRemoval
    LigneBonSortie "0..*" --> "1" Produit : concerne

    MouvementStock "0..*" --> "1" Produit : trace
```

### Justification des choix JPA (`cascade` et `orphanRemoval`)
- **`cascade = CascadeType.ALL`** sur `BonLivraison.lignes` et `BonSortie.lignes` : une ligne n'a aucun sens indépendamment de son bon (composition forte). Sauvegarder l'en-tête persiste automatiquement toutes ses lignes.
- **`orphanRemoval = true`** : retirer une ligne de la liste d'un brouillon (`bon.supprimerLigne(ligne)`) la supprime automatiquement en base de données.
- **Aucune cascade vers `Fournisseur`, `ServiceBeneficiaire` ou `Produit`** : ces entités maîtresses ont un cycle de vie indépendant et ne doivent jamais être supprimées lorsqu'un bon change.

---

## 3. Étape 12 — Bilan théorique et compréhension du projet

### Point 1 : Spring Web, structure du projet et `pom.xml`
- **Rôle de Spring Web (`spring-boot-starter-webmvc`)** : fournit le serveur Tomcat embarqué, le `DispatcherServlet` qui reçoit les requêtes HTTP et les annotations de routage (`@Controller`, `@GetMapping`, `@PostMapping`, `@PathVariable`, `@RequestParam`).
- **Structure des dossiers** :
  - `src/main/java/com/example/stock/` : code source découpé en `config`, `controller`, `dto`, `entity`, `exception`, `repository`, `service`.
  - `src/main/resources/` : `application.properties`, vues `templates/` et CSS `static/css/app.css`.
  - `src/test/java/com/example/stock/` : tests automatisés JUnit 5.
- **`pom.xml`** : déclare le parent `spring-boot-starter-parent` (4.1.3), Java 21 et les starters (`webmvc`, `data-jpa`, `thymeleaf`, `security`, `validation`, `h2console`, `devtools`, `lombok`). Un *starter* regroupe des dépendances compatibles entre elles.
- **Classe principale** : `GestionStockApplication` annotée `@SpringBootApplication` (combine `@Configuration`, `@EnableAutoConfiguration`, `@ComponentScan`).

> **Récapitulatif (3 lignes)**
> 1. `pom.xml` assemble les starters Spring Boot compatibles sans gérer manuellement chaque version.
> 2. `GestionStockApplication` démarre Tomcat embarqué et scanne tous les beans du package `com.example.stock`.
> 3. Spring Web route les URL HTTP vers nos contrôleurs via `@GetMapping` et `@PostMapping`.

**QCM 1 :** Quelle annotation active à la fois l'auto-configuration et le scan des composants Spring ?
- A) `@RestController` · **B) `@SpringBootApplication`** · C) `@Entity`

**QCM 2 :** Quel fichier déclare les dépendances Maven et la version de Java du projet ?
- A) `application.properties` · **B) `pom.xml`** · C) `SecurityConfig.java`

---

### Point 2 : Architecture multicouche et modèle MVC
- **Architecture multicouche** : chaque couche a une responsabilité unique (`Controller` -> `Service` -> `Repository` -> `Base H2`). Modifier la persistance ne casse pas les vues, et la logique métier reste testable sans navigateur.
- **Modèle MVC dans Spring** :
  - **M (Model)** : données préparées pour la vue (`model.addAttribute("fournisseurs", ...)`).
  - **V (View)** : templates HTML Thymeleaf (`templates/fournisseurs/liste.html`).
  - **C (Controller)** : `FournisseurController`, qui reçoit la requête HTTP, délègue au Service et retourne le nom de la vue.

> **Récapitulatif (3 lignes)**
> 1. L'architecture en couches isole la présentation, les règles métier et l'accès aux données.
> 2. En MVC, le Controller remplit le `Model` et choisit le nom de la vue Thymeleaf à afficher.
> 3. Les règles critiques (stock, unicité, transactions) restent strictement dans la couche Service.

**QCM 1 :** Dans notre projet, quelle couche est autorisée à appeler `FournisseurRepository` ?
- A) `FournisseurController` · **B) `FournisseurService`** · C) `fournisseurs/liste.html`

**QCM 2 :** Que retourne généralement une méthode d'un `@Controller` Spring MVC avec Thymeleaf ?
- A) Une requête SQL · **B) Le nom logique de la vue (ou une redirection `redirect:/...`)** · C) Une table H2

---

### Point 3 : Controller vs Service vs Repository vs Entity/Hibernate
| Composant | Rôle concret | Exemple dans le projet |
|---|---|---|
| **Controller (`@Controller`)** | Point d'entrée HTTP : lit les paramètres, valide le formulaire (`@Valid`), appelle le Service et renvoie la vue. | `BonSortieController.valider(Long id, ...)` appelle `bonSortieService.valider(id)` puis redirige. |
| **Service (`@Service`)** | Applique les règles métier et gère les transactions (`@Transactional`). | `BonSortieService.valider()` vérifie le statut `BROUILLON`, cumule les quantités par produit, lève `StockInsuffisantException` si besoin et enregistre les sorties. |
| **Repository (`JpaRepository`)** | Génère automatiquement les requêtes CRUD et JPQL (`@Query`) sans écrire d'implémentation. | `MouvementStockRepository.calculerStockProduit(Long produitId)` somme les `ENTREE` moins les `SORTIE`. |
| **Entity JPA (`@Entity`) / Hibernate** | Mappe une classe Java vers une table SQL ; Hibernate génère les requêtes SQL et le schéma (`ddl-auto=update`). | `Produit` mappe la table `produits` avec ses clés étrangères `@ManyToOne` vers `Categorie` et `Unite`. |

> **Récapitulatif (3 lignes)**
> 1. L'Entity décrit la structure persistante, et Hibernate la traduit en tables/requêtes SQL.
> 2. Le Repository expose l'accès CRUD et `@Query` sur une Entity sans code SQL répétitif.
> 3. Le Service porte les règles métier transactionnelles, tandis que le Controller orchestre HTTP et vues.

**QCM 1 :** Quelle interface génère automatiquement `findAll()`, `findById()`, `save()` et `delete()` ?
- **A) `JpaRepository<T, ID>`** · B) `SecurityFilterChain` · C) `CommandLineRunner`

**QCM 2 :** Où est définie la requête JPQL calculant le stock d'un produit ?
- A) `StockController` · **B) `MouvementStockRepository` (`@Query`)** · C) `Produit.java`

---

### Point 4 : Parcours complet d'une requête
Prenons la validation d'un bon de sortie (`POST /bons-sortie/1/valider`) :
1. **Navigateur** envoie `POST /bons-sortie/1/valider` avec le jeton CSRF et le cookie de session.
2. **Spring Security (`SecurityFilterChain`)** vérifie l'authentification, le rôle `ROLE_ADMIN` et le jeton CSRF.
3. **Controller (`BonSortieController.valider`)** reçoit l'identifiant `1` et appelle `bonSortieService.valider(1L)`.
4. **Service (`BonSortieService.valider`)** ouvre une transaction `@Transactional`, charge le bon via `bonSortieRepository.findDetailById(1L)`, vérifie le stock via `stockService.calculerStockDisponible(...)`, puis crée les `MouvementStock` (`SORTIE`) et passe le statut à `VALIDE`.
5. **Repository / Hibernate / H2** exécutent les `SELECT`, `INSERT` (mouvements) et `UPDATE` (statut du bon) dans `./data/gestion-stock`.
6. **Retour vers la vue** : le Controller ajoute un message flash (`succes` ou `erreur`) et retourne `redirect:/bons-sortie/1` (motif Post/Redirect/Get), ce qui recharge la vue `bons-sortie/detail.html` à jour.

> **Récapitulatif (3 lignes)**
> 1. Chaque requête traverse d'abord les filtres Spring Security avant d'atteindre le Controller.
> 2. Le Controller délègue au Service transactionnel, qui s'appuie sur le Repository et Hibernate pour lire/écrire dans H2.
> 3. Après une action `POST`, la redirection `redirect:/...` évite la double soumission lors d'un rafraîchissement.

**QCM 1 :** Que se passe-t-il si une `StockInsuffisantException` est levée en milieu de méthode `@Transactional` ?
- A) Les premières lignes restent enregistrées · **B) Toute la transaction est annulée (rollback)** · C) Le serveur s'arrête

**QCM 2 :** Pourquoi utilise-t-on `return "redirect:/bons-sortie/" + id;` après un `POST` ?
- **A) Appliquer Post/Redirect/Get et éviter de rejouer l'action avec F5** · B) Désactiver CSRF · C) Vider la base H2

---

### Point 5 : Controller Spring MVC vs Page Thymeleaf
- **Controller (`ProduitController`)** : code Java qui prépare les données (`produits`, `categories`, `unites`) et choisit la vue.
- **Page Thymeleaf (`templates/produits/formulaire.html`)** : gabarit HTML rendu **côté serveur** avant d'être envoyé au navigateur.
- **Expressions Thymeleaf clés utilisées dans le projet** :
  - `th:text="${p.designation}"` : insère du texte échappé (protection XSS).
  - `th:each="p : ${produits}"` : boucle sur une collection.
  - `th:if="${bon.statut.name() == 'BROUILLON'}"` : affichage conditionnel (boutons Valider/Annuler).
  - `th:object="${fournisseur}"` + `th:field="*{nom}"` : liaison bidirectionnelle entre formulaire HTML et objet Java.
  - `th:href="@{/produits/{id}(id=${p.id})}"` et `th:action="@{/fournisseurs/nouveau}"` : construction d'URL et injection automatique du champ caché `_csrf`.
  - `th:replace="~{fragments/layout :: sidebar}"` : réutilisation du menu commun.
  - `sec:authorize="hasRole('ADMIN')"` : masque les actions réservées à l'administrateur.

> **Récapitulatif (3 lignes)**
> 1. Le Controller prépare le modèle Java ; Thymeleaf génère le HTML final côté serveur.
> 2. `th:object` et `th:field` relient automatiquement les champs du formulaire aux attributs de l'entité.
> 3. `th:action` ajoute automatiquement le jeton CSRF requis par Spring Security sur chaque formulaire `POST`.

**QCM 1 :** Quelle expression Thymeleaf injecte automatiquement le jeton CSRF dans un formulaire `POST` ?
- A) `th:text` · **B) `th:action`** · C) `th:each`

**QCM 2 :** À quoi sert `sec:authorize="hasRole('ADMIN')"` dans `fragments/layout.html` ?
- **A) Afficher un bloc HTML uniquement aux utilisateurs ayant le rôle ADMIN** · B) Remplacer `SecurityFilterChain` · C) Chiffrer les mots de passe

---

## 4. Java classique vs Spring Boot (IoC et DI)

### Métaphore de l'Inversion de Contrôle (IoC)
En Java classique, votre code ressemble à un chef qui doit **lui-même acheter les ingrédients, construire la cuisine et assembler chaque ustensile** (`new`). Avec Spring (IoC), vous travaillez dans une **cuisine professionnelle gérée par un intendant** (le conteneur Spring) : vous déclarez simplement ce dont vous avez besoin dans le constructeur, et l'intendant vous le fournit prêt à l'emploi.

### Comparaison sur `FournisseurService` et `FournisseurController`

**Version SANS Spring (couplage fort, instanciation manuelle) :**
```java
// Le développeur crée et câble tout manuellement dans main()
FournisseurRepository fournisseurRepo = new JdbcFournisseurRepository(dataSource);
BonLivraisonRepository blRepo = new JdbcBonLivraisonRepository(dataSource);
FournisseurService service = new FournisseurService(fournisseurRepo, blRepo);
FournisseurController controller = new FournisseurController(service);
```

**Version AVEC Spring Boot (notre projet) :**
```java
@Service
public class FournisseurService {
    private final FournisseurRepository fournisseurRepository;
    private final BonLivraisonRepository bonLivraisonRepository;

    // Injection de dépendances par constructeur : Spring fournit automatiquement les beans
    public FournisseurService(FournisseurRepository fournisseurRepository,
                              BonLivraisonRepository bonLivraisonRepository) {
        this.fournisseurRepository = fournisseurRepository;
        this.bonLivraisonRepository = bonLivraisonRepository;
    }
}

@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {
    private final FournisseurService fournisseurService;

    public FournisseurController(FournisseurService fournisseurService) {
        this.fournisseurService = fournisseurService;
    }
}
```

### Annotations stéréotypes du projet
- `@Component` : composant générique géré par Spring (ex. `DataInitializer`).
- `@Service` : spécialisation sémantique de `@Component` pour la couche métier (ex. `FournisseurService`, `StockService`).
- `@Controller` : spécialisation pour les contrôleurs web MVC (ex. `FournisseurController`, `AccueilController`).

### Tableau comparatif
| Critère | Java classique (`new`) | Spring Boot (IoC / DI) |
|---|---|---|
| **Création des objets** | Manuelle par le développeur | Automatique par le conteneur Spring (beans singleton) |
| **Couplage** | Fort (dépendances concrètes) | Faible (injection par constructeur sur interfaces) |
| **Testabilité** | Difficile à isoler | Simple (mocks ou tests `@SpringBootTest`) |
| **Code répétitif** | Élevé (connexions JDBC, transactions, serveur) | Réduit (auto-configuration, JPA, `@Transactional`) |
| **Avantages / Limites** | Léger, zéro magie — mais verbeux sur un projet réel | Productif et structuré — nécessite de comprendre le cycle de vie des beans |

> **Récapitulatif :** Spring prend en charge la création des beans, l'injection des dépendances, la gestion des transactions (`@Transactional`), le serveur HTTP et la sécurité.
> **Questions de compréhension :**
> 1. Pourquoi préfère-t-on l'injection par constructeur (`private final ...`) à `@Autowired` sur un champ ?
> 2. Quelle différence y a-t-il entre `@Component`, `@Service` et `@Controller` pour le développeur ?

---

## 5. Tableaux de synthèse (Technologies & Règles de gestion)

### Tableau 1 : Les 11 technologies du projet
| Technologie | Rôle | Pourquoi utilisée dans le projet | Interactions | Exemple réel du projet |
|---|---|---|---|---|
| **Spring Boot** | Framework d'auto-configuration et d'exécution | Démarrer rapidement une appli Java monolithique testable | Assemble tous les starters | `GestionStockApplication.java` |
| **Spring Web MVC** | Routage HTTP et modèle MVC | Gérer les routes web et formulaires | Reçoit HTTP, appelle Services, rend Thymeleaf | `BonLivraisonController.java` |
| **Spring Container (IoC/DI)** | Création et injection des beans | Réduire le couplage et simplifier les tests | Injecte Repositories dans Services et Services dans Controllers | Constructeur de `FournisseurService` |
| **Entity JPA / Hibernate** | Mapping Objet-Relationnel (ORM) | Persister les objets Java sans écrire le DDL/SQL CRUD | Utilisé par Spring Data JPA vers H2 | `BonLivraison` (`@OneToMany`) |
| **Spring Data JPA / Repository** | Abstraction d'accès aux données | Éviter le code DAO répétitif + supporter `@Query` | Appelé par les Services | `MouvementStockRepository.calculerStockProduit` |
| **Service** | Couche métier et transactions | Centraliser les 7 règles de gestion | Orchestre Repositories et autres Services | `BonSortieService.valider` |
| **Controller** | Couche présentation serveur | Traduire requêtes HTTP en appels métier + vues | Appelle uniquement les Services | `ProduitController.java` |
| **H2 (mode fichier)** | Base relationnelle légère locale | Zéro installation externe + conservation des données | Stocke les tables dans `./data/gestion-stock` | `application.properties` |
| **Spring Security** | Authentification, rôles, CSRF | Séparer `ADMIN` et `USER` et bloquer les accès non autorisés | Filtre chaque requête avant les Controllers | `SecurityConfig.java` |
| **Thymeleaf** | Moteur de templates HTML serveur | Générer des pages dynamiques sécurisées et modulaires | Rendu par Spring MVC avec `sec:authorize` | `templates/fragments/layout.html` |
| **Bootstrap 5 (+ Icons)** | Framework CSS responsive | Sidebar fixe/offcanvas, tableaux, formulaires propres | Chargé dans `fragments/layout.html` + `app.css` | `static/css/app.css` |

### Tableau 2 : Les 7 règles de gestion par couche
| # | Règle de gestion | Couche principale | Justification dans le code |
|---|---|---|---|
| 1 | Un bon comprend un en-tête et des lignes de détail | **Entity** + **Service** | `BonLivraison` / `LigneBonLivraison` et `BonSortie` / `LigneBonSortie` avec `@OneToMany` / `@ManyToOne`. |
| 2 | Un bon peut comporter plusieurs lignes de produits | **Entity** + **Controller/Vue** | `List<LigneBon...>` + ajout dynamique de lignes dans `formulaire.html` et `detail.html`. |
| 3 | Le stock n'est modifié qu'après validation du bon | **Service** | `creerBrouillon()` et `ajouterLigne()` n'appellent pas `StockService` ; seul `valider()` crée des `MouvementStock`. |
| 4 | Un bon annulé ne modifie pas le stock | **Service** | `BonLivraisonService.annuler()` et `BonSortieService.annuler()` passent le statut à `ANNULE` sans appeler `StockService`. |
| 5 | Chaque mouvement est traçable et lié à son document d'origine | **Entity** + **Service** | `MouvementStock` enregistre `typeDocument`, `numeroDocument` et `documentId` lors de chaque validation. |
| 6 | Une sortie ne peut pas dépasser le stock disponible | **Service** + **Repository** | `BonSortieService.valider()` agrège les quantités par produit, interroge `MouvementStockRepository.calculerStockProduit` et lève `StockInsuffisantException` dans `@Transactional`. |
| 7 | Cohérence des relations fournisseurs/produits/services/bons/mouvements | **Entity** + **Service** | Clés étrangères non nulles (`optional = false`) + blocage de suppression dans `CategorieService`, `UniteService`, `FournisseurService`, `ServiceBeneficiaireService`, `ProduitService` si référencés. |

---

## 6. Concepts avancés : Lombok

### Pourquoi Lombok ?
Lombok génère automatiquement à la compilation le code répétitif Java (getters, setters, constructeurs, builder, `toString`) via des annotations.

**Sans Lombok (`Unite.java`) :** ~55 lignes (constructeur vide, constructeur complet, 3 getters, 3 setters, `toString`).
**Avec Lombok (notre `Unite.java`) :**
```java
@Entity
@Table(name = "unites")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder @ToString
public class Unite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String symbole;
}
```

### Précautions avec `@Data` sur une entité JPA
Nous avons volontairement **évité `@Data`** sur nos entités JPA (`Produit`, `BonLivraison`, `BonSortie`, etc.) :
1. **`equals` / `hashCode`** générés par `@Data` incluent tous les champs (y compris `id` qui est `null` avant persistance puis change après `save()`, ce qui casse les `Set`/`Map` et peut déclencher des requêtes lazy).
2. **`toString()`** sans exclusion parcourt les associations `@ManyToOne(LAZY)` et `@OneToMany(LAZY)`, provoquant soit une `LazyInitializationException` (avec `open-in-view=false`), soit une boucle infinie (`StackOverflowError`) sur les relations bidirectionnelles `BonLivraison <-> LigneBonLivraison`.
3. **Bonne pratique appliquée dans notre projet** : `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`, et `@ToString(exclude = {...})` sur toutes les relations JPA.

### Déclaration et activation dans Spring Tools for Eclipse (STS)
1. Dépendance dans `pom.xml` (`org.projectlombok:lombok`, `<optional>true</optional>`) + `annotationProcessorPaths` dans `maven-compiler-plugin` (déjà configuré dans notre `pom.xml`).
2. Dans Eclipse/STS : exécuter `java -jar lombok.jar` pour enregistrer l'agent dans `SpringToolSuite4.ini`, puis redémarrer l'IDE et faire `Maven -> Update Project (Alt+F5)`.

> **Récapitulatif :** Lombok supprime le code répétitif à la compilation ; sur les entités JPA, on préfère `@Getter`/`@Setter` + `@ToString(exclude=...)` plutôt que `@Data` pour éviter les bugs sur les relations lazy et les collections.
> **Questions de compréhension :**
> 1. Pourquoi `@ToString` sans `exclude` peut-il provoquer un `StackOverflowError` entre `BonLivraison` et `LigneBonLivraison` ?
> 2. Pourquoi une entité JPA doit-elle obligatoirement posséder un constructeur sans argument (`@NoArgsConstructor`) ?
