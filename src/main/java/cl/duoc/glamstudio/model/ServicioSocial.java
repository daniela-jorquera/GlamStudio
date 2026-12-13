package cl.duoc.glamstudio.model;

import java.time.LocalDateTime;



public class ServicioSocial extends Servicio {

    public static final String TIPO = "Social";
    private static final int PRECIO_BASE = 25000;
    private static final int RECARGO_PESTANAS = 5000;
    private static final int DURACION = 60;
    private static final int CAPACIDAD = 8;

    private String tipoEvento;
    private boolean pestanasPostizas;

    public ServicioSocial(Cliente cliente, LocalDateTime fechaHora, String lugar, String direccion,
                          String tipoEvento, boolean pestanasPostizas) {
        super(cliente, fechaHora, lugar, direccion);
        setTipoEvento(tipoEvento);
        this.pestanasPostizas = pestanasPostizas;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        if (tipoEvento == null || !Catalogos.EVENTOS.contains(tipoEvento)) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de evento.");
        }
        this.tipoEvento = tipoEvento;
    }

    public boolean isPestanasPostizas() {
        return pestanasPostizas;
    }

    public void setPestanasPostizas(boolean pestanasPostizas) {
        this.pestanasPostizas = pestanasPostizas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD;
    }

    @Override
    public int calcularPrecio() {
        int precio = PRECIO_BASE + Catalogos.recargoEvento(tipoEvento);
        if (pestanasPostizas) {
            precio += RECARGO_PESTANAS;
        }
        return precio;
    }

    @Override
    public int calcularDuracionMinutos() {
        return DURACION;
    }
}
