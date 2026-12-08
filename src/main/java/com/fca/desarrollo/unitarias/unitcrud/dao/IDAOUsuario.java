package com.fca.desarrollo.unitarias.unitcrud.dao;

import java.util.List;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public interface IDAOUsuario {

    Usuario buscarPorCorreo(String email);

    int guardar(Usuario usuario);

    List<Usuario> listarTodos();

    Usuario buscarPorId(int id);

    Usuario actualizar(Usuario usuario);

    boolean eliminarPorId(int id);
}