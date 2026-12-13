package cl.duoc.glamstudio.dao;

import cl.duoc.glamstudio.conexion.ConexionBD;
import cl.duoc.glamstudio.model.Cliente;
import cl.duoc.glamstudio.model.Servicio;
import cl.duoc.glamstudio.model.ServicioArtistico;
import cl.duoc.glamstudio.model.ServicioNovia;
import cl.duoc.glamstudio.model.ServicioSocial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class MySqlServicioDAO implements ServicioDAO {

    private static final int TIPO_SOCIAL = 1;
    private static final int TIPO_NOVIA = 2;
    private static final int TIPO_ARTISTICO = 3;

    @Override
    public List<Servicio> obtenerTodos() throws PersistenciaException {
        List<Servicio> servicios = new ArrayList<>();
        String sql = "SELECT s.codigo, s.id_tipo, s.fecha_hora, s.lugar, s.direccion, s.estado, "
                + "s.tipo_evento, s.pestanas_postizas, s.prueba_maquillaje, s.nivel_complejidad, "
                + "s.accesorios_especiales, c.codigo_cliente, c.nombre_completo, c.telefono, c.correo "
                + "FROM servicio s INNER JOIN cliente c ON c.codigo_cliente = s.codigo_cliente "
                + "ORDER BY s.codigo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                servicios.add(mapear(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar los servicios: " + e.getMessage(), e);
        }
        return servicios;
    }

    @Override
    public void insertar(Servicio servicio) throws PersistenciaException {
        String sqlServicio = "INSERT INTO servicio (codigo, id_tipo, codigo_cliente, fecha_hora, lugar, direccion, "
                + "estado, tipo_evento, pestanas_postizas, prueba_maquillaje, nivel_complejidad, accesorios_especiales) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlControl = "UPDATE control_codigo SET ultimo_numero = ? WHERE id = 1";

        // El servicio y el contador de códigos se guardan juntos (una sola transacción).
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sqlServicio)) {
                ps.setString(1, servicio.getCodigo());
                ps.setInt(2, obtenerIdTipo(servicio));
                ps.setInt(3, servicio.getCliente().getId());
                asignarDatosEditables(ps, servicio, 4);
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo registrar el servicio " + servicio.getCodigo() + ".");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlControl)) {
                ps.setInt(1, Integer.parseInt(servicio.getCodigo().substring(3)));
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo actualizar el contador de códigos.");
                }
            }
            con.commit();
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("No se pudo registrar el servicio: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            deshacer(con);
            throw e;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public void actualizar(Servicio servicio) throws PersistenciaException {
        // No se modifican codigo, id_tipo ni codigo_cliente.
        String sql = "UPDATE servicio SET fecha_hora = ?, lugar = ?, direccion = ?, estado = ?, tipo_evento = ?, "
                + "pestanas_postizas = ?, prueba_maquillaje = ?, nivel_complejidad = ?, accesorios_especiales = ? "
                + "WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            asignarDatosEditables(ps, servicio, 1);
            ps.setString(10, servicio.getCodigo());

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se actualizó ningún servicio con el código " + servicio.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM servicio WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se eliminó ningún servicio con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public int obtenerUltimoNumero() throws PersistenciaException {
        String sql = "SELECT ultimo_numero FROM control_codigo WHERE id = 1";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("ultimo_numero");
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el último código asignado: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM servicio WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código: " + e.getMessage(), e);
        }
    }



    private int obtenerIdTipo(Servicio servicio) {
        if (servicio instanceof ServicioSocial) {
            return TIPO_SOCIAL;
        }
        if (servicio instanceof ServicioNovia) {
            return TIPO_NOVIA;
        }
        return TIPO_ARTISTICO;
    }


    private String normalizarLugar(String lugar) {
        if (lugar != null && lugar.trim().equalsIgnoreCase("Domicilio del cliente")) {
            return "Domicilio del cliente";
        }
        return "En Glam Studio";
    }

    private void asignarDatosEditables(PreparedStatement ps, Servicio s, int i) throws SQLException {
        String lugarExacto = normalizarLugar(s.getLugar());

        ps.setTimestamp(i, Timestamp.valueOf(s.getFechaHora()));
        ps.setString(i + 1, lugarExacto);

        // Si es 'En Glam Studio', fuerza NULL en SQL aunque el TextField venga como ""
        if ("Domicilio del cliente".equals(lugarExacto) && s.getDireccion() != null && !s.getDireccion().isBlank()) {
            ps.setString(i + 2, s.getDireccion().trim());
        } else {
            ps.setNull(i + 2, Types.VARCHAR);
        }

        ps.setString(i + 3, s.getEstado() != null ? s.getEstado().trim() : "Solicitado");
        if (s instanceof ServicioSocial social) {
            ps.setString(i + 4, social.getTipoEvento());
            ps.setBoolean(i + 5, social.isPestanasPostizas());
            ps.setNull(i + 6, Types.BOOLEAN);
            ps.setNull(i + 7, Types.INTEGER);
            ps.setNull(i + 8, Types.BOOLEAN);
        } else if (s instanceof ServicioNovia novia) {
            ps.setNull(i + 4, Types.VARCHAR);
            ps.setBoolean(i + 5, novia.isPestanasPostizas());
            ps.setBoolean(i + 6, novia.isPruebaMaquillaje());
            ps.setNull(i + 7, Types.INTEGER);
            ps.setNull(i + 8, Types.BOOLEAN);
        } else {
            ServicioArtistico artistico = (ServicioArtistico) s;
            ps.setNull(i + 4, Types.VARCHAR);
            ps.setNull(i + 5, Types.BOOLEAN);
            ps.setNull(i + 6, Types.BOOLEAN);
            ps.setInt(i + 7, artistico.getNivelComplejidad());
            ps.setBoolean(i + 8, artistico.isAccesoriosEspeciales());
        }
    }


    private Servicio mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo"));
        cliente.setId(rs.getInt("codigo_cliente"));

        LocalDateTime fechaHora = rs.getTimestamp("fecha_hora").toLocalDateTime();
        String lugar = rs.getString("lugar");
        String direccion = rs.getString("direccion");

        Servicio servicio = switch (rs.getInt("id_tipo")) {
            case TIPO_SOCIAL -> new ServicioSocial(cliente, fechaHora, lugar, direccion,
                    rs.getString("tipo_evento"),
                    rs.getBoolean("pestanas_postizas"));
            case TIPO_NOVIA -> new ServicioNovia(cliente, fechaHora, lugar, direccion,
                    rs.getBoolean("prueba_maquillaje"),
                    rs.getBoolean("pestanas_postizas"));
            default -> new ServicioArtistico(cliente, fechaHora, lugar, direccion,
                    rs.getInt("nivel_complejidad"),
                    rs.getBoolean("accesorios_especiales"));
        };
        servicio.setCodigo(rs.getString("codigo"));
        servicio.setEstado(rs.getString("estado"));
        return servicio;
    }

    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
            }
        }
    }
}
