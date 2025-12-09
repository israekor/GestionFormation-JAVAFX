module ma.gestionformation.gestionformation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens ma.gestionformation.gestionformation.ui to javafx.graphics, javafx.fxml;
    opens ma.gestionformation.gestionformation.modele to javafx.base;
    exports ma.gestionformation.gestionformation;
}