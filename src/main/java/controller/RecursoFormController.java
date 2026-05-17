package controller;

import database.ConexionBD;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RecursoFormController {

    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Spinner<Integer> spnCapacidad;
    @FXML private TextField txtUbicacion;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextArea txtDescripcion;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                "Habitación individual",
                "Habitación doble",
                "Suite",
                "Instalación deportiva",
                "Restaurante",
                "Spa",
                "Evento",
                "Parking"
        ));

        cmbEstado.setItems(FXCollections.observableArrayList(
                "Disponible",
                "Mantenimiento",
                "No disponible"
        ));

        spnCapacidad.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 1)
        );

        cmbTipo.setValue("Habitación individual");
        cmbEstado.setValue("Disponible");
    }

    @FXML
    private void guardar() {
        if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()
                || cmbTipo.getValue() == null
                || txtUbicacion.getText() == null || txtUbicacion.getText().trim().isEmpty()
                || cmbEstado.getValue() == null) {

            mostrarAlerta("Campos obligatorios", "Rellena nombre, tipo, ubicación y estado.");
            return;
        }

        String sql = """
                INSERT INTO recursos
                (nombre, tipo, capacidad, ubicacion, estado, descripcion)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, cmbTipo.getValue());
            ps.setInt(3, spnCapacidad.getValue());
            ps.setString(4, txtUbicacion.getText().trim());
            ps.setString(5, cmbEstado.getValue());
            ps.setString(6, txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim());

            ps.executeUpdate();

            mostrarAlerta("Recurso guardado", "El recurso se ha guardado correctamente.");
            closeWindow();

        } catch (SQLException e) {
            mostrarAlerta("Error BBDD", "No se pudo guardar el recurso: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}