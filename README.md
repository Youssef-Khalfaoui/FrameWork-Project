# Kestrel Commerce — API REST Spring Boot & Boutique Admin

Projet universitaire (**ESCT / ISAMM — 2026-2027**) inspiré de **Shopizer** : une API REST complète en **Spring Boot** accompagnée d'une **Console d'Administration** et d'une **Boutique Client** connectées en temps réel.

---

## Structure du projet

```text
shopizer-admin-project/
├── backend/       # API REST Spring Boot 4 (Java 21, Spring Data JPA, H2 / MySQL)
├── frontend/      # Interface Admin Console + Boutique Client (React 19, Vite, Meta Astryx)
├── postman/       # Collection Postman v2.1 (tests normaux & cas d'erreur 400/404/409)
└── docs/          # Script SQL MySQL & Compte Rendu (FR)
```

---

## Prérequis

- **Java 21** (JDK 21+)
- **Node.js 20+** et **npm** (pour l'interface front-end)
- **Postman** (pour importer et tester la collection)
- *(Optionnel)* **MySQL 8+** si vous souhaitez utiliser le profil `mysql` à la place de H2

---

## 1. Lancer le Backend (Spring Boot)

Le projet inclut le Maven Wrapper (`mvnw.cmd` / `./mvnw`), aucune installation globale de Maven n'est nécessaire.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

- **API REST :** `http://localhost:8088/api/v1`
- **Console H2 :** `http://localhost:8088/h2-console`
  - JDBC URL : `jdbc:h2:mem:shopizerdb`
  - User : `sa` | Password : *(vide)*
- Au démarrage, `DataSeeder` initialise automatiquement **3 boutiques**, **8 catégories**, **47 produits**, **7 clients** et **8 commandes**.

### Lancer les tests automatisés

```powershell
cd backend
.\mvnw.cmd test
```

### Utiliser MySQL (Optionnel)

1. Exécuter `docs/shopizer_mysql.sql` sur votre serveur MySQL.
2. Lancer le backend avec le profil `mysql` :
   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```

---

## 2. Lancer le Frontend (Admin Console & Boutique)

```powershell
cd frontend
npm install
npm run dev
```

*(Sous Windows sans Node.js global, vous pouvez aussi exécuter `.\start-frontend.cmd` si le dossier `.tools` est présent.)*

- Ouvrir **`http://localhost:5173/`** dans votre navigateur.
- Utilisez le bouton **View Boutique** dans la barre supérieure pour basculer vers la boutique client, et **Admin Console** pour revenir à l'administration.

---

## 3. Tester l'API avec Postman

1. Ouvrir **Postman**.
2. Cliquer sur **Import** et sélectionner `postman/Shopizer_Admin_API.postman_collection.json`.
3. Chaque entité (`MerchantStores`, `Categories`, `Products`, `Customers`, `CustomerOrders`, `OrderItems`, `Dashboard`) possède son propre dossier avec les cas normaux (`200`, `201`, `204`) et les cas d'erreur (`400`, `404`, `409`).
