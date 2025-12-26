#  README - Mini-Projet Gestion Académique

##  Informations du Projet
ARCHITECTURE

### Structure du Projet
```
org.example.gestionacademiqueavance.examen/
│
├── Controller/                    # Contrôleurs JavaFX
│   ├── LoginController.java      
│   ├── DashboardController.java  
│   ├── FiliereController.java    
│   ├── EtudiantController.java   
│   ├── CourController.java       
│   └── DossierController.java    
│
├── Dao/                          # Accès aux données
│   ├── CRUD.java (interface)
│   ├── UserDAO.java
│   ├── FiliereDAO.java
│   ├── EleveDAO.java
│   ├── CourDAO.java
│   ├── DossierAdministratifDAO.java
│   └── Filiere_coursDAO.java
│
├── model/                        # Modèles de données
│   ├── User.java
│   ├── Filiere.java
│   ├── Eleve.java
│   ├── Cour.java
│   ├── DossierAdministratif.java
│   ├── Eleve_cours.java
│   └── Filiere_cours.java
│
├── util/                         # Classes utilitaires
│      ├── DataBaseConnection.fxml
       ├── Session
│
├── MinApp.java /  
└── resources/view/               # Fichiers FXML
    ├── login.fxml
    ├── dashboard.fxml
    ├── filiere.fxml
    ├── etudiant.fxml
    ├── cours.fxml
    └── dossier.fxml
## Pattern MVC Appliqué

Le projet suit l'architecture **Model-View-Controller** :

- **Model** : Classes du package `model/` représentant les entités de la base de données
- **View** : Fichiers FXML dans `resources/view/` définissant les interfaces graphiques
- **Controller** : Classes du package `Controller/` gérant la logique et les événements

### Modèle Relationnel

**Tables principales** :
- `Utilisateur` : Authentification
- `Filiere` : Filières académiques
- `Eleve` : Étudiants
- `Cours` : Cours
- `DossierAdministratif` : Dossiers (relation 1-1 avec Eleve)

**Tables d'association (N-N)** :
- `Eleve_cours` : Inscriptions étudiants-cours
- `Filiere_cours` : Association filières-cours

**Relations** :
- Filiere → Eleve (1:N)
- Eleve → DossierAdministratif (1:1)
- Filiere ↔ Cours (N:N via Filiere_cours)
- Eleve ↔ Cours (N:N via Eleve_cours)

---

## 🔧 CHOIX TECHNIQUES

### 1. JavaFX avec FXML

**Pourquoi ?**
- Séparation claire entre interface graphique (FXML) et logique métier (Controller)
- Modification de l'interface sans recompilation du code
- Architecture MVC respectée

### 2. PostgreSQL comme SGBD

**Pourquoi PostgreSQL ?**
- Base de données robuste et performante
- Support avancé des contraintes d'intégrité
- Meilleure gestion des transactions
- Open source et gratuit

**Dépendance Maven** :
```xml

    org.postgresql
    postgresql
    42.6.0
### 3. Pattern DAO (Data Access Object)

**Pourquoi ?**
- Séparation entre logique métier et accès aux données
- Code réutilisable et maintenable
- Interface CRUD générique pour tous les DAO
```java
package org.example.gestionacademiqueavance.examen.Dao;

import java.sql.SQLException;
import java.util.List;

public interface CRUD<T,PK>{
    void Create(T obj) throws SQLException;
    void update(T obj)throws SQLException;
    void delete(PK id)throws SQLException;
    T findById(PK id)throws SQLException;
    List<T> getAll()throws SQLException;
}
### 4. PreparedStatement pour Sécurité

**Pourquoi ?**
- Protection contre les injections SQL
- Performances optimisées
- Code plus lisible
```java
String sql = "INSERT INTO Filiere (code, nom) VALUES (?, ?)";
PreparedStatement stmt = connection.prepareStatement(sql);
stmt.setString(1, filiere.getCode());
stmt.setString(2, filiere.getNom());
stmt.executeUpdate();

