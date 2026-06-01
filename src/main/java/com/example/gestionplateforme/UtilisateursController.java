package com.example.gestionplateforme;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class UtilisateursController {

    @FXML
    private TableView<User> tableView;
    @FXML
    private TableColumn<User, String> nomColumn;
    @FXML
    private TableColumn<User, String> prenomColumn;
    @FXML
    private TableColumn<User, String> cinColumn;
    @FXML
    private TableColumn<User, String> telColumn;
    @FXML
    private TableColumn<User, LocalDate> dateNaissanceColumn;
    @FXML
    private TableColumn<User, String> statusColumn;
    @FXML
    private TableColumn<User, String> orientationColumn;

    @FXML
    private TextField nomField;
    @FXML
    private TextField prenomField;
    @FXML
    private TextField cinField;
    @FXML
    private TextField telField;
    @FXML
    private DatePicker dateNaissancePicker;
    @FXML
    private TextField statusField;
    @FXML
    private Button accueilButton;
    @FXML
    private ComboBox<String> orientationComboBox;
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private Connection connection;

    @FXML
    public void initialize() throws SQLException {
        DatabaseCnx db = new DatabaseCnx();
        connection = db.getConnection();

        nomColumn.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        prenomColumn.setCellValueFactory(cellData -> cellData.getValue().prenomProperty());
        cinColumn.setCellValueFactory(cellData -> cellData.getValue().cinProperty());
        telColumn.setCellValueFactory(cellData -> cellData.getValue().telProperty());
        dateNaissanceColumn.setCellValueFactory(cellData -> cellData.getValue().dateNaissanceProperty());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        orientationColumn.setCellValueFactory(cellData -> cellData.getValue().orientationProperty());

        loadData();
        tableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                showUserDetails(newValue);
            }
        });
    }

    @FXML
    private void handleAddUser() {
        String nom = nomField.getText();
        String prenom = prenomField.getText();
        String cin = cinField.getText();
        String tel = telField.getText();
        LocalDate dateNaissance = dateNaissancePicker.getValue();
        String status = statusField.getText();
        String orientation = orientationComboBox.getValue();

       if (nom.isEmpty() || prenom.isEmpty() || cin.isEmpty() || tel.isEmpty() || dateNaissancePicker.getValue() == null || status.isEmpty() || orientation == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Champs manquants");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez remplir tous les champs.");
            alert.showAndWait();
            return;
        }

        if (dateNaissance == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de date");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une date.");
            alert.showAndWait();
            return;
        } else if (dateNaissance.isBefore(LocalDate.of(1979, 1, 1)) || dateNaissance.isAfter(LocalDate.of(2006, 12, 31))) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur de date");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner une date valide entre 1979 et 2006.");
            alert.showAndWait();
            return;
        }

        User newUser = new User(0, nom, prenom, cin, tel, dateNaissance, status, orientation);

        String query = "INSERT INTO utilisateur (nom, prenom, cin, tel, date_naissance, status, orientation) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseCnx.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, nom);
            stmt.setString(2, prenom);
            stmt.setString(3, cin);
            stmt.setString(4, tel);
            stmt.setDate(5, java.sql.Date.valueOf(dateNaissance));
            stmt.setString(6, status);
            stmt.setString(7, orientation);

            stmt.executeUpdate();

            tableView.getItems().add(newUser);
            clearFields();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("L'utilisateur a été ajouté avec succès.");
            alert.showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Une erreur s'est produite lors de l'ajout de l'utilisateur. Veuillez réessayer.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleUpdateUser() {
        User selectedUser = tableView.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.setContentText("Veuillez sélectionner un utilisateur dans la liste.");
            alert.showAndWait();
            return;
        }

        String newNom = nomField.getText().isEmpty() ? selectedUser.getNom() : nomField.getText();
        String newPrenom = prenomField.getText().isEmpty() ? selectedUser.getPrenom() : prenomField.getText();
        String newCin = cinField.getText().isEmpty() ? selectedUser.getCin() : cinField.getText();
        String newTel = telField.getText().isEmpty() ? selectedUser.getTel() : telField.getText();
        String newStatus = statusField.getText().isEmpty() ? selectedUser.getStatus() : statusField.getText();
        String newOrientation = orientationComboBox.getValue() == null ? selectedUser.getOrientation() : orientationComboBox.getValue();
        LocalDate newDateNaissance = dateNaissancePicker.getValue();
        if (newDateNaissance != null) {
            if (newDateNaissance.isBefore(LocalDate.of(1979, 1, 1)) || newDateNaissance.isAfter(LocalDate.of(2006, 12, 31))) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur de date");
                alert.setHeaderText(null);
                alert.setContentText("Veuillez sélectionner une date valide entre 1979 et 2006.");
                alert.showAndWait();
                return;
            }
        } else {
            newDateNaissance = selectedUser.getDateNaissance(); // Conserver la date actuelle si le champ est vide
        }

        String query = "UPDATE utilisateur SET nom = ?, prenom = ?, cin = ?, tel = ?, date_naissance = ?, status = ?, orientation = ? WHERE id_U = ?";
        try (Connection conn = DatabaseCnx.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newNom);
            stmt.setString(2, newPrenom);
            stmt.setString(3, newCin);
            stmt.setString(4, newTel);
            stmt.setDate(5, java.sql.Date.valueOf(newDateNaissance));
            stmt.setString(6, newStatus);
            stmt.setString(7, newOrientation);
            stmt.setInt(8, selectedUser.getId());

            stmt.executeUpdate();

            // Mettre à jour l'objet sélectionné avec les nouvelles valeurs
            selectedUser.setNom(newNom);
            selectedUser.setPrenom(newPrenom);
            selectedUser.setCin(newCin);
            selectedUser.setTel(newTel);
            selectedUser.setDateNaissance(newDateNaissance);
            selectedUser.setStatus(newStatus);
            selectedUser.setOrientation(newOrientation);
            tableView.refresh();

            clearFields();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText(null);
            alert.setContentText("L'utilisateur a été mis à jour avec succès.");
            alert.showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Une erreur s'est produite lors de la mise à jour de l'utilisateur. Veuillez réessayer.");
            alert.showAndWait();
        }
    }
    @FXML
    private void handleDeleteUser() {
        User selectedUser = tableView.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Supprimer l'utilisateur");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cet utilisateur ?");

            if (alert.showAndWait().get() == ButtonType.OK) {
                String query = "DELETE FROM utilisateur WHERE cin = ?";
                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setString(1, selectedUser.getCin());
                    preparedStatement.executeUpdate();

                    loadData();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        } else {
            showAlert("Erreur", "Aucun utilisateur sélectionné.");
        }
    }

    private void loadData() {
        userList.clear();
        String query = "SELECT * FROM utilisateur";
        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);

            while (resultSet.next()) {
                int id = resultSet.getInt("id_U");
                String nom = resultSet.getString("nom");
                String prenom = resultSet.getString("prenom");
                String cin = resultSet.getString("cin");
                String tel = resultSet.getString("tel");
                Date dateNaissance = resultSet.getDate("date_naissance");
                String status = resultSet.getString("status");
                String orientation = resultSet.getString("orientation");

                userList.add(new User(id, nom, prenom, cin, tel, dateNaissance.toLocalDate(), status, orientation));
            }
            tableView.setItems(userList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        nomField.clear();
        prenomField.clear();
        cinField.clear();
        telField.clear();
        dateNaissancePicker.setValue(null); // Réinitialise le DatePicker
        statusField.clear();
        orientationComboBox.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    private void showUserDetails(User user) {
        nomField.setText(user.getNom());
        prenomField.setText(user.getPrenom());
        cinField.setText(user.getCin());
        telField.setText(user.getTel());
        dateNaissancePicker.setValue(user.getDateNaissance());
        statusField.setText(user.getStatus());
        orientationComboBox.setValue(user.getOrientation());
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