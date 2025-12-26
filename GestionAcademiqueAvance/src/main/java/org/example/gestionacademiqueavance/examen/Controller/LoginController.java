package org.example.gestionacademiqueavance.examen.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.gestionacademiqueavance.examen.Dao.UserDAO;
import org.example.gestionacademiqueavance.examen.model.User;
import org.example.gestionacademiqueavance.examen.util.Session;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;

    private UserDAO userDAO;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();
        // s'assurer qu'un compte admin existe
        try {
            ensureAdminExists();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (loginButton != null) {
            loginButton.setOnAction(e -> handleLogin());
        }
    }

    private void ensureAdminExists() throws SQLException {
        // admin par défaut : admin@local / admin123 (changez après)
        String adminEmail = "admin@local";
        User existing = userDAO.findByEmail(adminEmail);
        if (existing == null) {
            User u = new User();
            u.setEmail(adminEmail);
            u.setUsername("admin");
            u.setRole("ADMIN");
            userDAO.create(u, "admin123");
        }
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String pwd = passwordField.getText();

        try {
            User u = userDAO.findByEmail(email);
            System.out.println("[LOGIN DEBUG] email='" + email + "' userFound=" + (u != null));
            if (u == null) {
                showAlert("Erreur d'authentification", "Identifiants invalides");
                return;
            }
            String hash = u.getPasswordHash();
            System.out.println("[LOGIN DEBUG] retrievedHash='" + hash + "' length=" + (hash!=null?hash.length():0));
            boolean check = BCrypt.checkpw(pwd, hash);
            System.out.println("[LOGIN DEBUG] BCrypt.checkpw result=" + check);
            if (check) {
                Session.getInstance().setCurrentUser(u);
                openDashboard();
            } else {
                showAlert("Erreur d'authentification", "Identifiants invalides");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors de l'authentification : " + e.getMessage());
        }
    }

    private void openDashboard() {
        try {
            Parent dashboard = FXMLLoader.load(getClass().getResource("/org/example/gestionacademiqueavance/view/dashboard-view.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.getScene().setRoot(dashboard);
        } catch (IOException ex) {
            ex.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le dashboard");
        }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
