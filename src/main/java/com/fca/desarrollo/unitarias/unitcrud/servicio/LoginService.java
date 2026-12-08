package com.fca.desarrollo.unitarias.unitcrud.servicio;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class LoginService {

    private final IDAOUsuario daoUsuario;

    public LoginService(IDAOUsuario daoUsuario) {
        this.daoUsuario = daoUsuario;
    }

    public boolean login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }

        Usuario usuario = daoUsuario.buscarPorCorreo(email);
        if (usuario == null || usuario.getPassword() == null) {
            return false;
        }

        return usuario.getPassword().equals(password);
    }
}
