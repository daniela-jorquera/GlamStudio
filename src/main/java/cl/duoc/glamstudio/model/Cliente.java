package cl.duoc.glamstudio.model;

import java.util.regex.Pattern;


public class Cliente {

    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{9}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");

    private int id;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String nombreCompleto, String telefono, String correo) {
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El código de cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !PATRON_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido (ej: nombre@correo.cl).");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + telefono + ")";
    }
}
