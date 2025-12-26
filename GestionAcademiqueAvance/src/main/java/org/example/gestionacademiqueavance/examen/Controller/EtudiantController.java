package org.example.gestionacademiqueavance.examen.Controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import javafx.scene.layout.HBox;
import org.example.gestionacademiqueavance.examen.Dao.EleveDAO;
import org.example.gestionacademiqueavance.examen.Dao.FiliereDAO;
import org.example.gestionacademiqueavance.examen.model.Eleve;
import org.example.gestionacademiqueavance.examen.model.Filiere;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EtudiantController {

    @FXML private TextField matriculeField;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> filiereComboBox;
    @FXML private Button enregistrerBtn;
    @FXML private Button annulerBtn;

    @FXML private TextField rechercheField;
    @FXML private TableView<EtudiantDisplay> etudiantsTable;
    @FXML private TableColumn<EtudiantDisplay, Integer> idCol;
    @FXML private TableColumn<EtudiantDisplay, String> matriculeCol;
    @FXML private TableColumn<EtudiantDisplay, String> nomCol;
    @FXML private TableColumn<EtudiantDisplay, String> prenomCol;
    @FXML private TableColumn<EtudiantDisplay, String> emailCol;
    @FXML private TableColumn<EtudiantDisplay, String> filiereCol;
    @FXML private TableColumn<EtudiantDisplay, Void> actionsCol;
    @FXML private Label totalLabel;

    private ObservableList<EtudiantDisplay> etudiantsList = FXCollections.observableArrayList();
    private FilteredList<EtudiantDisplay> filteredData;
    private EtudiantDisplay etudiantEnCoursModification = null;

    // DAOs
    private EleveDAO eleveDAO;
    private FiliereDAO filiereDAO;

    // Map pour stocker les filières (nom -> id)
    private Map<String, Integer> filiereMap = new HashMap<>();

    @FXML
    public void initialize() {
        // Initialiser les DAOs
        eleveDAO = new EleveDAO();
        filiereDAO = new FiliereDAO();

        // Charger les filières depuis la base de données
        chargerFilieres();

        // Configurer les colonnes du tableau avec des Callback personnalisés pour éviter les problèmes de réflexion
        if (idCol != null) {
            idCol.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        }
        matriculeCol.setCellValueFactory(cellData -> cellData.getValue().matriculeProperty());
        nomCol.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        prenomCol.setCellValueFactory(cellData -> cellData.getValue().prenomProperty());
        emailCol.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        filiereCol.setCellValueFactory(cellData -> cellData.getValue().filiereNomProperty());

        // Forcer la couleur du texte en noir pour toutes les colonnes de données
        configurerStyleCellules(matriculeCol);
        configurerStyleCellules(nomCol);
        configurerStyleCellules(prenomCol);
        configurerStyleCellules(emailCol);
        configurerStyleCellules(filiereCol);

        // Colonne Actions avec boutons Modifier et Supprimer
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button modifierBtn = new Button("Modifier");
            private final Button supprimerBtn = new Button("Supprimer");
            private final HBox actionBox = new HBox(8, modifierBtn, supprimerBtn);

            {
                actionBox.setAlignment(Pos.CENTER);

                modifierBtn.setStyle(
                        "-fx-background-color: #2e7d93; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 10px; " +
                                "-fx-cursor: hand; " +
                                "-fx-background-radius: 5; " +
                                "-fx-padding: 5 10;"
                );

                supprimerBtn.setStyle(
                        "-fx-background-color: #c94444; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 10px; " +
                                "-fx-cursor: hand; " +
                                "-fx-background-radius: 5; " +
                                "-fx-padding: 5 10;"
                );

                // Empêcher les boutons de consommer les événements de clic sur la cellule
                modifierBtn.setOnMouseClicked(e -> {
                    e.consume(); // Empêcher la propagation
                    EtudiantDisplay etudiant = getTableView().getItems().get(getIndex());
                    if (etudiant != null) {
                        chargerEtudiantPourModification(etudiant);
                    }
                });

                supprimerBtn.setOnMouseClicked(e -> {
                    e.consume(); // Empêcher la propagation
                    EtudiantDisplay etudiant = getTableView().getItems().get(getIndex());
                    if (etudiant != null) {
                        supprimerEtudiant(etudiant);
                    }
                });

                modifierBtn.setOnAction(e -> {
                    e.consume();
                    EtudiantDisplay etudiant = getTableView().getItems().get(getIndex());
                    if (etudiant != null) {
                        chargerEtudiantPourModification(etudiant);
                    }
                });

                supprimerBtn.setOnAction(e -> {
                    e.consume();
                    EtudiantDisplay etudiant = getTableView().getItems().get(getIndex());
                    if (etudiant != null) {
                        supprimerEtudiant(etudiant);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(actionBox);
                }
            }
        });

        // Configuration de la sélection de ligne (sélectionner toute la ligne, pas seulement une cellule)
        etudiantsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        etudiantsTable.getSelectionModel().setCellSelectionEnabled(false);

        // Ajouter une rowFactory pour appliquer le style de sélection à toute la ligne
        etudiantsTable.setRowFactory(tv -> {
            TableRow<EtudiantDisplay> row = new TableRow<>();
            row.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                if (isNowSelected) {
                    // Utiliser les couleurs de sélection du thème (variables CSS)
                    row.setStyle("-fx-background-color: -fx-selection-bar; -fx-text-fill: -fx-selection-bar-text;");
                } else {
                    row.setStyle("");
                }
            });
            return row;
        });

        // Configuration de la recherche
        filteredData = new FilteredList<>(etudiantsList, p -> true);
        etudiantsTable.setItems(filteredData);

        rechercheField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(etudiant -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();
                return etudiant.getMatricule().toLowerCase().contains(lowerCaseFilter)
                        || etudiant.getNom().toLowerCase().contains(lowerCaseFilter)
                        || etudiant.getPrenom().toLowerCase().contains(lowerCaseFilter)
                        || etudiant.getEmail().toLowerCase().contains(lowerCaseFilter)
                        || etudiant.getFiliereNom().toLowerCase().contains(lowerCaseFilter);
            });
            updateTotal();
        });

        // Effets hover sur les boutons
        configurerEffetsHover();

        // Charger les étudiants depuis la base de données
        chargerEtudiants();

        updateTotal();
    }

    private void chargerFilieres() {
        try {
            List<Filiere> filieres = filiereDAO.getAll();
            ObservableList<String> filieresNoms = FXCollections.observableArrayList();

            for (Filiere filiere : filieres) {
                filieresNoms.add(filiere.getNom());
                filiereMap.put(filiere.getNom(), filiere.getId());
            }

            filiereComboBox.setItems(filieresNoms);
        } catch (SQLException e) {
            afficherAlerte("Erreur de chargement", "Impossible de charger les filières: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void chargerEtudiants() {
        try {
            List<Eleve> eleves = eleveDAO.getAll();
            etudiantsList.clear();

            for (Eleve eleve : eleves) {
                // Récupérer le nom de la filière
                String filiereNom = getNomFiliere(eleve.getFiliereId());

                EtudiantDisplay etudiantDisplay = new EtudiantDisplay(
                        eleve.getId(),
                        eleve.getMatricule(),
                        eleve.getNom(),
                        eleve.getPrenom(),
                        eleve.getEmail(),
                        eleve.getFiliereId(),
                        filiereNom
                );
                etudiantsList.add(etudiantDisplay);
            }

            updateTotal();
        } catch (SQLException e) {
            afficherAlerte("Erreur de chargement", "Impossible de charger les étudiants: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getNomFiliere(int filiereId) {
        try {
            Filiere filiere = filiereDAO.findById(filiereId);
            return filiere != null ? filiere.getNom() : "Inconnue";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Inconnue";
        }
    }

    private void configurerStyleCellules(TableColumn<EtudiantDisplay, String> colonne) {
        colonne.setCellFactory(column -> new TableCell<EtudiantDisplay, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(item);
                    setGraphic(null);
                    // Ne pas forcer la couleur de fond : laisser la TableView gérer la sélection.
                    // On applique uniquement un style léger (padding/typographie) pour la lisibilité.
                    setStyle("-fx-padding: 5px; -fx-font-size: 12px; -fx-font-weight: normal;");
                }
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                // La sélection de ligne est gérée par la rowFactory/TableView
            }
        });
    }

    private void configurerEffetsHover() {
        enregistrerBtn.setOnMouseEntered(e ->
                enregistrerBtn.setStyle(
                        "-fx-background-color: rgba(46, 125, 147, 1); " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 13px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 20; " +
                                "-fx-cursor: hand; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);"
                )
        );

        enregistrerBtn.setOnMouseExited(e ->
                enregistrerBtn.setStyle(
                        "-fx-background-color: rgba(46, 125, 147, 0.8); " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 13px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 20; " +
                                "-fx-cursor: hand; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
                )
        );
    }

    @FXML
    private void handleEnregistrer() {


        try {
            String matricule = matriculeField.getText().trim();
            String nom = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            String email = emailField.getText().trim();
            String filiereNom = filiereComboBox.getValue();
            Integer filiereId = filiereMap.get(filiereNom);

            if (filiereId == null) {
                afficherAlerte("Erreur", "Filière non trouvée.");
                return;
            }

            if (etudiantEnCoursModification != null) {
                // Modifier l'étudiant existant
                Eleve eleveUpdate = new Eleve(
                        etudiantEnCoursModification.getId(),
                        matricule,
                        prenom,
                        nom,
                        email,
                        filiereId
                );

                eleveDAO.update(eleveUpdate);
                afficherInfo("Succès", "Étudiant modifié avec succès!");

            } else {
                // Ajouter un nouvel étudiant
                Eleve nouvelEleve = new Eleve(
                        matricule,
                        nom,
                        prenom,
                        email,
                        filiereId
                );

                eleveDAO.Create(nouvelEleve);
                afficherInfo("Succès", "Étudiant ajouté avec succès!");
            }

            // Recharger la liste
            chargerEtudiants();
            reinitialiserFormulaire();
            etudiantEnCoursModification = null;

        } catch (SQLException e) {
            afficherAlerte("Erreur de base de données", "Erreur lors de l'enregistrement: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAnnuler() {
        reinitialiserFormulaire();
        etudiantEnCoursModification = null;
    }

    @FXML
    private void handleRetourMenu() {
        // Logique pour retourner au menu principal
        System.out.println("Retour au menu");
        // Vous pouvez ajouter ici la navigation vers votre menu principal
    }

    private void chargerEtudiantPourModification(EtudiantDisplay etudiant) {
        etudiantEnCoursModification = etudiant;
        matriculeField.setText(etudiant.getMatricule());
        nomField.setText(etudiant.getNom());
        prenomField.setText(etudiant.getPrenom());
        emailField.setText(etudiant.getEmail());
        filiereComboBox.setValue(etudiant.getFiliereNom());
    }

    private void supprimerEtudiant(EtudiantDisplay etudiant) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer l'étudiant");
        confirmation.setContentText("Voulez-vous vraiment supprimer " + etudiant.getPrenom() + " " + etudiant.getNom() + " ?");

        if (confirmation.showAndWait().get() == ButtonType.OK) {
            try {
                eleveDAO.delete(etudiant.getId());
                afficherInfo("Succès", "Étudiant supprimé avec succès!");
                chargerEtudiants();
            } catch (SQLException e) {
                afficherAlerte("Erreur de suppression", "Impossible de supprimer l'étudiant: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private boolean validerChamps() {
        return !matriculeField.getText().trim().isEmpty()
                && !nomField.getText().trim().isEmpty()
                && !prenomField.getText().trim().isEmpty()
                && !emailField.getText().trim().isEmpty()
                && filiereComboBox.getValue() != null
                && emailField.getText().contains("@");
    }

    private void reinitialiserFormulaire() {
        matriculeField.clear();
        nomField.clear();
        prenomField.clear();
        emailField.clear();
        filiereComboBox.setValue(null);
    }

    private void updateTotal() {
        totalLabel.setText("Total: " + filteredData.size() + " étudiant(s)");
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void afficherInfo(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Classe interne pour l'affichage dans le TableView
    public static class EtudiantDisplay {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty matricule;
        private final SimpleStringProperty nom;
        private final SimpleStringProperty prenom;
        private final SimpleStringProperty email;
        private final SimpleIntegerProperty filiereId;
        private final SimpleStringProperty filiereNom;

        public EtudiantDisplay(int id, String matricule, String nom, String prenom, String email, int filiereId, String filiereNom) {
            this.id = new SimpleIntegerProperty(id);
            this.matricule = new SimpleStringProperty(matricule);
            this.nom = new SimpleStringProperty(nom);
            this.prenom = new SimpleStringProperty(prenom);
            this.email = new SimpleStringProperty(email);
            this.filiereId = new SimpleIntegerProperty(filiereId);
            this.filiereNom = new SimpleStringProperty(filiereNom);
        }

        public int getId() { return id.get(); }
        public SimpleIntegerProperty idProperty() { return id; }

        public String getMatricule() { return matricule.get(); }
        public void setMatricule(String value) { matricule.set(value); }
        public SimpleStringProperty matriculeProperty() { return matricule; }

        public String getNom() { return nom.get(); }
        public void setNom(String value) { nom.set(value); }
        public SimpleStringProperty nomProperty() { return nom; }

        public String getPrenom() { return prenom.get(); }
        public void setPrenom(String value) { prenom.set(value); }
        public SimpleStringProperty prenomProperty() { return prenom; }

        public String getEmail() { return email.get(); }
        public void setEmail(String value) { email.set(value); }
        public SimpleStringProperty emailProperty() { return email; }

        public int getFiliereId() { return filiereId.get(); }
        public SimpleIntegerProperty filiereIdProperty() { return filiereId; }

        public String getFiliereNom() { return filiereNom.get(); }
        public void setFiliereNom(String value) { filiereNom.set(value); }
        public SimpleStringProperty filiereNomProperty() { return filiereNom; }
    }
}