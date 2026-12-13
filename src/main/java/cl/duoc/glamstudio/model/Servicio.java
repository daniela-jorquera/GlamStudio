package cl.duoc.glamstudio.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.regex.Pattern;


public abstract class Servicio implements CalculableDuracion {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^MS-(?!0000)[0-9]{4}$");
    private static final LocalTime HORA_APERTURA = LocalTime.of(9, 0);
    private static final LocalTime HORA_CIERRE = LocalTime.of(20, 0);

    private String codigo;
    private Cliente cliente;
    private LocalDateTime fechaHora;
    private String lugar;
    private String direccion;
    private String estado;

    protected Servicio(Cliente cliente, LocalDateTime fechaHora, String lugar, String direccion) {
        setCliente(cliente);
        setFechaHora(fechaHora);
        setUbicacion(lugar, direccion);
        this.estado = Catalogos.SOLICITADO;
    }



    public String getCodigo() {
        return codigo;
    }


    public void setCodigo(String codigo) {
        validarFormatoCodigo(codigo);
        this.codigo = codigo;
    }


    public static void validarFormatoCodigo(String codigo) {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo).matches()) {
            throw new IllegalArgumentException("El código debe tener el formato MS-0001 a MS-9999.");
        }
    }



    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El servicio debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }


    public void setFechaHora(LocalDateTime fechaHora) {
        if (fechaHora == null) {
            throw new IllegalArgumentException("La fecha y hora del servicio son obligatorias.");
        }
        if (fechaHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("El domingo no se agenda: elija un día de lunes a sábado.");
        }
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.isBefore(HORA_APERTURA) || hora.isAfter(HORA_CIERRE)) {
            throw new IllegalArgumentException("La hora de inicio debe estar entre las 09:00 y las 20:00 horas.");
        }
        this.fechaHora = fechaHora;
    }


    public static void validarFechaNoPasada(LocalDateTime fechaHora) {
        if (fechaHora.toLocalDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha del servicio no puede ser anterior a hoy.");
        }
    }

    public String getLugar() {
        return lugar;
    }


    public String getDireccion() {
        return direccion;
    }


    public void setUbicacion(String lugar, String direccion) {
        if (lugar == null || !Catalogos.LUGARES.contains(lugar)) {
            throw new IllegalArgumentException("Debe seleccionar el lugar del servicio.");
        }
        if (lugar.equals(Catalogos.DOMICILIO)) {
            if (direccion == null || direccion.trim().length() < 5 || direccion.trim().length() > 100) {
                throw new IllegalArgumentException("La dirección del domicilio es obligatoria (entre 5 y 100 caracteres).");
            }
            this.direccion = direccion.trim();
        } else {
            this.direccion = null;
        }
        this.lugar = lugar;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !Catalogos.ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado indicado no es válido.");
        }
        this.estado = estado;
    }


    public void avanzarEstado() {
        String siguiente = Catalogos.siguienteEstado(estado);
        if (siguiente == null) {
            throw new IllegalStateException("El servicio " + codigo + " ya está en el último estado (Finalizado).");
        }
        this.estado = siguiente;
    }

    public abstract String getTipo();


    public abstract int calcularPrecio();


    public abstract int getCapacidadMaxima();
}
