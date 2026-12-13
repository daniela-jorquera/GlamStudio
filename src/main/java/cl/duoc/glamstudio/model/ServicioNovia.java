package cl.duoc.glamstudio.model;

import java.time.LocalDateTime;


public class ServicioNovia extends Servicio {

    public static final String TIPO = "Novia";
    private static final int PRECIO_BASE = 65000;
    private static final int RECARGO_PRUEBA = 15000;
    private static final int RECARGO_PESTANAS = 5000;
    private static final int DURACION_BASE = 120;
    private static final int DURACION_PRUEBA = 60;
    private static final int CAPACIDAD = 5;

    private boolean pruebaMaquillaje;
    private boolean pestanasPostizas;

    public ServicioNovia(Cliente cliente, LocalDateTime fechaHora, String lugar, String direccion,
                         boolean pruebaMaquillaje, boolean pestanasPostizas) {
        super(cliente, fechaHora, lugar, direccion);
        this.pruebaMaquillaje = pruebaMaquillaje;
        this.pestanasPostizas = pestanasPostizas;
    }

    public boolean isPruebaMaquillaje() {
        return pruebaMaquillaje;
    }

    public void setPruebaMaquillaje(boolean pruebaMaquillaje) {
        this.pruebaMaquillaje = pruebaMaquillaje;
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
        int precio = PRECIO_BASE;
        if (pruebaMaquillaje) {
            precio += RECARGO_PRUEBA;
        }
        if (pestanasPostizas) {
            precio += RECARGO_PESTANAS;
        }
        return precio;
    }

    @Override
    public int calcularDuracionMinutos() {
        int duracion = DURACION_BASE;
        if (pruebaMaquillaje) {
            duracion += DURACION_PRUEBA;
        }
        return duracion;
    }
}
