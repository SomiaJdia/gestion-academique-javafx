package org.example.gestionacademiqueavance.examen.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.example.gestionacademiqueavance.examen.Dao.CourDAO;
import org.example.gestionacademiqueavance.examen.Dao.FiliereDAO;
import org.example.gestionacademiqueavance.examen.Dao.Filiere_coursDAO;
import org.example.gestionacademiqueavance.examen.model.Cour;
import org.example.gestionacademiqueavance.examen.model.Filiere;
import org.example.gestionacademiqueavance.examen.model.Filiere_cours;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.geometry.Pos;

public class FiliereController implements Initializable {
      private FiliereDAO filiereDAO;
      private CourDAO courDAO;
      private Filiere_coursDAO filiereCoursDAO;
    @FXML
    private Button btnAddCours;

    @FXML
    private Button btnClear;

    @FXML
    private Button btnSave;

    @FXML
    private ComboBox<Cour> cmbCours;

    @FXML
    private TableColumn<Filiere, String> colActions;

    @FXML
    private TableColumn<Filiere, String> colCode;

    @FXML
    private TableColumn<Filiere, String>colDescription;

    @FXML
    private TableColumn<Filiere, String> colNbEtudiants;

    @FXML
    private TableColumn<Filiere, String> colNom;

    @FXML
    private Label lblTotalFilieres;

    @FXML
    private ListView<Cour> listCoursAssocies;

    @FXML
    private TableView<Filiere> tableFiliere;

    @FXML
    private TextField txtCode;

    @FXML
    private TextArea txtDescription;

    @FXML
    private TextField txtNom;

    @FXML
    private TextField txtSearch;

    // champ pour l'édition
    private Filiere editingFiliere = null;

public FiliereController()throws SQLException, ClassNotFoundException {
    this.filiereDAO = new FiliereDAO();
    this.courDAO=new CourDAO();
    this.filiereCoursDAO=new Filiere_coursDAO();

}



    @FXML
    void handleAddCours(ActionEvent event)throws SQLException {

        Cour courSelectionne=cmbCours.getValue();
    //on ajoute le cour selectione a la list des cour
        //on verfier que le cour n'est pas existe dans list de cour
        if(courSelectionne !=null && !listCoursAssocies.getItems().contains(courSelectionne)){
            listCoursAssocies.getItems().add(courSelectionne);
        }
        int idFiliere = filiereDAO.findByCode(txtCode.getText().trim());

        for(Cour c:listCoursAssocies.getItems()) {
            filiereCoursDAO.AddCourToFiliere(c.getId(),idFiliere);
        }
        System.out.println("Cour added to this filiere with success");

    }




    @FXML
    void handleClear(ActionEvent event) {
        clearForm();
    }

    private void clearForm(){
        txtCode.clear();
        txtDescription.clear();
        txtNom.clear();
        cmbCours.getSelectionModel().clearSelection();
        listCoursAssocies.getItems().clear();
        editingFiliere = null;
        btnSave.setText("ENREGISTRER");
    }

    @FXML
    void handleRetour(ActionEvent event) {


    }

    @FXML
    void handleSave(ActionEvent event) throws SQLException {

     if(txtCode.getText().trim().isEmpty() || txtDescription.getText().trim().isEmpty() || txtNom.getText().trim().isEmpty() ){
         Alert alert=new Alert(Alert.AlertType.ERROR);
         alert.setTitle("Erreur");
         alert.setHeaderText("Formuliare incomplet");
         alert.setContentText("Veuillez remplir tous les champs.");
         alert.showAndWait();
         return;
     }
     String code=txtCode.getText().trim();
     String description=txtDescription.getText().trim();
     String nom=txtNom.getText().trim();

     if (editingFiliere != null) {
         // update
         editingFiliere.setCode(code);
         editingFiliere.setNom(nom);
         editingFiliere.setDescription(description);
         filiereDAO.update(editingFiliere);
         Alert a = new Alert(Alert.AlertType.INFORMATION);
         a.setTitle("Succès");
         a.setHeaderText(null);
         a.setContentText("La filière a été mise à jour avec succès !");
         a.showAndWait();
     } else {
         filiereDAO.Create(new Filiere(code,nom,description));
         Alert a = new Alert(Alert.AlertType.INFORMATION);








         a.setTitle("Succès");
         a.setHeaderText(null);
         a.setContentText("La Filiere a été ajouté avec succès!");
         a.showAndWait();
     }

        refreshTable();
        clearForm();

    }
    private void chargerCour()throws SQLException {
        List<Cour> cours=new ArrayList<Cour>();
        cours= courDAO.getAll();
        cmbCours.setItems(FXCollections.observableArrayList(cours));
    }


