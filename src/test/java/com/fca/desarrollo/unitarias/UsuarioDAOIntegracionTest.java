
package com.fca.desarrollo.unitarias;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.fca.desarrollo.unitarias.unitcrud.dao.UsuarioDAO;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class UsuarioDAOIntegracionTest {

    @Test
    void probarRegistroYBusquedaPorCorreo() {

        UsuarioDAO dao = new UsuarioDAO();

        String correo = "integracion_" + UUID.randomUUID() + "@correo.com";

        Usuario usuario = new Usuario(
                "Usuario Integracion",
                correo,
                "Password123");

        try {
            // Registrar usuario en MySQL
            int id = dao.guardar(usuario);

            assertTrue(id > 0, "El usuario debe registrarse correctamente");

            // Buscar el usuario por correo
            Usuario encontrado = dao.buscarPorCorreo(correo);

            assertNotNull(encontrado, "El usuario debe encontrarse en MySQL");
            assertEquals(id, encontrado.getId());
            assertEquals(correo, encontrado.getEmail());

        } finally {
            // Eliminar el registro de prueba
            if (usuario.getId() > 0) {
                dao.eliminarPorId(usuario.getId());
            }
        }
    }

    @Test
    void probarBusquedaPorId() {

        UsuarioDAO dao = new UsuarioDAO();

        String correo = "integracion_" + UUID.randomUUID() + "@correo.com";

        Usuario usuario = new Usuario(
                "Usuario Busqueda ID",
                correo,
                "Password123");

        try {
            // Registrar usuario en MySQL
            int id = dao.guardar(usuario);

            assertTrue(id > 0, "El usuario debe registrarse correctamente");

            // Buscar el usuario por su ID
            Usuario encontrado = dao.buscarPorId(id);

            assertNotNull(encontrado, "El usuario debe encontrarse por ID");
            assertEquals(id, encontrado.getId());
            assertEquals("Usuario Busqueda ID", encontrado.getNombre());
            assertEquals(correo, encontrado.getEmail());

        } finally {
            // Eliminar el registro de prueba
            if (usuario.getId() > 0) {
                dao.eliminarPorId(usuario.getId());
            }
        }
    }

    @Test
    void probarListarTodos() {

        UsuarioDAO dao = new UsuarioDAO();

        String correo = "integracion_" + UUID.randomUUID() + "@correo.com";

        Usuario usuario = new Usuario(
                "Usuario Listado",
                correo,
                "Password123");

        try {
            // Registrar usuario en MySQL
            int id = dao.guardar(usuario);

            assertTrue(id > 0, "El usuario debe registrarse correctamente");

            // Obtener todos los usuarios de MySQL
            List<Usuario> usuarios = dao.listarTodos();

            assertNotNull(usuarios, "La lista de usuarios no debe ser nula");
            assertFalse(usuarios.isEmpty(), "La lista debe contener usuarios");

            // Comprobar que el usuario registrado aparece en la lista
            assertTrue(
                    usuarios.stream().anyMatch(u -> u.getId() == id),
                    "El usuario registrado debe aparecer en la lista");

        } finally {
            // Eliminar el registro de prueba
            if (usuario.getId() > 0) {
                dao.eliminarPorId(usuario.getId());
            }
        }
    }
}
