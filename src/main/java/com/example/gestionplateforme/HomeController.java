package com.example.gestionplateforme;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Objects;

public class HomeController {

    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    private Button utilisateursButton;

    @FXML
    private Button projetsButton;

    @FXML
    private Button sallesButton;

    @FXML
    private Label userCountLabel;

    @FXML
    private Label projectCountLabel;
    @FXML
    public void initialize() {
        updateCounts();
    }
    private Connection connect() {
        try {
            String url = "jdbc:mysql://localhost:3306/GestionPlateforme";
            String user = "root";
            String password = "root";

            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    @FXML
    public void handleUtilisateurs() {
        loadPage("Utilisateurs.fxml");
    }

    @FXML
    public void handleProjets() {
        loadPage("Projets.fxml");
    }

    @FXML
    public void handleSalles() {
        loadPage("Salles.fxml");
    }

    private void loadPage(String pageName) {
        if (stage != null) {
            try {
                Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(pageName)));
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Stage is null");
        }
    }

    private void updateCounts() {
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {

            String userCountQuery = "SELECT COUNT(*) AS count FROM utilisateur";
            ResultSet userCountResult = statement.executeQuery(userCountQuery);
            if (userCountResult.next()) {
                int userCount = userCountResult.getInt("count");
                userCountLabel.setText("Nombre d'Utilisateurs: " + userCount);
            }

            String projectCountQuery = "SELECT COUNT(*) AS count FROM projet";
            ResultSet projectCountResult = statement.executeQuery(projectCountQuery);
            if (projectCountResult.next()) {
                int projectCount = projectCountResult.getInt("count");
                projectCountLabel.setText("Nombre de Projets: " + projectCount);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    private void handleDeconnexion(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();

        try {
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Une erreur s'est produite lors de la redirection vers la page de connexion.");
            alert.showAndWait();
        }
    }
}