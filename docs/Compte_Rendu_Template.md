# Mini-Projet : Développement d'une API REST avec Spring Boot
## Plateforme d'Administration E-Commerce (Inspirée de Shopizer Admin)

**Établissement :** ESCT / ISAMM  
**Année Universitaire :** 2026–2027  
**Binôme :** `[NOM1 Prénom1]` & `[NOM2 Prénom2]`  
**Date de soutenance :** 11–12 Décembre 2026  

---

## 1. Présentation du sujet

Ce projet consiste à concevoir et développer une **API REST complète avec Spring Boot** dédiée à l'administration d'une plateforme e-commerce multi-boutiques, inspirée de l'architecture de **Shopizer**.  
L'application permet de gérer les boutiques (`MerchantStore`), le catalogue de catégories (`Category`) et de produits (`Product`), le fichier clients (`Customer`), ainsi que le cycle de vie complet des commandes (`CustomerOrder` et `OrderItem`) avec contrôle automatique des stocks et calcul des totaux.

---

## 2. Architecture technique

L'application suit rigoureusement l'architecture en couches :
- `com.esct.shopizer.model` : entités JPA, contraintes de validation Bean Validation, relations bidirectionnelles (`mappedBy`) et prévention des boucles JSON via `@JsonIgnore` / `@JsonIgnoreProperties`.
- `com.esct.shopizer.repository` : interfaces héritant de `JpaRepository` avec requêtes dérivées (`findBy...`, `existsBy...`, etc.).
- `com.esct.shopizer.service` : règles métier (unicité des codes/SKU/emails, gestion du stock à la création/annulation de commande, validation des transitions de statut), injection par constructeur.
- `com.esct.shopizer.controller` : contrôleurs REST exposant `/api/v1/**`, injectant uniquement les services (jamais les repositories).
- `com.esct.shopizer.exception` : gestion centralisée des erreurs HTTP (`400`, `404`, `409`) via `@RestControllerAdvice`.

---

## 3. Schéma de la base de données

La base de données comprend **6 entités JPA** (7 tables en incluant la table de jointure `product_categories`) :

```mermaid
erDiagram
    MERCHANT_STORES ||--o{ CATEGORIES : contains
    MERCHANT_STORES ||--o{ PRODUCTS : sells
    MERCHANT_STORES ||--o{ CUSTOMERS : registers
    MERCHANT_STORES ||--o{ CUSTOMER_ORDERS : processes
    PRODUCTS }o--o{ CATEGORIES : "belongs to (product_categories)"
    CUSTOMERS ||--o{ CUSTOMER_ORDERS : places
    CUSTOMER_ORDERS ||--|{ ORDER_ITEMS : contains
    PRODUCTS ||--o{ ORDER_ITEMS : "ordered in"
```

