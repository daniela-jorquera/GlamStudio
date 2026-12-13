package cl.duoc.glamstudio.repository;

// Se lanza cuando una operación incumple una regla de negocio
// (límite por cliente, capacidad por tipo, estados, etc.).
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
