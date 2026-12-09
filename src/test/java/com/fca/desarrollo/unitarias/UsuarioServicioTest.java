
package com.fca.desarrollo.unitarias;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.desarrollo.unitarias.unitcrud.servicio.UsuarioServicio;
import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
public class UsuarioServicioTest {

        @Mock
        private IDAOUsuario daoUsuario;

        private UsuarioServicio servicio;
        private Map<Integer, Usuario> baseDeDatos;
        private int siguienteId;

        @BeforeEach
        public void prepararPrueba() {
                baseDeDatos = new HashMap<>();
                siguienteId = 1;
                servicio = new UsuarioServicio(daoUsuario);
                configurarBaseDeDatosSimulada();
        }

        private void configurarBaseDeDatosSimulada() {
                lenient().when(daoUsuario.guardar(any(Usuario.class))).thenAnswer(invocation -> {
                        Usuario usuario = invocation.getArgument(0);
                        int id = siguienteId++;
                        usuario.setId(id);
                        baseDeDatos.put(id, usuario);
                        return id;
                });

                lenient().when(daoUsuario.buscarPorCorreo(anyString())).thenAnswer(invocation -> {
                        String email = invocation.getArgument(0);
                        for (Usuario usuario : baseDeDatos.values()) {
                                if (usuario.getEmail() != null && usuario.getEmail().equals(email)) {
                                        return usuario;
                                }
                        }
                        return null;
                });

                lenient().when(daoUsuario.listarTodos())
                                .thenAnswer(invocation -> new ArrayList<>(baseDeDatos.values()));

                lenient().when(daoUsuario.buscarPorId(anyInt())).thenAnswer(invocation -> {
                        int id = invocation.getArgument(0);
                        return baseDeDatos.get(id);
                });

                lenient().when(daoUsuario.actualizar(any(Usuario.class))).thenAnswer(invocation -> {
                        Usuario usuario = invocation.getArgument(0);
                        if (usuario == null || !baseDeDatos.containsKey(usuario.getId())) {
                                return null;
                        }
                        baseDeDatos.put(usuario.getId(), usuario);
                        return usuario;
                });

                lenient().when(daoUsuario.eliminarPorId(anyInt())).thenAnswer(invocation -> {
                        int id = invocation.getArgument(0);
                        return baseDeDatos.remove(id) != null;
                });
        }

        // 1. Crear un usuario - camino feliz
        @Test
        public void registrarUsuarioConDatosValidos() {

                // Arrange
                when(daoUsuario.buscarPorCorreo("ana@correo.com"))
                                .thenReturn(null);

                when(daoUsuario.guardar(any(Usuario.class)))
                                .thenReturn(1);

                // Act
                Usuario usuario = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                // Assert
                assertNotNull(usuario);
                assertEquals(1, usuario.getId());
                assertEquals("Ana López", usuario.getNombre());
                assertEquals("ana@correo.com", usuario.getEmail());

                verify(daoUsuario).guardar(any(Usuario.class));
        }

        // 2. Crear usuario con correo que ya existe - camino no feliz
        @Test
        public void rechazarRegistroConCorreoExistente() {

                // Arrange
                Usuario existente = new Usuario(
                                "Carlos Pérez",
                                "ana@correo.com",
                                "clave12345");

                when(daoUsuario.buscarPorCorreo("ana@correo.com"))
                                .thenReturn(existente);

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345"));

                verify(daoUsuario, never()).guardar(any(Usuario.class));
        }

        // 3. Borrar - camino feliz
        @Test
        public void eliminarUsuarioExistente() {

                // Arrange
                Usuario primero = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                Usuario segundo = servicio.registrarUsuario(
                                "Luis Ruiz",
                                "luis@correo.com",
                                "clave67890");
                assertEquals(2, baseDeDatos.size());

                // Act
                boolean eliminado = servicio.eliminarUsuario(primero.getId());

                // Assert
                assertTrue(eliminado);
                assertFalse(baseDeDatos.containsKey(primero.getId()));
                assertNull(servicio.consultarUsuario(primero.getId()));
                assertEquals(1, baseDeDatos.size());
                assertEquals(1, servicio.obtenerUsuarios().size());
                assertNotNull(servicio.consultarUsuario(segundo.getId()));
                verify(daoUsuario).eliminarPorId(primero.getId());
        }

