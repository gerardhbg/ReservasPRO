package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Modality;
import javafx.stage.Stage;
import database.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.io.IOException;

public class MainController {

    @FXML private Label titleLabel;
    @FXML private Label lblReservasActivas;
    @FXML private Label lblUsuarios;
    @FXML private Label lblRecursos;
    @FXML private TextField searchField;

    @FXML private TableView<String[]> mainTable;
    @FXML private TableColumn<String[], String> colId;
    @FXML private TableColumn<String[], String> colNombre;
    @FXML private TableColumn<String[], String> colDetalle;
    @FXML private TableColumn<String[], String> colEstado;

    private String currentSection = "Inicio";

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[3]));
        showDashboard();
    }

    @FXML
    private void showDashboard() {
        currentSection = "Inicio";
        titleLabel.setText("Inicio");

        showReservas();
        currentSection = "Inicio";
        titleLabel.setText("Inicio");
    }

    @FXML
    private void showReservas() {
        currentSection = "Reservas";
        titleLabel.setText("Reservas");

        ObservableList<String[]> datos = FXCollections.observableArrayList();

        String sql = """
            SELECT 
                r.id,
                re.nombre AS recurso,
                u.nombre AS usuario,
                r.fecha_inicio,
                r.fecha_fin,
                r.estado
            FROM reservas r
            INNER JOIN usuarios u ON r.usuario_id = u.id
            INNER JOIN recursos re ON r.recurso_id = re.id
            ORDER BY r.id
            """;

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String nombre = rs.getString("recurso");
                String detalle = rs.getString("usuario")
                        + " | "
                        + rs.getDate("fecha_inicio")
                        + " a "
                        + rs.getDate("fecha_fin");
                String estado = rs.getString("estado");

                datos.add(new String[]{id, nombre, detalle, estado});
            }

            mainTable.setItems(datos);

        } catch (SQLException e) {
            showAlert("Error BBDD", "No se pudieron cargar las reservas: " + e.getMessage());
        }
    }

    @FXML
    private void showUsuarios() {
        currentSection = "Usuarios";
        titleLabel.setText("Usuarios");

        ObservableList<String[]> datos = FXCollections.observableArrayList();

        String sql = "SELECT id, nombre, email, rol, estado FROM usuarios ORDER BY id";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String nombre = rs.getString("nombre");
                String detalle = rs.getString("email") + " | " + rs.getString("rol");
                String estado = rs.getString("estado");

                datos.add(new String[]{id, nombre, detalle, estado});
            }

            mainTable.setItems(datos);

        } catch (SQLException e) {
            showAlert("Error BBDD", "No se pudieron cargar los usuarios: " + e.getMessage());
        }
    }

    @FXML
    private void showRecursos() {
        currentSection = "Recursos";
        titleLabel.setText("Espacios / Recursos");

        ObservableList<String[]> datos = FXCollections.observableArrayList();

        String sql = "SELECT id, nombre, tipo, capacidad, ubicacion, estado FROM recursos ORDER BY id";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = String.valueOf(rs.getInt("id"));
                String nombre = rs.getString("nombre");
                String detalle = rs.getString("tipo")
                        + " | Capacidad "
                        + rs.getInt("capacidad")
                        + " | "
                        + rs.getString("ubicacion");
                String estado = rs.getString("estado");

                datos.add(new String[]{id, nombre, detalle, estado});
            }

            mainTable.setItems(datos);

        } catch (SQLException e) {
            showAlert("Error BBDD", "No se pudieron cargar los recursos: " + e.getMessage());
        }
    }

    @FXML
    private void buscar() {
        String texto = searchField.getText();

        if (texto == null || texto.trim().isEmpty()) {
            reloadCurrentSection();
            return;
        }

        texto = texto.toLowerCase();

        ObservableList<String[]> filtrados = FXCollections.observableArrayList();

        for (String[] fila : mainTable.getItems()) {
            if (fila[1].toLowerCase().contains(texto)
                    || fila[2].toLowerCase().contains(texto)
                    || fila[3].toLowerCase().contains(texto)) {
                filtrados.add(fila);
            }
        }

        mainTable.setItems(filtrados);
    }

    @FXML
    private void nuevo() {
        openFormForCurrentSection();
    }

    @FXML
    private void editar() {
        String[] seleccionado = mainTable.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            showAlert("Editar", "Selecciona un registro de la tabla.");
            return;
        }

        openFormForCurrentSection();
    }

    @FXML
    private void eliminar() {
        String[] seleccionado = mainTable.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            showAlert("Eliminar", "Selecciona un registro de la tabla.");
            return;
        }

        String id = seleccionado[0];

        String tabla;

        switch (currentSection) {
            case "Reservas":
                tabla = "reservas";
                break;
            case "Usuarios":
                tabla = "usuarios";
                break;
            case "Recursos":
                tabla = "recursos";
                break;
            default:
                showAlert("Eliminar", "En Inicio no se puede eliminar. Entra en Reservas, Usuarios o Recursos.");
                return;
        }

        String sql = "DELETE FROM " + tabla + " WHERE id = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();

            showAlert("Eliminar", "Registro eliminado correctamente.");
            reloadCurrentSection();

        } catch (SQLException e) {
            showAlert("Error BBDD", "No se pudo eliminar el registro: " + e.getMessage());
        }
    }

    private void reloadCurrentSection() {
        switch (currentSection) {
            case "Reservas":
                showReservas();
                break;
            case "Usuarios":
                showUsuarios();
                break;
            case "Recursos":
                showRecursos();
                break;
            default:
                showDashboard();
                break;
        }
    }

    private void openFormForCurrentSection() {
        try {
            String fxml;

            switch (currentSection) {
                case "Usuarios":
                    fxml = "/UsuarioForm.fxml";
                    break;
                case "Recursos":
                    fxml = "/RecursoForm.fxml";
                    break;
                default:
                    fxml = "/ReservaForm.fxml";
                    break;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(currentSection);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            reloadCurrentSection();

        } catch (IOException e) {
            showAlert("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void showAlert(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}