    private void afficherCoursDeFiliere(Filiere filiere) {
        try {
            List<Cour> coursAssocies = filiereCoursDAO.getCoursByFiliere(filiere.getId());
            listCoursAssocies.setItems(FXCollections.observableArrayList(coursAssocies));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void configurerColonnes() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Forcer la couleur du texte en noir pour toutes les colonnes de données
        configurerStyleCellules(colCode, "CENTER");
        configurerStyleCellules(colNom, "CENTER");
        configurerStyleCellules(colDescription, "CENTER-LEFT");

        // actions column
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("Éditer");
            private final Button btnDelete = new Button("Supprimer");
            private final HBox container = new HBox(6, btnEdit, btnDelete);

            {
                // aligner comme dans EtudiantController
                container.setAlignment(Pos.CENTER);

                // mêmes styles que pour les boutons étudiants
                btnEdit.setStyle(
                        "-fx-background-color: #2e7d93; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 10px; " +
                                "-fx-cursor: hand; " +
                                "-fx-background-radius: 5; " +
                                "-fx-padding: 5 10;"
                );

                btnDelete.setStyle(
                        "-fx-background-color: #c94444; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-size: 10px; " +
                                "-fx-cursor: hand; " +
                                "-fx-background-radius: 5; " +
                                "-fx-padding: 5 10;"
                );

                btnEdit.setOnAction(e -> {
                    Filiere f = getTableView().getItems().get(getIndex());
                    if (f != null) {
                        // remplir le formulaire pour édition
                        editingFiliere = f;
                        txtCode.setText(f.getCode());
                        txtNom.setText(f.getNom());
                        txtDescription.setText(f.getDescription());
                        btnSave.setText("Mettre à jour");
                    }
                });
                btnDelete.setOnAction(e -> {
                    Filiere f = getTableView().getItems().get(getIndex());
                    if (f != null) {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la filière '" + f.getNom() + "' ?", ButtonType.YES, ButtonType.NO);
                        confirm.showAndWait().ifPresent(bt -> {
                            if (bt == ButtonType.YES) {
                                try {
                                    filiereDAO.delete(f.getId());
                                    refreshTable();
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(container);
                }
            }
        });
    }

    private void configurerStyleCellules(TableColumn<Filiere, String> colonne, String alignment) {
        colonne.setCellFactory(column -> new TableCell<Filiere, String>() {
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
                    // Forcer le fond blanc et le texte noir pour garantir la visibilité
                    setStyle("-fx-text-fill: #000000; " +
                            "-fx-background-color: #FFFFFF; " +
                            "-fx-background-insets: 0; " +
                            "-fx-opacity: 1.0; " +
                            "-fx-alignment: " + alignment + "; " +
                            "-fx-padding: 5px; " +
                            "-fx-font-size: 12px; " +
                            "-fx-font-weight: normal;");
                }
            }
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        try {
            // Récupérer la liste et l'afficher pour debug
            List<Filiere> filieres = filiereDAO.getAll();
            tableFiliere.setPlaceholder(new Label("Aucune filière"));
            tableFiliere.setItems(FXCollections.observableArrayList(filieres));
            tableFiliere.refresh();

            List<Cour> cours = courDAO.getAll();
            System.out.println("[DEBUG] filieres.size=" + (filieres==null?0:filieres.size()) + ", cours.size=" + (cours==null?0:cours.size()));

            chargerCour();
            // Listener sur la selection d'une filiere
            //obs ui change (ici, la sélection dans la TableView)
            tableFiliere.getSelectionModel().selectedItemProperty().addListener((obs, oldFiliere, newFiliere) -> {
                if (newFiliere != null) {
                    afficherCoursDeFiliere(newFiliere);
                }
            });

            txtSearch.textProperty().addListener((obs, oldValue, newValue) -> {
                try {
                    if (newValue.isEmpty()) {
                        // Recharge toutes les filières
                        listCoursAssocies.getItems().clear();
                        // Réafficher toutes les filières
                        List<Filiere> all = filiereDAO.getAll();
                        tableFiliere.setItems(FXCollections.observableArrayList(all));
                        tableFiliere.refresh();
                    } else {
                        List<Filiere> filieres2 = filiereDAO.findByKeyword(newValue);
                        tableFiliere.setItems(FXCollections.observableArrayList(filieres2));
                        tableFiliere.refresh();

                        if (!filieres2.isEmpty()) {
                            tableFiliere.getSelectionModel().select(0);
                            afficherCoursDeFiliere(filieres2.get(0));
                        } else {
                            listCoursAssocies.getItems().clear();
                        }


                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            });




        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private void refreshTable(){
        try{
            tableFiliere.setItems(FXCollections.observableArrayList(filiereDAO.getAll()));
            tableFiliere.refresh();
        } catch (SQLException ex){
            ex.printStackTrace();
        }
    }

}
