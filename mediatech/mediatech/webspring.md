# Documentation du projet Mediatech

## Aperçu général

**Mediatech** est une application Spring Boot (Java 21) qui expose une API REST pour la gestion de clients, factures, produits et utilisateurs. Elle suit une architecture en couches classique :

- **Controller** → Reçoit les requêtes HTTP
- **Service** → Logique métier
- **DAO/Repository** → Accès aux données (JPA/Hibernate)
- **Models (Entities)** → Objets mappés aux tables MySQL
- **DTOs** → Objets de transfert pour la sérialisation (masque l'entité vis-à-vis du client)

---

## Stack technique

| Technologie | Version |
|---|---|
| Spring Boot | 4.0.5 |
| Java | 21 |
| MySQL | (mysql-connector-j) |
| JPA / Hibernate | spring-boot-starter-data-jpa |
| ModelMapper | 3.1.1 |
| Lombok | Dernière |
| Tests | JUnit 5 + Spring Boot Test |

---

## Structure du projet

```
mediatech/
├── pom.xml
├── src/main/java/com/fstg/mediatech/
│   ├── MediatechApplication.java          ← Point d'entrée
│   ├── controller/
│   │   └── ClientController.java          ← API REST /clients
│   ├── dao/
│   │   └── ClientRepository.java          ← Interface JPA
│   ├── dto/
│   │   ├── ClientRequestDto.java          ← DTO entrant (POST/PUT)
│   │   └── ClientResponseDto.java         ← DTO sortant (GET)
│   ├── models/
│   │   ├── ClientEntity.java              ← Entité "client"
│   │   ├── FactureEntity.java             ← Entité "facture"
│   │   ├── LigneFactureEntity.java        ← Entité "ligne_facture"
│   │   ├── LigneFactureKey.java           ← Clé composite (factureId + produitId)
│   │   ├── ProduitEntity.java             ← Entité "produits"
│   │   ├── RoleEntity.java                ← Entité "roles"
│   │   ├── UserEntity.java                ← Entité "users"
│   │   └── UserProfile.java               ← Entité profil utilisateur
│   └── services/
│       ├── ClientService.java             ← Interface du service
│       ├── ClientServiceImpl.java         ← Implémentation principale (@Primary)
│       └── ClientServiceImpl2.java        ← Implémentation secondaire (@Service("impl2"))
├── src/main/resources/
│   └── application.properties             ← Configuration DB + JPA
└── src/test/
    └── java/com/fstg/mediatech/
        └── MediatechApplicationTests.java ← Test d'intégration basique
```

---

## Explication fichier par fichier

### 1. `pom.xml` — Dépendances Maven

Définit le projet comme une application Spring Boot avec :
- **spring-boot-starter-data-jpa** → JPA + Hibernate
- **spring-boot-starter-webmvc** → REST controllers
- **mysql-connector-j** → Driver MySQL
- **lombok** → Génération automatique getters/setters/constructeurs
- **modelmapper** → Mapping entre entités et DTOs
- **spring-boot-starter-data-jpa-test** + **spring-boot-starter-webmvc-test** → Dépendances de test

### 2. `application.properties` — Configuration

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mediatech?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

- Se connecte à MySQL sur `localhost:3306`
- Crée automatiquement la base `mediatech` si elle n'existe pas
- `ddl-auto=update` → Hibernate crée/met à jour les tables automatiquement
- Pas de mot de passe MySQL (root sans mot de passe)

### 3. `MediatechApplication.java` — Point d'entrée

```java
@SpringBootApplication
@EnableJpaRepositories("com.fstg.mediatech.dao")
```
- `@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`
- `@EnableJpaRepositories` scanne le package `dao` pour trouver les repositories
- Déclare un bean `ModelMapper` disponible dans toute l'application

### 4. `ClientController.java` — API REST pour les clients

**Endpoints exposés (base : `/clients`) :**

| Méthode | URL | Description | Corps requête | Réponse |
|---|---|---|---|---|
| GET | `/clients` | Liste tous les clients | — | `List<ClientResponseDto>` |
| POST | `/clients` | Crée un client | `ClientRequestDto` | `ClientResponseDto` |
| GET | `/clients/id/{id}` | Cherche par ID | — | `ClientResponseDto` |
| GET | `/clients/nom/{nom}` | Cherche par nom | — | `ClientResponseDto` |
| PUT | `/clients/id/{id}` | Met à jour un client | `ClientRequestDto` | `ClientResponseDto` |
| DELETE | `/clients/id/{id}` | Supprime un client | — | `void` (204) |

**Logique :** Le controller ne fait que déléguer au service. Aucune logique métier ici.

### 5. `ClientRepository.java` — Accès aux données

```java
public interface ClientRepository extends JpaRepository<ClientEntity, Integer> {
    ClientEntity findByNom(String nom);
}
```
- Hérite de `JpaRepository<ClientEntity, Integer>` → CRUD automatique
- `findByNom(String nom)` → Spring Data JPA génère automatiquement la requête SQL `WHERE nom = ?`
- `@Repository` → Indique à Spring que c'est un bean repository

### 6. `ClientRequestDto.java` — DTO entrant

Contient uniquement les champs nécessaires à la **création/mise à jour** d'un client :
- `nom`, `prenom`, `telephone`

**Pourquoi pas l'ID ?** L'ID est généré automatiquement par la base, donc inutile de le demander au client.

### 7. `ClientResponseDto.java` — DTO sortant

Contient ce qui est **renvoyé** au client après une opération :
- `id`, `nom`, `prenom`, `telephone`

**Principe du DTO :** L'entité JPA (`ClientEntity`) n'est jamais exposée directement. Le DTO fait le pont entre le monde JSON et le monde JPA.

### 8. `ClientEntity.java` — Table `client`

```java
@Entity
@Table(name = "client")
public class ClientEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false)
    private String nom;
    @Column(nullable = false)
    private String prenom;

    @Column(name = "client_telephone")
    private String telephone;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FactureEntity> factures;
}
```

- `implements Serializable` → Nécessaire pour JPA (parfois optionnel selon versions)
- **`@GeneratedValue(strategy = GenerationType.AUTO)`** → Hibernate choisit la stratégie d'auto-incrémentation
- `@Column(name = "client_telephone")` → La colonne en DB s'appelle `client_telephone`, pas `telephone`
- **Relation `@OneToMany`** : Un client peut avoir plusieurs factures
  - `mappedBy = "client"` → La relation est portée par `FactureEntity.client`
  - `cascade = CascadeType.ALL` → Toute opération sur le client est propagée aux factures
  - `fetch = FetchType.LAZY` → Les factures ne sont chargées que quand on y accède (optimisation)

### 9. `FactureEntity.java` — Table `facture`

- **`@Id` manuel** → Pas de `@GeneratedValue`, l'ID doit être fourni explicitement
- `ref` → Référence de la facture
- `date` → Date de création (type `java.sql.Date`)
- **`@ManyToOne` vers `ClientEntity`** → Plusieurs factures appartiennent à un seul client
- **`@OneToMany` vers `LigneFactureEntity`** → Une facture a plusieurs lignes (produits achetés)

### 10. `LigneFactureEntity.java` + `LigneFactureKey.java` — Table de jointure avec clé composite

**LigneFactureKey** est une clé composite embarquant `factureId` + `produitId`.

**LigneFactureEntity** utilise `@EmbeddedId LigneFactureKey id` et lie :
- `@ManyToOne @MapsId("factureId")` → Associe `id.factureId` à l'entité `FactureEntity`
- `@ManyToOne @MapsId("produitId")` → Associe `id.produitId` à l'entité `ProduitEntity`
- `quantite` → Quantité du produit dans cette facture

**Logique :** Cette table permet de stocker quels produits sont dans quelle facture et en quelle quantité.

### 11. `ProduitEntity.java` — Table `produits`

- `libelle`, `ref`, `prix` (type `BigDecimal` pour l'argent), `quantite_stock`
- **`@OneToMany` vers `LigneFactureEntity`** → Un produit peut apparaître dans plusieurs factures

### 12. `RoleEntity.java` et `UserEntity.java` — Sécurité / Authentification

- **`UserEntity`** a `userId`, `username`, `password`
- Relation **`@ManyToMany`** avec `RoleEntity` via la table de jointure `user_roles`
- Relation **`@OneToOne`** avec `UserProfile` pour des infos supplémentaires (avatar, téléphone)

Ces entités sont prêtes pour une future implémentation de l'authentification (Spring Security) mais **aucun controller ou service n'est encore écrit pour les utilisateurs**.

### 13. `ClientService.java` — Interface

Définit le contrat du service client avec 6 méthodes :
- `save`, `findById`, `findByNom`, `delete`, `update`, `findAll`

### 14. `ClientServiceImpl.java` — Implémentation principale

**Logique métier :**

| Méthode | Logique |
|---|---|
| `save` | Convertit `ClientRequestDto` → `ClientEntity` via ModelMapper → sauvegarde → reconvertit → retourne `ClientResponseDto` |
| `findById` | Cherche par ID, lève `RuntimeException("Client not found")` si inexistant |
| `findByNom` | Appelle `clientRepository.findByNom(nom)` | 
| `delete` | Appelle `clientRepository.deleteById(id)` |
| `update` | Vérifie si l'ID existe → récupère l'entité existante → met à jour les champs avec ModelMapper → sauvegarde |
| `findAll` | Récupère tous les `ClientEntity` et les mappe en `List<ClientResponseDto>` |

**Annotations :**
- `@Service` → Bean Spring
- `@Primary` → Prioritaire si plusieurs implémentations

### 15. `ClientServiceImpl2.java` — Implémentation secondaire (stub)

Annotée `@Service("impl2")`, cette classe implémente `ClientService` mais toutes ses méthodes retournent `null` ou sont vides. C'est un **stub** — probablement une ébauche qui n'a pas encore été remplie.

### 16. `MediatechApplicationTests.java` — Test basique

```java
@SpringBootTest
class MediatechApplicationTests {
    @Test
    void contextLoads() {}
}
```

- `@SpringBootTest` → Démarre le contexte Spring complet
- `contextLoads()` → Vérifie que l'application démarre sans erreur (beans créés, DB accessible)

---

## Logique métier globale

1. **CRUD Clients** : L'API permet de gérer entièrement les clients (créer, lire, mettre à jour, supprimer)
2. **Modèle de facturation** : Un client a des factures, chaque facture a des lignes (produit + quantité), chaque produit a un stock.
3. **Gestion des utilisateurs** : Les entités `UserEntity`, `RoleEntity`, `UserProfile` sont définies mais **pas encore reliées à des endpoints** — le module d'authentification n'est pas implémenté.
4. **Mapping DTO ↔ Entity** : ModelMapper fait le mapping automatiquement, évitant d'écrire manuellement les getters/setters entre couches.

---

## Comment tester

### Prérequis

1. MySQL installé et en cours d'exécution sur `localhost:3306`
2. Un utilisateur MySQL `root` sans mot de passe (ou modifier `application.properties`)
3. Java 21+ installé
4. Maven installé (ou wrapper `mvnw` fourni)

### 1. Lancer l'application

```bash
# Depuis la racine du projet (celle qui contient pom.xml)
./mvnw spring-boot:run
```

L'application démarre sur `http://localhost:8080`
Les tables sont créées automatiquement dans la base `mediatech`.

### 2. Tester les endpoints avec curl

**Créer un client**
```bash
curl -X POST http://localhost:8080/clients \
  -H "Content-Type: application/json" \
  -d '{"nom":"Dupont","prenom":"Jean","telephone":"0612345678"}'
```

**Lister tous les clients**
```bash
curl http://localhost:8080/clients
```

**Chercher par ID**
```bash
curl http://localhost:8080/clients/id/1
```

**Chercher par nom**
```bash
curl http://localhost:8080/clients/nom/Dupont
```

**Mettre à jour**
```bash
curl -X PUT http://localhost:8080/clients/id/1 \
  -H "Content-Type: application/json" \
  -d '{"nom":"Dupont","prenom":"Marie","telephone":"0698765432"}'
```

**Supprimer**
```bash
curl -X DELETE http://localhost:8080/clients/id/1
```

### 3. Tester avec le test intégré

```bash
./mvnw test
```

Cela exécute `MediatechApplicationTests` qui vérifie que le contexte Spring démarre correctement.

### 4. Ajouter des tests plus poussés

Pour tester les endpoints réels, tu peux ajouter dans `src/test/java/` un test comme :

```java
package com.fstg.mediatech;

import com.fstg.mediatech.dto.ClientRequestDto;
import com.fstg.mediatech.dto.ClientResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ClientControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldCreateAndRetrieveClient() {
        ClientRequestDto request = new ClientRequestDto("Martin", "Paul", "0700000000");

        ResponseEntity<ClientResponseDto> createResponse = 
            restTemplate.postForEntity("/clients", request, ClientResponseDto.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createResponse.getBody().getNom()).isEqualTo("Martin");

        Integer id = createResponse.getBody().getId();

        ResponseEntity<ClientResponseDto> getResponse =
            restTemplate.getForEntity("/clients/id/" + id, ClientResponseDto.class);

        assertThat(getResponse.getBody().getPrenom()).isEqualTo("Paul");
    }
}
```

---

## Prochaines améliorations possibles

- [ ] **Ajouter Spring Security** : Utiliser `UserEntity` et `RoleEntity` pour implémenter l'authentification JWT
- [ ] **Controllers pour Factures/Produits** : Actuellement seuls les clients sont exposés via REST
- [ ] **Tests unitaires pour le service** : Tester `ClientServiceImpl` avec Mockito
- [ ] **Gestion des erreurs** : Remplacer les `RuntimeException` par des exceptions métier + `@ControllerAdvice`
- [ ] **Validation des DTOs** : Ajouter `@jakarta.validation.constraints.*` sur les DTOs
