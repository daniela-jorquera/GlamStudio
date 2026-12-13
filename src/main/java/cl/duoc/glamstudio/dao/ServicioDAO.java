package cl.duoc.glamstudio.dao;

import cl.duoc.glamstudio.model.Servicio;

import java.util.List;


public interface ServicioDAO {


    List<Servicio> obtenerTodos() throws PersistenciaException;


    void insertar(Servicio servicio) throws PersistenciaException;


    void actualizar(Servicio servicio) throws PersistenciaException;


    void eliminar(String codigo) throws PersistenciaException;


    int obtenerUltimoNumero() throws PersistenciaException;


    boolean existeCodigo(String codigo) throws PersistenciaException;
}
