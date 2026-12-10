# Kestrel Commerce — API REST Spring Boot & Boutique Admin

Projet universitaire (**ESCT / ISAMM — 2026-2027**) inspiré de **Shopizer** : une API REST complète en **Spring Boot** accompagnée d'une **Console d'Administration** et d'une **Boutique Client** connectées en temps réel.

---

## Structure du projet

```text
FrameWork-Project/
├── backend/       # API REST Spring Boot 4 (Java 21, Spring Data JPA, H2 / MySQL)
└── frontend/      # Interface Admin Console + Boutique Client (React 19, Vite)
```

---

## Prérequis

- **Java 21** (JDK 21+)
- **Node.js 20+** et **npm** (pour l'interface front-end)
- *(Optionnel)* **MySQL 8+** si vous souhaitez utiliser le profil `mysql` à la place de H2

---

## 1. Lancer le Backend (Spring Boot)

Le projet inclut le Maven Wrapper (`mvnw.cmd` / `./mvnw`), aucune installation globale de Maven n'est nécessaire.

```bash
cd backend
./mvnw spring-boot:run
```

*(Sous Windows PowerShell : `.\mvnw.cmd spring-boot:run`)*

- **API REST :** `http://localhost:8088/api/v1`
- **Console H2 :** `http://localhost:8088/h2-console`
  - JDBC URL : `jdbc:h2:mem:shopizerdb`
  - User : `sa` | Password : *(vide)*
- Au démarrage, `DataSeeder` initialise automatiquement **3 boutiques**, **8 catégories**, **47 produits**, **7 clients** et **8 commandes**.

### Utiliser MySQL (Optionnel)

Lancer le backend avec le profil `mysql` :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

---

## 2. Lancer le Frontend (Admin Console & Boutique)

```bash
cd frontend
npm install
npm run dev
```

- Ouvrir **`http://localhost:5173/`** dans votre navigateur.
- Utilisez le bouton **View Boutique** dans la barre supérieure pour basculer vers la boutique client, et **Admin Console** pour revenir à l'administration.
