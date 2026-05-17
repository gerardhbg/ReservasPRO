package controller;

import database.ConexionBD;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UsuarioFormController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cmbRol;
    @FXML private ComboBox<String> cmbEstado;

    @FXML
    public void initialize() {
        cmbRol.setItems(FXCollections.observableArrayList(
                "Cliente",
                "Recepción",
                "Administrador"
        ));

        cmbEstado.setItems(FXCollections.observableArrayList(
                "Activo",
                "Inactivo"
        ));

        cmbRol.setValue("Cliente");
        cmbEstado.setValue("Activo");
    }

    @FXML
    private void guardar() {
        if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()
                || txtEmail.getText() == null || txtEmail.getText().trim().isEmpty()
                || cmbRol.getValue() == null
                || cmbEstado.getValue() == null) {

            mostrarAlerta("Campos obligatorios", "Rellena nombre, email, rol y estado.");
            return;
        }

        String sql = """
                INSERT INTO usuarios
                (nombre, email, telefono, rol, estado)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, txtEmail.getText().trim());
            ps.setString(3, txtTelefono.getText() == null ? "" : txtTelefono.getText().trim());
            ps.setString(4, cmbRol.getValue());
            ps.setString(5, cmbEstado.getValue());

            ps.executeUpdate();

            mostrarAlerta("Usuario guardado", "El usuario se ha guardado correctamente.");
            closeWindow();

        } catch (SQLException e) {
            mostrarAlerta("Error BBDD", "No se pudo guardar el usuario: " + e.getMessage());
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