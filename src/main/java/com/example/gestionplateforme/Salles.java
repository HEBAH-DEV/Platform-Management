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
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class Salles {

    @FXML
    private ComboBox<String> salleComboBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<String> timeSlotComboBox;

    @FXML
    private Label statusLabel;

    @FXML
    private Button confirmButton;

    @FXML
    private TextField cinField;

    @FXML
    private TableView<Reservation> reservationsTable;

    @FXML
    private TableColumn<Reservation, String> salleColumn;

    @FXML
    private TableColumn<Reservation, LocalDate> dateColumn;

    @FXML
    private TableColumn<Reservation, String> timeSlotColumn;

    @FXML
    private TableColumn<Reservation, String> cinColumn;

    @FXML
    private Button deleteButton;
    @FXML
    private Button accueilButton;


    @FXML
    public void initialize() {
        loadSalleOptions();
        loadTimeSlots();
        setupTableColumns();
    }
    private void updateReservationInDatabase(Reservation reservation) {
        try {
            Connection connection = DatabaseCnx.getConnection();
            String query = "UPDATE reservations SET salle_name = ?, reservation_date = ?, time_slot = ?, user_id = (SELECT id_U FROM utilisateur WHERE cin = ?) WHERE id_reservation = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, reservation.getSalle());
            statement.setDate(2, java.sql.Date.valueOf(reservation.getDate()));
            statement.setString(3, reservation.getTimeSlot());
            statement.setString(4, reservation.getCin());
            statement.setInt(5, reservation.getIdReservation());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void setupTableColumns() {
        salleColumn.setCellValueFactory(cellData -> cellData.getValue().salleProperty());
        salleColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        salleColumn.setOnEditCommit(event -> {
            Reservation reservation = event.getRowValue();
            reservation.setSalle(event.getNewValue());
            updateReservationInDatabase(reservation);
        });

        dateColumn.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
        dateColumn.setCellFactory(TextFieldTableCell.forTableColumn(new LocalDateStringConverter()));
        dateColumn.setOnEditCommit(event -> {
            Reservation reservation = event.getRowValue();
            reservation.setDate(event.getNewValue());
            updateReservationInDatabase(reservation);
        });

        timeSlotColumn.setCellValueFactory(cellData -> cellData.getValue().timeSlotProperty());
        timeSlotColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        timeSlotColumn.setOnEditCommit(event -> {
            Reservation reservation = event.getRowValue();
            reservation.setTimeSlot(event.getNewValue());
            updateReservationInDatabase(reservation);
        });

        cinColumn.setCellValueFactory(cellData -> cellData.getValue().cinProperty());
        cinColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        cinColumn.setOnEditCommit(event -> {
            Reservation reservation = event.getRowValue();
            reservation.setCin(event.getNewValue());
            updateReservationInDatabase(reservation);
        });

        reservationsTable.setEditable(true);
    }

    private void loadSalleOptions() {
        ObservableList<String> salles = FXCollections.observableArrayList("Meeting", "Shooting", "Coding", "Coworking");
        salleComboBox.setItems(salles);
    }

    private void loadTimeSlots() {
        ObservableList<String> timeSlots = FXCollections.observableArrayList(
                "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
                "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00",
                "16:00-17:00", "17:00-18:00"
        );
        timeSlotComboBox.setItems(timeSlots);
    }

    @FXML
    private void handleReservation() throws SQLException {
        String cin = cinField.getText();
        String selectedSalle = salleComboBox.getValue();
        LocalDate selectedDate = datePicker.getValue();
        String selectedTimeSlot = timeSlotComboBox.getValue();

        if (cin == null || cin.isEmpty() || selectedSalle == null || selectedDate == null || selectedTimeSlot == null) {
            statusLabel.setText("Veuillez remplir tous les champs !");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        int userId = validateCIN(cin);
        if (userId == -1) {
            statusLabel.setText("CIN invalide. Veuillez vous inscrire d'abord.");
            statusLabel.setTextFill(Color.RED);
            return;
        }
        if (checkAvailability(selectedSalle, selectedDate, selectedTimeSlot)) {
            makeReservation(userId, selectedSalle, selectedDate, selectedTimeSlot);
            statusLabel.setText("Réservation confirmée !");
            statusLabel.setTextFill(Color.GREEN);
        } else {
            statusLabel.setText("Ce créneau est déjà réservé.");
            statusLabel.setTextFill(Color.RED);
        }
    }

    @FXML
    private void showReservations() {
        reservationsTable.setVisible(true);
        deleteButton.setVisible(true);
        loadReservations();
    }

    @FXML
    private void handleDeleteReservation() {
        Reservation selectedReservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (selectedReservation == null) {
            statusLabel.setText("Veuillez sélectionner une réservation à supprimer.");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        try {
            Connection connection = DatabaseCnx.getConnection();
            String query = "DELETE FROM reservations WHERE salle_name = ? AND reservation_date = ? AND time_slot = ? AND user_id = (SELECT id_U FROM utilisateur WHERE cin = ?)";
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, selectedReservation.getSalle());
                statement.setDate(2, java.sql.Date.valueOf(selectedReservation.getDate()));
                statement.setString(3, selectedReservation.getTimeSlot());
                statement.setString(4, selectedReservation.getCin());
                statement.executeUpdate();
            }
            loadReservations();
            statusLabel.setText("Réservation supprimée avec succès !");
            statusLabel.setTextFill(Color.GREEN);
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors de la suppression de la réservation.");
            statusLabel.setTextFill(Color.RED);
        }
    }

    private boolean checkAvailability(String salle, LocalDate date, String timeSlot) throws SQLException {
        Connection connection = DatabaseCnx.getConnection();
        String query = "SELECT * FROM reservations WHERE salle_name = ? AND reservation_date = ? AND time_slot = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, salle);
            statement.setDate(2, java.sql.Date.valueOf(date));
            statement.setString(3, timeSlot);
            ResultSet resultSet = statement.executeQuery();
            return !resultSet.next(); // No results means the slot is available
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void makeReservation(int userId, String salle, LocalDate date, String timeSlot) throws SQLException {
        Connection connection = DatabaseCnx.getConnection();
        String query = "INSERT INTO reservations (user_id, salle_name, reservation_date, time_slot) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userId);
            statement.setString(2, salle);
            statement.setDate(3, java.sql.Date.valueOf(date));
            statement.setString(4, timeSlot);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int validateCIN(String cin) throws SQLException {
        Connection connection = DatabaseCnx.getConnection();
        String query = "SELECT id_U FROM utilisateur WHERE cin = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, cin);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("id_U");
            } else {
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    private void loadReservations() {
        ObservableList<Reservation> reservations = FXCollections.observableArrayList();
        try {
            Connection connection = DatabaseCnx.getConnection();
            String query = "SELECT r.id_reservation, r.salle_name, r.reservation_date, r.time_slot, u.cin " +
                    "FROM reservations r " +
                    "JOIN utilisateur u ON r.user_id = u.id_U";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int idReservation = resultSet.getInt("id_reservation");
                String salle = resultSet.getString("salle_name");
                LocalDate date = resultSet.getDate("reservation_date").toLocalDate();
                String timeSlot = resultSet.getString("time_slot");
                String cin = resultSet.getString("cin");
                reservations.add(new Reservation(idReservation, salle, date, timeSlot, cin));
            }
            reservationsTable.setItems(reservations);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleAccueilButtonAction() {
        Stage stage = (Stage) accueilButton.getScene().getWindow();
        SceneSwitcher.switchToHome(stage);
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