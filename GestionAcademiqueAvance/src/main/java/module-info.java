module org.example.gestionacademiqueavance {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;

    // Autoriser JavaFX à accéder aux controllers (OBLIGATOIRE)
    opens org.example.gestionacademiqueavance.examen.Controller to javafx.fxml, javafx.base;

    // (optionnel mais conseillé)
    opens org.example.gestionacademiqueavance.view to javafx.fxml;

    exports org.example.gestionacademiqueavance;
    opens org.example.gestionacademiqueavance.examen.Dao to javafx.fxml;
    opens org.example.gestionacademiqueavance.examen to javafx.fxml;
    opens org.example.gestionacademiqueavance.examen.model to javafx.fxml, javafx.base, javafx.controls;
}
