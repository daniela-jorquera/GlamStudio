package cl.duoc.glamstudio.repository;

import cl.duoc.glamstudio.dao.ClienteDAO;
import cl.duoc.glamstudio.dao.PersistenciaException;
import cl.duoc.glamstudio.dao.ServicioDAO;
import cl.duoc.glamstudio.model.Cliente;
import cl.duoc.glamstudio.model.Catalogos;
import cl.duoc.glamstudio.model.Servicio;

import java.util.ArrayList;
import java.util.List;

// Centraliza las operaciones sobre clientes y servicios. Trabaja solo con las interfaces
// ClienteDAO y ServicioDAO (la implementación concreta se le entrega al crearlo) y aplica
// las reglas de negocio R2 (límite por cliente) y R3 (capacidad por tipo).
public class Repository {

    private static final int MAX_SERVICIOS_POR_CLIENTE = 5;
    private static final int MAX_NUMERO_CODIGO = 9999;

    private final ClienteDAO clienteDAO;
    private final ServicioDAO servicioDAO;
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Servicio> servicios = new ArrayList<>();

    public Repository(ClienteDAO clienteDAO, ServicioDAO servicioDAO) {
        this.clienteDAO = clienteDAO;
        this.servicioDAO = servicioDAO;
    }

    // Lee todos los clientes y servicios desde la base de datos.
    public void cargar() throws PersistenciaException {
        List<Cliente> clientesBD = clienteDAO.obtenerTodos();
        List<Servicio> serviciosBD = servicioDAO.obtenerTodos();
        clientes.clear();
        clientes.addAll(clientesBD);
        servicios.clear();
        servicios.addAll(serviciosBD);
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }

    public List<Servicio> listarServicios() {
        return new ArrayList<>(servicios);
    }

    // ------------------------------------------------------------ conteos (sobrecarga)

    // Devuelve la cantidad de servicios del cliente, contando todos los estados (R2).
    public int contar(Cliente cliente) {
        int total = 0;
        for (Servicio s : servicios) {
            if (s.getCliente().getId() == cliente.getId()) {
                total++;
            }
        }
        return total;
    }

    // Devuelve la cantidad de servicios del tipo indicado, sin contar los finalizados (R3).
    public int contar(String tipo) {
        int total = 0;
        for (Servicio s : servicios) {
            if (s.getTipo().equals(tipo) && !s.getEstado().equals(Catalogos.FINALIZADO)) {
                total++;
            }
        }
        return total;
    }

    // Devuelve la suma del precio calculado de todos los servicios (cada tipo calcula el suyo).
    public int calcularTotal() {
        int total = 0;
        for (Servicio s : servicios) {
            total += s.calcularPrecio();
        }
        return total;
    }

    // ------------------------------------------------------------ servicios

    // Registra un servicio nuevo: valida R2 y R3, genera el código correlativo,
    // registra al cliente si aún no existe y guarda el servicio.
    public void agregarServicio(Servicio servicio) throws ReglaNegocioException, PersistenciaException {
        Cliente cliente = servicio.getCliente();

        if (cliente.getId() != 0 && contar(cliente) >= MAX_SERVICIOS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente " + cliente.getNombreCompleto() + " ya tiene "
                    + MAX_SERVICIOS_POR_CLIENTE + " servicios asociados; no se pueden registrar más.");
        }
        if (contar(servicio.getTipo()) >= servicio.getCapacidadMaxima()) {
            throw new ReglaNegocioException("Se alcanzó la capacidad máxima de " + servicio.getCapacidadMaxima()
                    + " servicios de maquillaje " + servicio.getTipo().toLowerCase()
                    + " (sin contar los finalizados).");
        }

        int siguiente = servicioDAO.obtenerUltimoNumero() + 1;
        if (siguiente > MAX_NUMERO_CODIGO) {
            throw new ReglaNegocioException("Se agotaron los códigos disponibles (MS-9999).");
        }
        String codigo = String.format("MS-%04d", siguiente);
        servicio.setCodigo(codigo);
        if (existeCodigo(codigo)) {
            throw new ReglaNegocioException("El código " + codigo + " ya existe.");
        }

        if (cliente.getId() == 0) {
            clienteDAO.insertar(cliente);
            clientes.add(cliente);
        }
        servicioDAO.insertar(servicio);
        servicios.add(servicio);
    }

    // Guarda los cambios de un servicio existente (los finalizados no se pueden modificar).
    public void actualizarServicio(Servicio servicio) throws ReglaNegocioException, PersistenciaException {
        Servicio actual = buscarPorCodigo(servicio.getCodigo());
        if (actual == null) {
            throw new ReglaNegocioException("El servicio " + servicio.getCodigo() + " no existe.");
        }
        if (actual.getEstado().equals(Catalogos.FINALIZADO)) {
            throw new ReglaNegocioException("El servicio " + servicio.getCodigo()
                    + " está finalizado y no se puede modificar.");
        }
        servicioDAO.actualizar(servicio);
        String codigo = servicio.getCodigo();
        servicios.replaceAll(s -> s.getCodigo().equals(codigo) ? servicio : s);
    }

    public void eliminarServicio(Servicio servicio) throws PersistenciaException {
        servicioDAO.eliminar(servicio.getCodigo());
        String codigo = servicio.getCodigo();
        servicios.removeIf(s -> s.getCodigo().equals(codigo));
    }

    // Avanza el servicio una etapa (no se pueden saltar ni retroceder estados).
    public void avanzarEstado(Servicio servicio) throws ReglaNegocioException, PersistenciaException {
        String anterior = servicio.getEstado();
        try {
            servicio.avanzarEstado();
        } catch (IllegalStateException e) {
            throw new ReglaNegocioException(e.getMessage());
        }
        try {
            servicioDAO.actualizar(servicio);
        } catch (PersistenciaException e) {
            servicio.setEstado(anterior);
            throw e;
        }
    }

    // Valida el formato del código y consulta si ya existe en la base de datos.
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        Servicio.validarFormatoCodigo(codigo);
        return servicioDAO.existeCodigo(codigo);
    }

    // ------------------------------------------------------------ clientes

    // Elimina un cliente; se rechaza si tiene servicios asociados.
    public void eliminarCliente(Cliente cliente) throws ReglaNegocioException, PersistenciaException {
        int cantidad = contar(cliente);
        if (cantidad > 0) {
            throw new ReglaNegocioException("El cliente " + cliente.getNombreCompleto() + " tiene " + cantidad
                    + " servicio(s) asociado(s); no se puede eliminar.");
        }
        clienteDAO.eliminar(cliente.getId());
        int id = cliente.getId();
        clientes.removeIf(c -> c.getId() == id);
    }

    private Servicio buscarPorCodigo(String codigo) {
        for (Servicio s : servicios) {
            if (s.getCodigo().equals(codigo)) {
                return s;
            }
        }
        return null;
    }
}
