package org.example.gestionacademiqueavance.examen.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.HBox;
import javafx.scene.chart.PieChart;
import javafx.stage.Stage;
import org.example.gestionacademiqueavance.examen.Dao.CourDAO;
import org.example.gestionacademiqueavance.examen.Dao.EleveDAO;
import org.example.gestionacademiqueavance.examen.Dao.FiliereDAO;
import org.example.gestionacademiqueavance.examen.model.Filiere;
import javafx.application.Platform;
import javafx.scene.Node;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardController {

    @FXML private BorderPane root;
    @FXML private VBox sidebar;
    @FXML private GridPane cardsGrid;
    @FXML private javafx.scene.chart.PieChart pieChart;
    @FXML private TableView<?> dataTable;
    @FXML private Button logoutButton;
    @FXML private Button btnEtudiants;
    @FXML private Button btnFilieres;
    @FXML private Button btnCours;
    @FXML private Button btnDossiers;
    @FXML private Button btnDashboard;
    @FXML private Label pageTitle;

    // DAOs
    private EleveDAO eleveDAO;
    private FiliereDAO filiereDAO;
    private CourDAO courDAO;

    private javafx.scene.Node initialCenter;

    @FXML
    public void initialize() {
        // Initialiser les DAOs
        eleveDAO = new EleveDAO();
        filiereDAO = new FiliereDAO();
        courDAO = new CourDAO();

        // Capturer le centre initial pour pouvoir le restaurer plus tard
        initialCenter = root.getCenter();

        // Charger et afficher les données
        reloadDashboardContent();

        // Lier la navigation du sidebar
        if (btnDashboard != null) btnDashboard.setOnAction(e -> {
            // restaurer le contenu initial du dashboard
            if (initialCenter != null) {
                root.setCenter(initialCenter);
                // recharger les données
                reloadDashboardContent();
            }
        });

        if (btnEtudiants != null) btnEtudiants.setOnAction(e -> openView("/org/example/gestionacademiqueavance/view/Etudiant-view.fxml"));
        if (btnFilieres != null) btnFilieres.setOnAction(e -> openView("/org/example/gestionacademiqueavance/view/filiere-view.fxml"));
        if (btnCours != null) btnCours.setOnAction(e -> openView("/org/example/gestionacademiqueavance/view/Cour-view.fxml"));
        if (btnDossiers != null) btnDossiers.setOnAction(e -> openView("/org/example/gestionacademiqueavance/view/dossierAca-view.fxml"));

        if (logoutButton != null) logoutButton.setOnAction(e -> handleLogout());
    }

    public void reloadDashboardContent() {
        try {
            List<?> eleves = eleveDAO.getAll();
            List<Filiere> filieres = filiereDAO.getAll();
            List<?> cours = courDAO.getAll();

            Pane card1 = createCard("Étudiants", String.valueOf(eleves.size()));
            Pane card2 = createCard("Filières", String.valueOf(filieres.size()));
            Pane card3 = createCard("Cours", String.valueOf(cours.size()));

            cardsGrid.getChildren().clear();
            cardsGrid.add(card1, 0, 0);
            cardsGrid.add(card2, 1, 0);
            cardsGrid.add(card3, 0, 1);

            Map<Integer, Integer> counts = eleveDAO.countByFiliere();
            ObservableList<javafx.scene.chart.PieChart.Data> pieData = FXCollections.observableArrayList();
            for (Filiere f : filieres) {
                int cnt = counts.getOrDefault(f.getId(), 0);
                pieData.add(new javafx.scene.chart.PieChart.Data(f.getNom(), cnt));
            }
            pieChart.setData(pieData);

            // colors
            String[] palette = new String[]{"#FF6B6B", "#FFD93D", "#6BCB77", "#4D96FF", "#9B5DE5", "#FFA8DF", "#00C2CB"};
            Platform.runLater(() -> {
                for (int i = 0; i < pieChart.getData().size(); i++) {
                    javafx.scene.chart.PieChart.Data d = pieChart.getData().get(i);
                    String color = palette[i % palette.length];
                    Node node = d.getNode();
                    if (node != null) {
                        node.setStyle("-fx-pie-color: " + color + ";");
                    }
                }
            });

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger les données : " + e.getMessage());
        }
    }

    private void openView(String resourcePath) {
        try {
            // Charger la vue demandée et la placer dans la zone centrale du BorderPane `root`
            FXMLLoader loader = new FXMLLoader(getClass().getResource(resourcePath));
            Parent view = loader.load();

            // Remplacer le contenu central du dashboard sans toucher à la sidebar/topbar
            if (root != null) {
                root.setCenter(view);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir la vue : " + resourcePath);
        }
    }

    private Pane createCard(String title, String value) {
        VBox box = new VBox(6);
        box.getStyleClass().add("card");
        Label t = new Label(title);
        t.getStyleClass().add("card-title");
        Label v = new Label(value);
        v.getStyleClass().add("card-value");
        box.getChildren().addAll(t, v);
        box.setMinSize(220, 100);
        box.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return box;
    }

    private void handleLogout() {
        // Retour vers la vue de login
        try {
            Parent login = FXMLLoader.load(getClass().getResource("/org/example/gestionacademiqueavance/view/Login-view.fxml"));
            Stage stage = (Stage) root.getScene().getWindow();
            stage.getScene().setRoot(login);
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible de revenir au login : " + ex.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
