package controller;

import database.ConexionBD;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservaFormController {

    @FXML private ComboBox<String> cmbUsuario;
    @FXML private ComboBox<String> cmbRecurso;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFin;
    @FXML private TextArea txtObservaciones;

    @FXML
    public void initialize() {
        cargarUsuarios();
        cargarRecursos();

        cmbEstado.setItems(FXCollections.observableArrayList(
                "Activa",
                "Cancelada",
                "Finalizada"
        ));

        cmbEstado.setValue("Activa");
    }

    private void cargarUsuarios() {
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement("SELECT id, nombre FROM usuarios WHERE estado = 'Activo' ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String usuario = rs.getInt("id") + " - " + rs.getString("nombre");
                cmbUsuario.getItems().add(usuario);
            }

        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudieron cargar los usuarios: " + e.getMessage());
        }
    }

    private void cargarRecursos() {
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement("SELECT id, nombre FROM recursos WHERE estado = 'Disponible' ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String recurso = rs.getInt("id") + " - " + rs.getString("nombre");
                cmbRecurso.getItems().add(recurso);
            }

        } catch (SQLException e) {
            mostrarAlerta("Error", "No se pudieron cargar los recursos: " + e.getMessage());
        }
    }

    @FXML
    private void guardar() {
        if (cmbUsuario.getValue() == null ||
                cmbRecurso.getValue() == null ||
                dpInicio.getValue() == null ||
                dpFin.getValue() == null ||
                cmbEstado.getValue() == null) {

            mostrarAlerta("Campos obligatorios", "Rellena usuario, recurso, fechas y estado.");
            return;
        }

        if (dpFin.getValue().isBefore(dpInicio.getValue())) {
            mostrarAlerta("Fechas incorrectas", "La fecha fin no puede ser anterior a la fecha inicio.");
            return;
        }

        int usuarioId = obtenerId(cmbUsuario.getValue());
        int recursoId = obtenerId(cmbRecurso.getValue());

        String sql = """
                INSERT INTO reservas 
                (usuario_id, recurso_id, fecha_inicio, fecha_fin, estado, observaciones)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            ps.setInt(2, recursoId);
            ps.setDate(3, java.sql.Date.valueOf(dpInicio.getValue()));
            ps.setDate(4, java.sql.Date.valueOf(dpFin.getValue()));
            ps.setString(5, cmbEstado.getValue());
            ps.setString(6, txtObservaciones.getText());

            ps.executeUpdate();

            mostrarAlerta("Reserva guardada", "La reserva se ha guardado correctamente.");
            closeWindow();

        } catch (SQLException e) {
            mostrarAlerta("Error BBDD", "No se pudo guardar la reserva: " + e.getMessage());
        }
    }

    private int obtenerId(String textoCombo) {
        String[] partes = textoCombo.split(" - ");
        return Integer.parseInt(partes[0]);
    }

    @FXML
    private void cancelar() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cmbUsuario.getScene().getWindow();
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