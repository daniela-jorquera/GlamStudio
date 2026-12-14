package cl.duoc.glamstudio.controller;

import cl.duoc.glamstudio.dao.PersistenciaException;
import cl.duoc.glamstudio.model.Cliente;
import cl.duoc.glamstudio.model.Catalogos;
import cl.duoc.glamstudio.model.Servicio;
import cl.duoc.glamstudio.model.ServicioArtistico;
import cl.duoc.glamstudio.model.ServicioNovia;
import cl.duoc.glamstudio.model.ServicioSocial;
import cl.duoc.glamstudio.repository.ReglaNegocioException;
import cl.duoc.glamstudio.repository.Repository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ServicioFormController {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final LocalTime PRIMERA_HORA = LocalTime.of(9, 0);
    private static final LocalTime ULTIMA_HORA = LocalTime.of(20, 0);
    private static final int MINUTOS_ENTRE_HORAS = 30;

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cbHora;
    @FXML private ComboBox<String> cbLugar;
    @FXML private TextField txtDireccion;
    @FXML private ComboBox<String> cbEvento;
    @FXML private CheckBox chkPestanas;
    @FXML private CheckBox chkPrueba;
    @FXML private ComboBox<Integer> cbNivel;
    @FXML private CheckBox chkAccesorios;
    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private Repository repository;
    private Servicio enEdicion;
    private boolean guardado;
    private String mensaje = "";

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(ServicioSocial.TIPO, ServicioNovia.TIPO, ServicioArtistico.TIPO));
        cbLugar.setItems(FXCollections.observableArrayList(Catalogos.LUGARES));
        cbEvento.setItems(FXCollections.observableArrayList(Catalogos.EVENTOS));
        cbNivel.setItems(FXCollections.observableArrayList(1, 2, 3));

        txtCodigo.setText("Se genera automáticamente");
        txtCodigo.setEditable(false);

        // Fecha y hora van en campos separados: la fecha se elige en el calendario
        // y la hora en una lista de 09:00 a 20:00 (horario de atención), cada 30 minutos.
        dpFecha.setEditable(false);
        cbHora.setItems(FXCollections.observableArrayList(generarHoras()));

        // Solo se habilitan los campos del tipo elegido (RF6) y la dirección si es a domicilio.
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbLugar.valueProperty().addListener((obs, anterior, actual) -> actualizarDireccion());
        chkClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());

        actualizarCamposPorTipo();
        actualizarDireccion();
        actualizarCamposCliente();
    }


    public void iniciar(Repository repository, Servicio servicio) {
        this.repository = repository;
        this.enEdicion = servicio;
        cbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));

        if (servicio == null) {
            lblTitulo.setText("Nuevo servicio de maquillaje");
            if (cbCliente.getItems().isEmpty()) {
                chkClienteNuevo.setSelected(true);
            }
            return;
        }


        lblTitulo.setText("Editar servicio");
        txtCodigo.setText(servicio.getCodigo());
        cbTipo.setValue(servicio.getTipo());
        cbTipo.setDisable(true);
        cbCliente.setValue(servicio.getCliente());
        cbCliente.setDisable(true);
        chkClienteNuevo.setDisable(true);
        dpFecha.setValue(servicio.getFechaHora().toLocalDate());
        String hora = FORMATO_HORA.format(servicio.getFechaHora());
        if (!cbHora.getItems().contains(hora)) {
            cbHora.getItems().add(hora);
        }
        cbHora.setValue(hora);
        cbLugar.setValue(servicio.getLugar());
        txtDireccion.setText(servicio.getDireccion());

        if (servicio instanceof ServicioSocial social) {
            cbEvento.setValue(social.getTipoEvento());
            chkPestanas.setSelected(social.isPestanasPostizas());
        } else if (servicio instanceof ServicioNovia novia) {
            chkPrueba.setSelected(novia.isPruebaMaquillaje());
            chkPestanas.setSelected(novia.isPestanasPostizas());
        } else if (servicio instanceof ServicioArtistico artistico) {
            cbNivel.setValue(artistico.getNivelComplejidad());
            chkAccesorios.setSelected(artistico.isAccesoriosEspeciales());
        }
        btnGuardar.setText("Guardar cambios");
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensaje() {
        return mensaje;
    }



    @FXML
    private void onGuardar() {
        try {
            Servicio servicio = construirDesdeFormulario();

            if (enEdicion == null) {
                repository.agregarServicio(servicio);
                mensaje = "Servicio " + servicio.getCodigo() + " registrado correctamente.";
            } else {
                servicio.setCodigo(enEdicion.getCodigo());
                servicio.setEstado(enEdicion.getEstado());
                repository.actualizarServicio(servicio);
                mensaje = "Servicio " + servicio.getCodigo() + " actualizado correctamente.";
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Servicio construirDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de maquillaje.");
        }
        Cliente cliente = (enEdicion != null) ? enEdicion.getCliente() : obtenerCliente();
        LocalDateTime fechaHora = leerFechaHora();
        String lugar = cbLugar.getValue();
        if (lugar == null) {
            throw new IllegalArgumentException("Selecciona el lugar del servicio.");
        }
        String direccion = txtDireccion.getText();

        if (ServicioSocial.TIPO.equals(tipo)) {
            String evento = cbEvento.getValue();
            if (evento == null) {
                throw new IllegalArgumentException("Selecciona el tipo de evento.");
            }
            return new ServicioSocial(cliente, fechaHora, lugar, direccion, evento, chkPestanas.isSelected());
        }
        if (ServicioNovia.TIPO.equals(tipo)) {
            return new ServicioNovia(cliente, fechaHora, lugar, direccion, chkPrueba.isSelected(), chkPestanas.isSelected());
        }
        Integer nivel = cbNivel.getValue();
        if (nivel == null) {
            throw new IllegalArgumentException("Selecciona el nivel de complejidad (1 a 3).");
        }
        return new ServicioArtistico(cliente, fechaHora, lugar, direccion, nivel, chkAccesorios.isSelected());
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
        }
        Cliente seleccionado = cbCliente.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Selecciona un cliente o registra uno nuevo.");
        }
        return seleccionado;
    }

    private LocalDateTime leerFechaHora() {
        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona la fecha del servicio.");
        }
        String texto = cbHora.getValue();
        if (texto == null) {
            throw new IllegalArgumentException("Selecciona la hora del servicio.");
        }
        LocalDateTime fechaHora = LocalDateTime.of(fecha, LocalTime.parse(texto, FORMATO_HORA));
        // La fecha no puede ser anterior a hoy; al editar solo se revisa si se cambió.
        if (enEdicion == null || !fechaHora.equals(enEdicion.getFechaHora())) {
            Servicio.validarFechaNoPasada(fechaHora);
        }
        return fechaHora;
    }


    private List<String> generarHoras() {
        List<String> horas = new ArrayList<>();
        LocalTime hora = PRIMERA_HORA;
        while (!hora.isAfter(ULTIMA_HORA)) {
            horas.add(FORMATO_HORA.format(hora));
            hora = hora.plusMinutes(MINUTOS_ENTRE_HORAS);
        }
        return horas;
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean social = ServicioSocial.TIPO.equals(tipo);
        boolean novia = ServicioNovia.TIPO.equals(tipo);
        boolean artistico = ServicioArtistico.TIPO.equals(tipo);

        cbEvento.setDisable(!social);
        chkPestanas.setDisable(!(social || novia));
        chkPrueba.setDisable(!novia);
        cbNivel.setDisable(!artistico);
        chkAccesorios.setDisable(!artistico);
    }

    private void actualizarDireccion() {
        boolean domicilio = Catalogos.DOMICILIO.equals(cbLugar.getValue());
        txtDireccion.setDisable(!domicilio);
        if (!domicilio) {
            txtDireccion.clear();
        }
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cbCliente.setDisable(nuevo || enEdicion != null);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
        txtCorreo.setDisable(!nuevo);
    }

    private void mostrarError(String texto) {
        lblMensaje.setText(texto);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}
