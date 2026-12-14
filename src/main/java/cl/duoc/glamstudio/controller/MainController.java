package cl.duoc.glamstudio.controller;

import cl.duoc.glamstudio.dao.PersistenciaException;
import cl.duoc.glamstudio.model.Catalogos;
import cl.duoc.glamstudio.model.Servicio;
import cl.duoc.glamstudio.repository.ReglaNegocioException;
import cl.duoc.glamstudio.repository.Repository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;


public class MainController {

    private static final String RUTA_FORMULARIO = "/cl/duoc/glamstudio/view/servicio-form.fxml";
    private static final String RUTA_CLIENTES = "/cl/duoc/glamstudio/view/clientes-view.fxml";
    private static final String FILTRO_TODOS = "Todos";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final Repository repository;
    private final ObservableList<Servicio> servicios = FXCollections.observableArrayList();
    private final FilteredList<Servicio> serviciosFiltrados = new FilteredList<>(servicios, s -> true);

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Servicio> tabla;
    @FXML private TableColumn<Servicio, String> colCodigo;
    @FXML private TableColumn<Servicio, String> colTipo;
    @FXML private TableColumn<Servicio, String> colCliente;
    @FXML private TableColumn<Servicio, String> colEstado;
    @FXML private TableColumn<Servicio, String> colPrecio;
    @FXML private TableColumn<Servicio, String> colFecha;
    @FXML private TableColumn<Servicio, String> colHora;
    @FXML private TableColumn<Servicio, String> colLugar;
    @FXML private TableColumn<Servicio, Integer> colDuracion;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    public MainController(Repository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearValor(c.getValue().calcularPrecio())));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(FORMATO_FECHA.format(c.getValue().getFechaHora())));
        colHora.setCellValueFactory(c -> new SimpleStringProperty(FORMATO_HORA.format(c.getValue().getFechaHora())));
        colLugar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLugar()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularDuracionMinutos()));
        tabla.setPlaceholder(new Label("No hay servicios para mostrar."));

        // Cada fila lleva un estilo distinto según el estado del servicio (I2).
        tabla.setRowFactory(tv -> new TableRow<Servicio>() {
            @Override
            protected void updateItem(Servicio servicio, boolean vacio) {
                super.updateItem(servicio, vacio);
                getStyleClass().removeIf(clase -> clase.startsWith("fila-"));
                if (!vacio && servicio != null) {
                    getStyleClass().add("fila-" + servicio.getEstado().toLowerCase());
                }
            }
        });
        tabla.setItems(serviciosFiltrados);

        // Búsqueda en tiempo real combinada con el filtro por tipo (I3).
        cbFiltroTipo.setItems(FXCollections.observableArrayList(FILTRO_TODOS, "Social", "Novia", "Artístico"));
        cbFiltroTipo.setValue(FILTRO_TODOS);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        try {
            repository.cargar();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        refrescarTabla();
    }


    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Servicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un servicio de la tabla para editar.");
            return;
        }
        if (seleccionado.getEstado().equals(Catalogos.FINALIZADO)) {
            mostrarError("El servicio " + seleccionado.getCodigo() + " está finalizado y no se puede modificar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Servicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un servicio de la tabla para eliminar.");
            return;
        }
        if (!confirmarEliminacion(seleccionado)) {
            mostrarInfo("Eliminación cancelada: el servicio se mantiene sin cambios.");
            return;
        }
        try {
            repository.eliminarServicio(seleccionado);
            refrescarTabla();
            mostrarExito("Servicio " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Servicio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un servicio de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionado);
            refrescarTabla();
            mostrarExito("Servicio " + seleccionado.getCodigo() + " ahora está " + seleccionado.getEstado() + ".");
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_CLIENTES));
            Parent raiz = loader.load();
            ClientesController controlador = loader.getController();
            controlador.iniciar(repository);
            abrirVentana(raiz, "Clientes registrados");
            refrescarTabla();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la vista de clientes: " + e.getMessage());
        }
    }


    private void abrirFormulario(Servicio servicio) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_FORMULARIO));
            Parent raiz = loader.load();
            ServicioFormController formulario = loader.getController();
            formulario.iniciar(repository, servicio);
            abrirVentana(raiz, servicio == null ? "Nuevo servicio" : "Editar servicio " + servicio.getCodigo());

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarExito(formulario.getMensaje());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void abrirVentana(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.initOwner(tabla.getScene().getWindow());
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        ventana.showAndWait();
    }

    private boolean confirmarEliminacion(Servicio servicio) {
        ButtonType aceptar = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.getButtonTypes().setAll(aceptar, cancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Desea eliminar el servicio " + servicio.getCodigo() + "?");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == aceptar;
    }


    private void aplicarFiltro() {
        String tipo = cbFiltroTipo.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        serviciosFiltrados.setPredicate(servicio -> {
            boolean cumpleTipo = tipo == null || FILTRO_TODOS.equals(tipo) || servicio.getTipo().equals(tipo);
            boolean cumpleTexto = texto.isEmpty()
                    || servicio.getCodigo().toLowerCase().contains(texto)
                    || servicio.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || servicio.getCliente().getTelefono().contains(texto)
                    || servicio.getCliente().getCorreo().toLowerCase().contains(texto);
            return cumpleTipo && cumpleTexto;
        });
    }


    private void refrescarTabla() {
        servicios.setAll(repository.listarServicios());
        lblCantidad.setText("Servicios registrados: " + servicios.size());
        lblTotal.setText("Suma de precios: " + formatearValor(repository.calcularTotal()));
    }

    private String formatearValor(int valor) {
        return String.format(LOCALE_CL, "$%,d", valor);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(mensaje);
    }
}
