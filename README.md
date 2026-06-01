# Platform-Management (GestionPlateforme)

Une application JavaFX de bureau permettant de gérer les utilisateurs, les projets, et les réservations de salles (Meeting, Shooting, Coding, Coworking) avec une persistance des données dans une base de données MySQL.

## ✨ Fonctionnalités Clés

L'application propose une interface de gestion complète et ergonomique structurée autour de plusieurs modules phares :

*   **🔒 Authentification Sécurisée**
    *   Connexion restreinte aux administrateurs via une vérification dynamique en base de données.
*   **📊 Tableau de Bord (Dashboard)**
    *   Statistiques et indicateurs de performance mis à jour en temps réel (nombre total d'utilisateurs inscrits, nombre de projets en cours).
    *   Menu de navigation centralisé pour basculer facilement entre les différents modules.
*   **👥 Gestion des Utilisateurs (CRUD)**
    *   Création, modification, suppression et affichage des utilisateurs sous forme de tableau interactif (`TableView`).
    *   Formulaires intelligents avec validation stricte des données (format du téléphone, unicité du CIN et contrôle de l'âge requis).
*   **💼 Suivi des Projets**
    *   Suivi des informations de projet : intitulés, porteurs de projets, montants engagés et nature des contrats.
    *   Sécurisation complète des opérations via des requêtes préparées (`PreparedStatement`) et contrôle de saisie des montants.
*   **📅 Planification & Réservations de Salles**
    *   Réservation de salles thématiques : *Meeting*, *Shooting*, *Coding*, et *Coworking*.
    *   Planification par créneaux horaires avec **système anti-chevauchement** (vérification automatique de disponibilité en temps réel).
    *   Modification directe interactive : double-cliquez sur une cellule du tableau pour modifier une réservation (salle, date, créneau, ou CIN) à la volée.


## Technologies Utilisées
- **Langage** : Java 22
- **Framework Graphique** : JavaFX 17
- **Base de données** : MySQL 8.0.30
- **Gestionnaire de dépendances & build** : Maven

## Structure du Projet
- `src/main/java` : Contient le code source de l'application (Controllers, Modèles, Services).
- `src/main/resources` : Contient les fichiers de configuration de l'interface graphique (fichiers FXML).
- `schema.sql` : Script de création et d'initialisation de la base de données MySQL.

## Configuration requise
1. **Java Development Kit (JDK)** version 22 installé.
2. **MySQL Server** installé et en cours d'exécution localement.
3. **Maven** installé (ou utilisation du wrapper `mvnw` inclus).

## Installation et Démarrage

### 1. Configuration de la base de données
1. Ouvrez votre client MySQL (ou terminal MySQL).
2. Exécutez le script `schema.sql` pour créer la base de données et les tables nécessaires :
   ```sql
   SOURCE schema.sql;
   ```
3. Par défaut, la configuration de connexion JDBC est définie dans `DatabaseCnx.java` :
   - **URL** : `jdbc:mysql://localhost:3306/GestionPlateforme`
   - **Utilisateur** : `root`
   - **Mot de passe** : `root`
   *(Si vos identifiants MySQL locaux sont différents, ajustez les variables `USER` et `PASSWORD` dans `DatabaseCnx.java`).*

### 2. Lancer l'application
Pour compiler et démarrer l'application JavaFX via Maven, utilisez la commande suivante à la racine du projet :

```bash
mvn clean javafx:run
```

Ou si vous utilisez le Maven Wrapper (recommandé sur Windows) :
```cmd
mvnw clean javafx:run
```

### 3. Connexion (Login)
Un compte administrateur de test est automatiquement créé par le script SQL :
- **CIN / Identifiant** : `admin`
- **Mot de passe** : `admin`
