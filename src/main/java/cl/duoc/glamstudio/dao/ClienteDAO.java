package cl.duoc.glamstudio.dao;

import cl.duoc.glamstudio.model.Cliente;

import java.util.List;



public interface ClienteDAO {


    List<Cliente> obtenerTodos() throws PersistenciaException;


    void insertar(Cliente cliente) throws PersistenciaException;


    void eliminar(int id) throws PersistenciaException;
}
