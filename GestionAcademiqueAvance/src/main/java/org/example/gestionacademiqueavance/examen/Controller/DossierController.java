package org.example.gestionacademiqueavance.examen.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.example.gestionacademiqueavance.examen.Dao.DossierAdministratifDAO;
import org.example.gestionacademiqueavance.examen.model.DossierAdministratif;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class DossierController implements Initializable {
   private DossierAdministratifDAO DSAO;
   public DossierController(){
       DSAO = new DossierAdministratifDAO();
   }

    @FXML
    private Button clearButton;

    @FXML
    private DatePicker dateCreationField;

    @FXML
    private TextField matriculeEleveField;

    @FXML
    private Label messageLabel;

    @FXML
    private TextField numeroInscriptionField;

    @FXML
    private Button submitButton;

    @FXML
    void handleClear(ActionEvent event) {
        // Vider tous les champs du formulaire
        numeroInscriptionField.clear();
        matriculeEleveField.clear();
        if (dateCreationField != null) {
            dateCreationField.setValue(null);
        }
        messageLabel.setText("");
    }

    @FXML
    void handleSubmit(ActionEvent event) {
        if(numeroInscriptionField.getText().isEmpty()||matriculeEleveField.getText().isEmpty()||dateCreationField.getValue() == null){
            Alert alert=new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Formulaire incomplet");
            alert.setContentText("Veuillez remplir tous les champs.");
            alert.showAndWait();
            return;
        }

        String num=numeroInscriptionField.getText().trim();
        LocalDate d=dateCreationField.getValue();
        String mat=matriculeEleveField.getText().trim();

        try {
            int id = DSAO.findByMatr(mat);
            if (id <= 0) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText("Élève introuvable");
                alert.setContentText("Aucun élève trouvé avec le matricule fourni : " + mat);
                alert.showAndWait();
                return;
            }

            DossierAdministratif dossier = new DossierAdministratif(num, d, id);
            DSAO.Create(dossier);

            // Réinitialiser le formulaire
            handleClear(null);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("Le dossier a été ajouté avec succès !");
            alert.showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de base de données");
            alert.setHeaderText(null);
            alert.setContentText("Impossible d'enregistrer le dossier : " + e.getMessage());
            alert.showAndWait();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Optionnel : configurer des valeurs par défaut
        if (dateCreationField != null) {
            dateCreationField.setValue(LocalDate.now());
        }
    }
}
