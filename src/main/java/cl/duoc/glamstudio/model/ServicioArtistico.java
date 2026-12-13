package cl.duoc.glamstudio.model;

import java.time.LocalDateTime;


public class ServicioArtistico extends Servicio {

    public static final String TIPO = "Artístico";
    private static final int PRECIO_BASE = 40000;
    private static final int PRECIO_POR_NIVEL = 8000;
    private static final int RECARGO_ACCESORIOS = 10000;
    private static final int DURACION_BASE = 90;
    private static final int DURACION_POR_NIVEL = 15;
    private static final int CAPACIDAD = 6;

    private int nivelComplejidad;
    private boolean accesoriosEspeciales;

    public ServicioArtistico(Cliente cliente, LocalDateTime fechaHora, String lugar, String direccion,
                             int nivelComplejidad, boolean accesoriosEspeciales) {
        super(cliente, fechaHora, lugar, direccion);
        setNivelComplejidad(nivelComplejidad);
        this.accesoriosEspeciales = accesoriosEspeciales;
    }

    public int getNivelComplejidad() {
        return nivelComplejidad;
    }

    public void setNivelComplejidad(int nivelComplejidad) {
        if (nivelComplejidad < 1 || nivelComplejidad > 3) {
            throw new IllegalArgumentException("El nivel de complejidad debe estar entre 1 y 3.");
        }
        this.nivelComplejidad = nivelComplejidad;
    }

    public boolean isAccesoriosEspeciales() {
        return accesoriosEspeciales;
    }

    public void setAccesoriosEspeciales(boolean accesoriosEspeciales) {
        this.accesoriosEspeciales = accesoriosEspeciales;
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
        int precio = PRECIO_BASE + PRECIO_POR_NIVEL * nivelComplejidad;
        if (accesoriosEspeciales) {
            precio += RECARGO_ACCESORIOS;
        }
        return precio;
    }

    @Override
    public int calcularDuracionMinutos() {
        return DURACION_BASE + DURACION_POR_NIVEL * nivelComplejidad;
    }
}
