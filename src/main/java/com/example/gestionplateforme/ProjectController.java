package com.example.gestionplateforme;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.Stack;

public class ProjectController {

    @FXML
    private Text titleText;

    @FXML
    private TableView<Project> tableViewProjets;

    @FXML
    private TableColumn<Project, Integer> columnId;

    @FXML
    private TableColumn<Project, String> columnNom;

    @FXML
    private TableColumn<Project, String> columnNPorteur0;

    @FXML
    private TableColumn<Project, String> columnNPorteur1;

    @FXML
    private TableColumn<Project, Double> columnMontantEngage;

    @FXML
    private TableColumn<Project, String> columnContNum;

    @FXML
    private TableColumn<Project, String> columnContNat;

    @FXML
    private TextField textFieldNom;

    @FXML
    private TextField textFieldNPorteur0;

    @FXML
    private TextField textFieldNPorteur1;

    @FXML
    private TextField textFieldMontantEngage;

    @FXML
    private TextField textFieldContNum;

    @FXML
    private TextField textFieldContNat;
    @FXML
    private Button accueilButton;
    @FXML
    private void initialize() {
        setupTableColumns();
        loadProjects();

        tableViewProjets.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                textFieldNom.setText(newValue.getIntituleP());
                textFieldNPorteur0.setText(newValue.getNPorteur0());
                textFieldNPorteur1.setText(newValue.getNPorteur1());
                textFieldMontantEngage.setText(String.valueOf(newValue.getMontantEngage()));
                textFieldContNum.setText(newValue.getContNum());
                textFieldContNat.setText(newValue.getContNat());
            }
        });
    }

    private void setupTableColumns() {
        columnId.setCellValueFactory(new PropertyValueFactory<>("idP"));
        columnNom.setCellValueFactory(new PropertyValueFactory<>("intituleP"));
        columnNPorteur0.setCellValueFactory(new PropertyValueFactory<>("nPorteur0"));
        columnNPorteur1.setCellValueFactory(new PropertyValueFactory<>("nPorteur1"));
        columnMontantEngage.setCellValueFactory(new PropertyValueFactory<>("montantEngage"));
        columnContNum.setCellValueFactory(new PropertyValueFactory<>("contNum"));
        columnContNat.setCellValueFactory(new PropertyValueFactory<>("contNat"));
    }

    private void loadProjects() {
        ObservableList<Project> projects = FXCollections.observableArrayList();
        String query = "SELECT * FROM projet";
        try (Connection connection = DatabaseCnx.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                projects.add(new Project(
                        resultSet.getInt("id_P"),
                        resultSet.getString("intitule_p"),
                        resultSet.getString("n_porteur_p0"),
                        resultSet.getString("n_porteur_p1"),
                        resultSet.getDouble("montant_engage_p"),
                        resultSet.getString("cont_num"),
                        resultSet.getString("cont_nat")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        tableViewProjets.setItems(projects);
    }
    @FXML
    private void handleAddProject() {
        String intituleP = textFieldNom.getText();
        String nPorteur0 = textFieldNPorteur0.getText();
        String nPorteur1 = textFieldNPorteur1.getText();
        
        double montantEngage = 0.0;
        try {
            montantEngage = Double.parseDouble(textFieldMontantEngage.getText());
        } catch (NumberFormatException e) {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Erreur de saisie");
            alert.setHeaderText(null);
            alert.setContentText("Le montant engagé doit être un nombre valide.");
            alert.showAndWait();
            return;
        }
        
        String contNum = textFieldContNum.getText();
        String contNat = textFieldContNat.getText();

        String query = "INSERT INTO projet (intitule_p, n_porteur_p0, n_porteur_p1, montant_engage_p, cont_num, cont_nat) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseCnx.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, intituleP);
            preparedStatement.setString(2, nPorteur0);
            preparedStatement.setString(3, nPorteur1);
            preparedStatement.setDouble(4, montantEngage);
            preparedStatement.setString(5, contNum);
            preparedStatement.setString(6, contNat);

            preparedStatement.executeUpdate();
            loadProjects();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleEditProject() {
        Project selectedProject = tableViewProjets.getSelectionModel().getSelectedItem();

        if (selectedProject != null) {
            String intituleP = textFieldNom.getText();
            String nPorteur0 = textFieldNPorteur0.getText();
            String nPorteur1 = textFieldNPorteur1.getText();
            
            double montantEngage = 0.0;
            try {
                montantEngage = Double.parseDouble(textFieldMontantEngage.getText());
            } catch (NumberFormatException e) {
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erreur de saisie");
                alert.setHeaderText(null);
                alert.setContentText("Le montant engagé doit être un nombre valide.");
                alert.showAndWait();
                return;
            }
            
            String contNum = textFieldContNum.getText();
            String contNat = textFieldContNat.getText();

            String query = "UPDATE projet SET intitule_p = ?, n_porteur_p0 = ?, n_porteur_p1 = ?, montant_engage_p = ?, cont_num = ?, cont_nat = ? WHERE id_P = ?";

            try (Connection connection = DatabaseCnx.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(query)) {

                preparedStatement.setString(1, intituleP);
                preparedStatement.setString(2, nPorteur0);
                preparedStatement.setString(3, nPorteur1);
                preparedStatement.setDouble(4, montantEngage);
                preparedStatement.setString(5, contNum);
                preparedStatement.setString(6, contNat);
                preparedStatement.setInt(7, selectedProject.getIdP());

                preparedStatement.executeUpdate();
                loadProjects();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    @FXML
    private void handleDeleteProject() {
        Project selectedProject = tableViewProjets.getSelectionModel().getSelectedItem();

        if (selectedProject != null) {
            String query = "DELETE FROM projet WHERE id_P = " + selectedProject.getIdP();

            Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText(null);
            alert.setContentText("Are you sure you want to delete this project?");
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                try (Connection connection = DatabaseCnx.getConnection();
                     Statement statement = connection.createStatement()) {

                    statement.executeUpdate(query);
                    loadProjects();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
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
    @FXML
    private void handleAccueilButtonAction() {
        Stage stage = (Stage) accueilButton.getScene().getWindow();
        SceneSwitcher.switchToHome(stage);
    }
    }