### 5. Transactions JDBC

**Pourquoi ?**
- Garantir la cohérence des données
- Rollback automatique en cas d'erreur
- Opérations multiples atomiques
```java
Connection conn = DatabaseConnection.getConnection();
conn.setAutoCommit(false);
try {
    // Opérations multiples
    conn.commit();
} catch (SQLException e) {
    conn.rollback();
}
### 6. ObservableList pour TableView

**Pourquoi ?**
- Mise à jour automatique de l'interface
- Liaison bidirectionnelle entre données et vue
```java

## 🐛 DIFFICULTÉS RENCONTRÉES

### Développement des interfaces FXML et liaison avec la logique métier

La principale difficulté rencontrée durant ce projet concernait le **développement des interfaces graphiques en FXML et leur liaison avec la logique métier dans les Controllers**.

**Problèmes spécifiques** :

1. **Liaison entre composants FXML et variables Java**
   - Comprendre le mécanisme des annotations `@FXML`
   - Assurer la correspondance exacte entre `fx:id` dans FXML et les noms de variables dans le Controller
   - Gérer les `NullPointerException` causées par une mauvaise initialisation

2. **Configuration des TableView**
   - Utilisation correcte de `PropertyValueFactory` pour lier les colonnes aux attributs des objets
   - Gestion de l'ObservableList pour la mise à jour automatique
   - Récupération des éléments sélectionnés dans la table

3. **Gestion des événements**
   - Liaison des boutons et actions avec les méthodes du Controller via `onAction`
   - Utilisation de la méthode `initialize()` pour l'initialisation des composants
   - Navigation entre les différentes vues avec FXMLLoader

4. **Intégration avec la couche DAO**
   - Appeler correctement les méthodes DAO depuis les Controllers
   - Rafraîchir l'interface après les opérations CRUD
   - Afficher les messages d'erreur et de succès de manière appropriée

**Solutions apportées** :

- Étude approfondie de la documentation JavaFX sur les annotations et le cycle de vie des Controllers
- Utilisation systématique de la méthode `initialize()` pour configurer les composants après leur chargement
- Création de méthodes utilitaires réutilisables (validation, affichage d'alertes, chargement de données)
- Tests itératifs pour chaque fonctionnalité d'interface avant d'intégrer la logique métier

Cette difficulté m'a permis de mieux comprendre l'architecture JavaFX et l'importance de la séparation entre la présentation (FXML) et la logique (Controller).
Règles Métier Implémentées

### Règles Obligatoires
1. ✅ Matricule élève unique
2. ✅ Code filière/cours unique
3. ✅ Un élève ne peut suivre que des cours de sa filière
4. ✅ Un dossier administratif unique par élève
5. ✅ Suppression interdite d'une filière contenant des étudiants
6. ✅ Inscriptions aux cours transactionnelles

### Règles Bonus
7. ✅ Statut élève : ACTIF / SUSPENDU
8. ✅ Élève suspendu ne peut s'inscrire aux cours
9. ✅ Affichage du nombre d'étudiants par filière

---

## 📸 Captures d'Écran

Les captures d'écran des interfaces sont disponibles dans le dossier `screenshots/` :

1. `login_view.png` - Page de connexion
2. `dashboard_view.png` - Dashboard principal
3. `filiere_view.png` - Gestion des filières
4. `etudiant_view.png` - Gestion des étudiants
5. `cours_view.png` - Gestion des cours
6. `dossier_view.png` - Dossiers administratifs

---

## 📝 Contenu du Livrable

- ✅ Code source complet (`src/`)
- ✅ Script SQL de création de la base de données (`database_schema.sql`)
- ✅ Captures d'écran des interfaces (`screenshots/`)
- ✅ Documentation technique (ce fichier `README.md`)
- ✅ Rapport PDF détaillé (`rapport.pdf`)