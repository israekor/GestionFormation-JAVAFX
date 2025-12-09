package ma.gestionformation.gestionformation.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ma.gestionformation.gestionformation.dao.FormationImp;
import ma.gestionformation.gestionformation.dao.StudentImp;
import ma.gestionformation.gestionformation.modele.Formation;
import ma.gestionformation.gestionformation.modele.Student;
import ma.gestionformation.gestionformation.modele.ValidationException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainController {
    private BorderPane root;

    private ComboBox<Formation> cbFormations;
    private TableView<Student> table;
    private Label lblFormationAvg;
    private ObservableList<Student> studentsObservable = FXCollections.observableArrayList();

    private FormationImp formationDAO = new FormationImp();
    private StudentImp studentDAO = new StudentImp();

    public MainController() {
        buildUI();
        loadFormations();
    }

    private void buildUI() {
        root = new BorderPane();

        // Top: ComboBox + bouton + moyenne
        HBox top = new HBox(10);
        top.setPadding(new Insets(10));
        cbFormations = new ComboBox<>();
        cbFormations.setPromptText("Sélectionnez une formation");
        cbFormations.setPrefWidth(300);
        cbFormations.setOnAction(e -> onFormationSelected());
        lblFormationAvg = new Label("Moyenne de la formation : -");
        Button btnAdd = new Button("Ajouter étudiant");
        btnAdd.setOnAction(e -> openAddStudentDialog());
        top.getChildren().addAll(new Label("Formation:"), cbFormations, lblFormationAvg, btnAdd);

        // Center: TableView
        table = new TableView<>();
        TableColumn<Student, String> colId = new TableColumn<>("Code");
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getId()));
        TableColumn<Student, String> colName = new TableColumn<>("Nom");
        colName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        TableColumn<Student, String> colMoy = new TableColumn<>("Moyenne");
        colMoy.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.valueOf(c.getValue().getMoyenne())));
        table.getColumns().addAll(colId, colName, colMoy);
        table.setItems(studentsObservable);

        root.setTop(top);
        root.setCenter(table);
    }

    private void loadFormations() {
        try {
            List<Formation> list = new ArrayList<>();
            ResultSet rs = formationDAO.getAll();
            while (rs.next()) {
                list.add(new Formation(rs.getString("id"), rs.getString("name")));
            }
            cbFormations.getItems().setAll(list);
        } catch (SQLException ex) {
            showError("Erreur base de données", "Impossible de charger les formations", ex.getMessage());
        }
    }

    private void onFormationSelected() {
        Formation f = cbFormations.getValue();
        if (f == null) {
            studentsObservable.clear();
            lblFormationAvg.setText("Moyenne de la formation : -");
            return;
        }
        try {
            List<Student> list = new ArrayList<>();
            ResultSet rs = studentDAO.getAll();
            double sum = 0;
            int count = 0;
            while (rs.next()) {
                if (f.getId().equals(rs.getString("formation_id"))) {
                    Student s = new Student(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getFloat("moyenne"),
                            rs.getString("formation_id")
                    );
                    list.add(s);
                    sum += s.getMoyenne();
                    count++;
                }
            }
            studentsObservable.setAll(list);
            lblFormationAvg.setText("Moyenne de la formation : " + (count == 0 ? "-" : String.format("%.2f", sum / count)));
        } catch (SQLException ex) {
            showError("Erreur base de données", "Impossible de charger les étudiants", ex.getMessage());
        }
    }

    private void openAddStudentDialog() {
        Formation current = cbFormations.getValue();
        if (current == null) {
            showAlert(Alert.AlertType.WARNING, "Aucune formation sélectionnée", "Veuillez sélectionner une formation avant d'ajouter un étudiant.");
            return;
        }

        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un étudiant");
        dialog.setHeaderText("Ajouter un étudiant pour la formation : " + current.getName());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField tfId = new TextField();
        TextField tfName = new TextField();
        TextField tfMoy = new TextField();

        VBox vb = new VBox(10);
        vb.setPadding(new javafx.geometry.Insets(10));
        vb.getChildren().addAll(new Label("Code:"), tfId, new Label("Nom:"), tfName, new Label("Moyenne (0-20):"), tfMoy);
        dialog.getDialogPane().setContent(vb);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                try {
                    String id = tfId.getText().trim();
                    String name = tfName.getText().trim();
                    float moy;
                    try {
                        moy = Float.parseFloat(tfMoy.getText().trim());
                    } catch (NumberFormatException e) {
                        throw new ValidationException("La moyenne doit être un nombre.");
                    }
                    Student s = new Student(id, name, moy, current.getId());
                    if (moy < 0 || moy > 20) {
                        throw new ValidationException("La moyenne doit être comprise entre 0 et 20.");
                    }
                    return s;
                } catch (ValidationException ve) {
                    showAlert(Alert.AlertType.ERROR, "Erreur de validation", ve.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(student -> {
            try {
                studentDAO.create(student);
                onFormationSelected(); // refresh table
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Étudiant ajouté avec succès !");
            } catch (SQLException ex) {
                showError("Erreur base de données", "Impossible d'ajouter l'étudiant", ex.getMessage());
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    private void showError(String title, String header, String details) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(header);
        TextArea ta = new TextArea(details);
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setMaxWidth(Double.MAX_VALUE);
        ta.setMaxHeight(Double.MAX_VALUE);
        a.getDialogPane().setExpandableContent(ta);
        a.showAndWait();
    }

    public Node getView() {
        return root;
    }
}
