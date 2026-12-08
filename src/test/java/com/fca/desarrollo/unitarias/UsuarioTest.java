
package com.fca.desarrollo.unitarias;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class UsuarioTest {

    @Test
    public void probarRegistroDeDatosUsuario() {

        // Preparar
        Usuario usuario = new Usuario(
                "Carlos Pérez",
                "carlos@correo.com",
                "clave12345");

        // Comprobar
        assertEquals("Carlos Pérez", usuario.getNombre());
        assertEquals("carlos@correo.com", usuario.getEmail());
        assertEquals("clave12345", usuario.getPassword());
    }

    @Test
    public void probarModificacionDeDatosUsuario() {

        // Preparar
        Usuario usuario = new Usuario();

        // Ejecutar
        usuario.setId(10);
        usuario.setNombre("Ana López");
        usuario.setEmail("ana@correo.com");
        usuario.setPassword("nuevaClave123");

        // Comprobar
        assertEquals(10, usuario.getId());
        assertEquals("Ana López", usuario.getNombre());
        assertEquals("ana@correo.com", usuario.getEmail());
        assertEquals("nuevaClave123", usuario.getPassword());
    }
}
