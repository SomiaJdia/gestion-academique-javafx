package org.example.gestionacademiqueavance.examen.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.example.gestionacademiqueavance.examen.Dao.CourDAO;
import org.example.gestionacademiqueavance.examen.model.Cour;
import org.example.gestionacademiqueavance.examen.model.Filiere;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class CourController implements Initializable {
    private CourDAO courDAO ;
    @FXML
    private Button clearButton;

    @FXML
    private TextField codeField;

    @FXML
    private TableColumn<Cour, String> colActions;

    @FXML
    private TableColumn<Cour, String> colCode;

    @FXML
    private TableColumn<Cour, String> colIntitule;

    @FXML
    private TextField intituleField;

    @FXML
    private Label lblTotalCours;

    @FXML
    private Label messageLabel;

    @FXML
    private Button submitButton;

    @FXML
    private TableView<Cour> tableCours;

    @FXML
    private TextField txtSearch;

    // édition
    private Cour editingCour = null;

      public CourController(){
          courDAO = new CourDAO();
      }
    @FXML
    void handleSubmit(ActionEvent event)throws SQLException {
      if(codeField.getText().isEmpty() || intituleField.getText().isEmpty()){
          Alert alert=new Alert(Alert.AlertType.ERROR);
          alert.setTitle("Erreur");
          alert.setHeaderText("Formuliare incomplet");
          alert.setContentText("Veuillez remplir tous les champs.");
          alert.showAndWait();

      }else{
          String code=codeField.getText().trim();
          String intitule=intituleField.getText().trim();

          if (editingCour != null) {
              // update
              editingCour.setCode(code);
              editingCour.setIntitule(intitule);
              courDAO.update(editingCour);
              Alert a = new Alert(Alert.AlertType.INFORMATION);
              a.setTitle("Succès");
              a.setHeaderText(null);
              a.setContentText("Le cours a été mis à jour avec succès!");
              a.showAndWait();
              editingCour = null;
              submitButton.setText("AJOUTER");
          } else {
              courDAO.Create(new Cour(code,intitule));
              Alert alert = new Alert(Alert.AlertType.INFORMATION);
              alert.setTitle("Succès");
              alert.setHeaderText(null);
              alert.setContentText("Le cours a été ajouté avec succès!");
              alert.showAndWait();
          }

          codeField.clear();
          intituleField.clear();
          refreshTable();


      }

    }
    @FXML
    void handleClear(ActionEvent event) {
           codeField.clear();
           intituleField.clear();
           editingCour = null;
           submitButton.setText("AJOUTER");
    }
    private void configurerColonnes() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colIntitule.setCellValueFactory(new PropertyValueFactory<>("intitule"));

        // Forcer la couleur du texte en noir pour toutes les colonnes de données
        configurerStyleCellules(colCode);
        configurerStyleCellules(colIntitule);

        // actions column
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("Éditer");
            private final Button btnDelete = new Button("Supprimer");
            private final HBox container = new HBox(6, btnEdit, btnDelete);

            {
                container.setAlignment(Pos.CENTER);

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
                    Cour c = getTableView().getItems().get(getIndex());
                    if (c != null) {
                        editingCour = c;
                        codeField.setText(c.getCode());
                        intituleField.setText(c.getIntitule());
                        submitButton.setText("Mettre à jour");
                    }
                });
                btnDelete.setOnAction(e -> {
                    Cour c = getTableView().getItems().get(getIndex());
                    if (c != null) {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le cours '" + c.getIntitule() + "' ?", ButtonType.YES, ButtonType.NO);
                        confirm.showAndWait().ifPresent(bt -> {
                            if (bt == ButtonType.YES) {
                                try {
                                    courDAO.delete(c.getId());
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

    private void configurerStyleCellules(TableColumn<Cour, String> colonne) {
        colonne.setCellFactory(column -> new TableCell<Cour, String>() {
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
                            "-fx-alignment: CENTER; " +
                            "-fx-padding: 5px; " +
                            "-fx-font-size: 12px; " +
                            "-fx-font-weight: normal;");
                }
            }
        });
    }
    @FXML

    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        try {
            tableCours.setItems(FXCollections.observableArrayList(courDAO.getAll()));

            // Listener sur la selection d'une filiere
            //obs ui change (ici, la sélection dans la TableView)


            txtSearch.textProperty().addListener((obs, oldValue, newValue) -> {
                try {
                        List<Cour> cours = courDAO.findByKeyword(newValue);
                    tableCours.setItems(FXCollections.observableArrayList(cours));



                    }
                 catch (SQLException e) {
                    e.printStackTrace();
                }
            });




        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private void refreshTable(){
        try{
            tableCours.setItems(FXCollections.observableArrayList(courDAO.getAll()));
            tableCours.refresh();
        } catch (SQLException ex){
            ex.printStackTrace();
        }
    }

}
