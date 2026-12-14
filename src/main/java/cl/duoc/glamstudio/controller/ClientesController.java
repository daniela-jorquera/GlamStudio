package cl.duoc.glamstudio.controller;

import cl.duoc.glamstudio.dao.PersistenciaException;
import cl.duoc.glamstudio.model.Cliente;
import cl.duoc.glamstudio.repository.ReglaNegocioException;
import cl.duoc.glamstudio.repository.Repository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;


public class ClientesController {

    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, Integer> colCodigo;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private Label lblMensaje;

    private Repository repository;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        tabla.setPlaceholder(new Label("No hay clientes registrados."));
    }

    public void iniciar(Repository repository) {
        this.repository = repository;
        refrescarTabla();
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarCliente(seleccionado);
            refrescarTabla();
            lblMensaje.setText("Cliente " + seleccionado.getNombreCompleto() + " eliminado correctamente.");
        } catch (ReglaNegocioException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) tabla.getScene().getWindow()).close();
    }

    private void refrescarTabla() {
        tabla.setItems(FXCollections.observableArrayList(repository.listarClientes()));
    }
}
