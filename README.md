# Kestrel Commerce — Spring Boot REST API & Boutique Admin

Projet universitaire (**ESCT / ISAMM — 2026-2027**) : une API REST e-commerce complète en **Spring Boot** connectée en temps réel à une **Console d'Administration** et une **Boutique Client** (**React 19 + Vite**).

---

## Structure du projet

```text
FrameWork-Project/
├── backend/       # API REST Spring Boot 4 (Java 21, Spring Data JPA, H2 / MySQL)
├── frontend/      # Admin Console + Boutique Client (React 19, Vite)
│   └── public/images/  # Images produits locales + fallback automatique
├── database/      # Script SQL MySQL (schéma + données de test)
└── postman/       # Collection Postman v2.1 (71 requêtes : CRUD, associations, erreurs)
```

---

## 1. Prérequis (à installer une seule fois)

- **Git**
- **Java 21** (JDK 21+)
- **Node.js 20+** et **npm**
- *(Optionnel)* **MySQL 8+** uniquement si vous voulez remplacer la base en mémoire H2

Vérifiez vos versions dans un terminal :

```bash
java -version
node -v
npm -v
```

---

## 2. Cloner le projet

```bash
git clone https://github.com/Youssef-Khalfaoui/FrameWork-Project.git
cd FrameWork-Project
```

---

## 3. Lancer le Backend (Terminal 1)

Le projet inclut le Maven Wrapper (`mvnw` / `mvnw.cmd`) : **aucune installation de Maven n'est nécessaire**.

**macOS / Linux :**
```bash
cd backend
./mvnw spring-boot:run
```

**Windows (PowerShell) :**
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Attendez le message `Tomcat started on port 8088` (port **8088**).

- **API REST :** `http://localhost:8088/api/v1`
- **Console H2 (base en mémoire) :** `http://localhost:8088/h2-console`
  - **JDBC URL :** *(voir `backend/src/main/resources/application.properties`)*
  - **User :** `sa` | **Password :** *(laisser vide)*
- Au démarrage, `DataSeeder` crée automatiquement **3 boutiques**, **8 catégories**, **47 produits**, **7 clients** et **8 commandes**.

### Optionnel : Utiliser MySQL à la place de H2

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

*(Configurez vos identifiants MySQL dans `backend/src/main/resources/application-mysql.properties`. Un export complet schéma + données de test est disponible dans `database/kestrel_commerce_mysql.sql`.)*

---

## 4. Lancer le Frontend (Terminal 2)

Ouvrez un **nouveau terminal** à la racine du projet :

```bash
cd frontend
npm install
npm run dev
```

Ouvrez **`http://localhost:5173/`** dans votre navigateur.

*(Le serveur Vite redirige automatiquement les requêtes `/api/v1/...` vers `http://localhost:8088`.)*

---

## 5. Comment utiliser l'application

### A. Console d'Administration (`Admin Console`)
- **Overview :** Tableau de bord avec le chiffre d'affaires, les commandes en attente, le nombre de produits/boutiques et les alertes de stock faible (`<= 5`).
- **Store scope (barre latérale) :** Filtre les commandes et les produits par boutique.
- **Orders :** Consultez les commandes, filtrez par statut et mettez à jour le statut (`PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`).
- **Products / Categories / Customers / Merchant Stores :** Créez, recherchez, modifiez ou supprimez des éléments en temps réel.

### B. Boutique Client (`Boutique`)
1. Cliquez sur **View Boutique** dans la barre supérieure.
2. Filtrez par **boutique**, par **catégorie** ou via la barre de **recherche**.
3. Cliquez sur un produit pour voir ses détails, ou cliquez sur **Select** pour l'ajouter au panier (**Bag**).
4. Ouvrez **Bag**, ajustez les quantités, saisissez une adresse de livraison et cliquez sur **Complete Order**.
5. Revenez sur **Admin Console** pour voir la nouvelle commande apparaître et le stock se mettre à jour.

---

## 6. Principaux endpoints API (`/api/v1`)

| Ressource | Endpoints principaux |
| :--- | :--- |
| **Dashboard** | `GET /dashboard/summary` |
| **Boutiques** | `GET / POST /stores`, `GET / PUT / DELETE /stores/{id}`, `GET /stores/search` |
| **Catégories** | `GET / POST /categories`, `GET / PUT / DELETE /categories/{id}`, `GET /categories/search` |
| **Produits** | `GET / POST /products`, `GET / PUT / DELETE /products/{id}`, `GET /products/low-stock`, `GET /products/search` |
| **Clients** | `GET / POST /customers`, `GET / PUT / DELETE /customers/{id}`, `GET /customers/search` |
| **Commandes** | `GET / POST /orders`, `GET / PUT / DELETE /orders/{id}`, `PATCH /orders/{id}/status`, `GET /orders/search` |
| **Lignes de commande** | `GET / POST /order-items`, `GET / PUT / DELETE /order-items/{id}` |

---

## 7. Collection Postman

Importez `postman/Kestrel_Commerce_API.postman_collection.json` dans **Postman** :
- **7 dossiers** (`Dashboard`, `MerchantStore`, `Category`, `Product`, `Customer`, `CustomerOrder`, `OrderItem`)
- **71 requêtes** couvrant tous les cas normaux (`200`, `201`, `204`) et les cas d'erreur (`400`, `404`, `409`).