### Détail des tables
1. **`merchant_stores`** : `id` (PK), `code` (UNIQUE), `name`, `currency`, `default_language`, `email`, `phone`, `active`
2. **`categories`** : `id` (PK), `code` (UNIQUE), `name`, `description`, `sort_order`, `visible`, `store_id` (FK → `merchant_stores`)
3. **`products`** : `id` (PK), `sku` (UNIQUE), `name`, `description`, `price`, `stock_quantity`, `active`, `image_url`, `created_at`, `store_id` (FK → `merchant_stores`)
4. **`product_categories`** (table d'association `@ManyToMany`) : `product_id` (FK), `category_id` (FK)
5. **`customers`** : `id` (PK), `first_name`, `last_name`, `email` (UNIQUE), `phone`, `billing_address`, `city`, `country`, `store_id` (FK → `merchant_stores`)
6. **`customer_orders`** : `id` (PK), `order_number` (UNIQUE), `status`, `total_amount`, `shipping_address`, `order_date`, `store_id` (FK), `customer_id` (FK)
7. **`order_items`** : `id` (PK), `quantity`, `unit_price`, `line_total`, `order_id` (FK), `product_id` (FK)

---

## 4. Tableau des endpoints REST (`/api/v1`)

| Entité | Méthode | URL | Rôle | Codes HTTP |
|---|---|---|---|---|
| **MerchantStore** | `GET` | `/api/v1/stores` | Lister toutes les boutiques | `200` |
| | `GET` | `/api/v1/stores/{id}` | Consulter une boutique | `200`, `404` |
| | `GET` | `/api/v1/stores/search?name=&active=` | Rechercher des boutiques | `200` |
| | `GET` | `/api/v1/stores/{id}/products` | Produits d'une boutique | `200`, `404` |
| | `POST` | `/api/v1/stores` | Créer une boutique | `201`, `400`, `409` |
| | `PUT` | `/api/v1/stores/{id}` | Modifier une boutique | `200`, `400`, `404`, `409` |
| | `DELETE` | `/api/v1/stores/{id}` | Supprimer une boutique | `204`, `404`, `409` |
| **Category** | `GET` | `/api/v1/categories` | Lister les catégories | `200` |
| | `GET` | `/api/v1/categories/{id}` | Consulter une catégorie | `200`, `404` |
| | `GET` | `/api/v1/categories/{id}/products` | Produits d'une catégorie | `200`, `404` |
| | `GET` | `/api/v1/categories/search?name=` | Rechercher par nom | `200` |
| | `POST` | `/api/v1/categories` | Créer une catégorie | `201`, `400`, `404`, `409` |
| | `PUT` | `/api/v1/categories/{id}` | Modifier une catégorie | `200`, `400`, `404`, `409` |
| | `DELETE` | `/api/v1/categories/{id}` | Supprimer une catégorie | `204`, `404`, `409` |
| **Product** | `GET` | `/api/v1/products` | Lister les produits | `200` |
| | `GET` | `/api/v1/products/{id}` | Consulter un produit | `200`, `404` |
| | `GET` | `/api/v1/products/search?name=&minPrice=&maxPrice=&active=` | Recherche multi-critères | `200`, `400` |
| | `GET` | `/api/v1/products/low-stock?threshold=5` | Alertes stock faible | `200`, `400` |
| | `POST` | `/api/v1/products` | Créer un produit | `201`, `400`, `404`, `409` |
| | `PUT` | `/api/v1/products/{id}` | Modifier un produit | `200`, `400`, `404`, `409` |
| | `POST` | `/api/v1/products/{pId}/categories/{cId}` | Associer produit ↔ catégorie | `200`, `400`, `404` |
| | `DELETE` | `/api/v1/products/{id}` | Supprimer un produit | `204`, `404`, `409` |
| **Customer** | `GET` | `/api/v1/customers` | Lister les clients | `200` |
| | `GET` | `/api/v1/customers/{id}` | Consulter un client | `200`, `404` |
| | `GET` | `/api/v1/customers/{id}/orders` | Commandes d'un client | `200`, `404` |
| | `GET` | `/api/v1/customers/search?keyword=&city=` | Rechercher un client | `200` |
| | `POST` | `/api/v1/customers` | Créer un client | `201`, `400`, `404`, `409` |
| | `PUT` | `/api/v1/customers/{id}` | Modifier un client | `200`, `400`, `404`, `409` |
| | `DELETE` | `/api/v1/customers/{id}` | Supprimer un client | `204`, `404`, `409` |
| **CustomerOrder** | `GET` | `/api/v1/orders` | Lister les commandes | `200` |
| | `GET` | `/api/v1/orders/{id}` | Consulter une commande | `200`, `404` |
| | `GET` | `/api/v1/orders/{id}/items` | Lignes d'une commande | `200`, `404` |
| | `GET` | `/api/v1/orders/search?status=&storeId=` | Filtrer les commandes | `200` |
| | `POST` | `/api/v1/orders` | Créer une commande (déduit stock) | `201`, `400`, `404`, `409` |
| | `PATCH` | `/api/v1/orders/{id}/status?status=` | Mettre à jour le statut | `200`, `404`, `409` |
| | `DELETE` | `/api/v1/orders/{id}` | Supprimer une commande | `204`, `404`, `409` |
| **OrderItem** | `GET` | `/api/v1/order-items` | Lister les lignes | `200` |
| | `GET` | `/api/v1/order-items/{id}` | Consulter une ligne | `200`, `404` |
| | `POST` | `/api/v1/order-items` | Ajouter une ligne | `201`, `400`, `404`, `409` |
| | `PUT` | `/api/v1/order-items/{id}` | Modifier quantité | `200`, `400`, `404`, `409` |
| | `DELETE` | `/api/v1/order-items/{id}` | Supprimer une ligne | `204`, `404`, `409` |
| **Dashboard** | `GET` | `/api/v1/dashboard/summary` | Indicateurs KPI globaux | `200` |

---

## 5. Tests Postman

Importer `postman/Shopizer_Admin_API.postman_collection.json` dans Postman (Collection v2.1).  
Exécuter chaque dossier (`1. MerchantStores` → `7. Dashboard`) et insérer ici les captures d'écran des requêtes/réponses (cas normaux + cas d'erreur `400`, `404`, `409`).

---

## 6. Interface Front-End (Optionnelle)

Interface d'administration construite avec **React 19 + Meta Astryx (`@astryxdesign/core`)** et les principes **Unslop** (hiérarchie claire, espacements réguliers, palette sobre, zéro bruit visuel).  
Insérer ici les captures d'écran du Dashboard, du Catalogue Produits, des Commandes et des Clients.
