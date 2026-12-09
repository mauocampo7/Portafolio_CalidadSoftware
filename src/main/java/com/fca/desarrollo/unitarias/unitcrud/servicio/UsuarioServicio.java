
package com.fca.desarrollo.unitarias.unitcrud.servicio;

import java.util.List;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class UsuarioServicio {

    private final IDAOUsuario daoUsuario;

    public UsuarioServicio(IDAOUsuario daoUsuario) {
        this.daoUsuario = daoUsuario;
    }

    public Usuario registrarUsuario(String nombre, String email, String password) {

        validarDatosUsuario(nombre, email, password);

        if (daoUsuario.buscarPorCorreo(email) != null) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario(nombre, email, password);

        int id = daoUsuario.guardar(usuario);
        usuario.setId(id);

        return usuario;
    }

    public List<Usuario> obtenerUsuarios() {
        return daoUsuario.listarTodos();
    }

    public Usuario consultarUsuario(int id) {
        return daoUsuario.buscarPorId(id);
    }

    public Usuario buscarPorEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return daoUsuario.buscarPorCorreo(email);
    }

    public Usuario modificarUsuario(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }

        validarDatosUsuario(usuario.getNombre(), usuario.getEmail(), usuario.getPassword());

        if (usuario.getId() <= 0 || daoUsuario.buscarPorId(usuario.getId()) == null) {
            throw new IllegalArgumentException("El usuario no existe");
        }

        Usuario usuarioConMismoCorreo = daoUsuario.buscarPorCorreo(usuario.getEmail());
        if (usuarioConMismoCorreo != null && usuarioConMismoCorreo.getId() != usuario.getId()) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        return daoUsuario.actualizar(usuario);
    }

    public boolean eliminarUsuario(int id) {
        return daoUsuario.eliminarPorId(id);
    }

    private void validarDatosUsuario(String nombre, String email, String password) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("El correo no es válido");
        }

        if (password == null || password.length() < 8 || password.length() > 16) {
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 16 caracteres");
        }
    }
}
