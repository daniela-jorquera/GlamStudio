package cl.duoc.glamstudio.model;

import java.util.List;


public class Catalogos {



    public static final String SOLICITADO = "Solicitado";
    public static final String CONFIRMADO = "Confirmado";
    public static final String AGENDADO = "Agendado";
    public static final String REALIZADO = "Realizado";
    public static final String FINALIZADO = "Finalizado";

    public static final List<String> ESTADOS =
            List.of(SOLICITADO, CONFIRMADO, AGENDADO, REALIZADO, FINALIZADO);


    public static final String EN_STUDIO = "En Glam Studio";
    public static final String DOMICILIO = "Domicilio del cliente";

    public static final List<String> LUGARES = List.of(EN_STUDIO, DOMICILIO);



    public static final String CUMPLEANOS = "Cumpleaños";
    public static final String FIESTA = "Fiesta";
    public static final String GRADUACION = "Graduación";

    public static final List<String> EVENTOS = List.of(CUMPLEANOS, FIESTA, GRADUACION);


    private Catalogos() {
    }


    public static String siguienteEstado(String estado) {
        int posicion = ESTADOS.indexOf(estado);
        if (posicion >= 0 && posicion < ESTADOS.size() - 1) {
            return ESTADOS.get(posicion + 1);
        }
        return null;
    }


    public static int recargoEvento(String evento) {
        if (FIESTA.equals(evento)) {
            return 5000;
        }
        if (GRADUACION.equals(evento)) {
            return 10000;
        }
        return 0;
    }
}