        // 4. Borrar no feliz (no existe)
        @Test
        public void eliminarUsuarioInexistenteDevuelveFalse() {

                // Arrange
                Usuario existente = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                // Act
                boolean eliminado = servicio.eliminarUsuario(999);

                // Assert
                assertFalse(eliminado);
                assertEquals(1, baseDeDatos.size());
                assertEquals(1, servicio.obtenerUsuarios().size());
                assertNotNull(servicio.consultarUsuario(existente.getId()));
                verify(daoUsuario).eliminarPorId(999);
        }

        // 5. Actualizar password - camino feliz
        @Test
        public void actualizarPasswordConUsuarioExistente() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosConNuevaPassword = new Usuario(
                                registrado.getNombre(),
                                registrado.getEmail(),
                                "nuevaClave12");
                datosConNuevaPassword.setId(registrado.getId());

                // Act
                Usuario actualizado = servicio.modificarUsuario(datosConNuevaPassword);

                // Assert
                assertNotNull(actualizado);
                assertEquals(registrado.getId(), actualizado.getId());
                assertEquals("nuevaClave12", actualizado.getPassword());
                assertNotEquals("clave12345", actualizado.getPassword());
                verificarDatosAlmacenados(
                                registrado.getId(),
                                "Ana López",
                                "ana@correo.com",
                                "nuevaClave12");
                verify(daoUsuario).actualizar(datosConNuevaPassword);
        }

        // 6. Actualizar password no feliz (no existe)
        @Test
        public void rechazarActualizacionDePasswordCuandoUsuarioNoExiste() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario inexistente = new Usuario(
                                "Luis Ruiz",
                                "luis@correo.com",
                                "nuevaClave12");
                inexistente.setId(999);

                // Act y Assert
                IllegalArgumentException excepcion = assertThrows(
                                IllegalArgumentException.class,
                                () -> servicio.modificarUsuario(inexistente));

                assertEquals("El usuario no existe", excepcion.getMessage());
                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                assertEquals(1, baseDeDatos.size());
                assertNull(servicio.consultarUsuario(999));
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // 7. Buscar por email
        @Test
        public void buscarUsuarioPorEmail() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                clearInvocations(daoUsuario);

                // Act
                Usuario encontrado = servicio.buscarPorEmail("ana@correo.com");
                Usuario noEncontrado = servicio.buscarPorEmail("inexistente@correo.com");
                Usuario conCorreoVacio = servicio.buscarPorEmail("");

                // Assert
                assertNotNull(encontrado);
                assertEquals(registrado.getId(), encontrado.getId());
                assertEquals("Ana López", encontrado.getNombre());
                assertEquals("ana@correo.com", encontrado.getEmail());
                assertEquals("clave12345", encontrado.getPassword());

                assertNull(noEncontrado);
                assertNull(conCorreoVacio);

                verify(daoUsuario).buscarPorCorreo("ana@correo.com");
                verify(daoUsuario).buscarPorCorreo("inexistente@correo.com");
                verify(daoUsuario, never()).buscarPorCorreo("");
        }

        // 8. Buscar por id
        @Test
        public void consultarUsuarioExistente() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                // Act
                Usuario encontrado = servicio.consultarUsuario(registrado.getId());

                // Assert
                assertNotNull(encontrado);
                assertEquals(registrado.getId(), encontrado.getId());
                assertEquals("Ana López", encontrado.getNombre());
                assertEquals("ana@correo.com", encontrado.getEmail());
                verify(daoUsuario).buscarPorId(registrado.getId());
        }

        // 9. Buscar todos
        @Test
        public void obtenerUsuariosDevuelveUsuariosRegistrados() {

                // Arrange
                Usuario primero = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                Usuario segundo = servicio.registrarUsuario(
                                "Luis Ruiz",
                                "luis@correo.com",
                                "clave67890");

                // Act
                List<Usuario> usuarios = servicio.obtenerUsuarios();

                // Assert
                assertEquals(2, usuarios.size());
                assertTrue(usuarios.contains(primero));
                assertTrue(usuarios.contains(segundo));
                verify(daoUsuario).listarTodos();
        }

        private void verificarDatosAlmacenados(int id, String nombre, String email, String password) {
                Usuario usuarioAlmacenado = servicio.consultarUsuario(id);
                assertNotNull(usuarioAlmacenado);
                assertEquals(nombre, usuarioAlmacenado.getNombre());
                assertEquals(email, usuarioAlmacenado.getEmail());
                assertEquals(password, usuarioAlmacenado.getPassword());
        }
}
