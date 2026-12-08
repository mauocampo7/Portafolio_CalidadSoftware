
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

        // CAMINO FELIZ: registro correcto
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

        // CAMINO TRISTE: nombre vacío
        @Test
        public void rechazarRegistroConNombreVacio() {

                assertThrows(IllegalArgumentException.class, () -> servicio.registrarUsuario(
                                "",
                                "ana@correo.com",
                                "clave12345"));

                verify(daoUsuario, never()).guardar(any(Usuario.class));
        }

        // CAMINO TRISTE: correo inválido
        @Test
        public void rechazarRegistroConCorreoInvalido() {

                assertThrows(IllegalArgumentException.class, () -> servicio.registrarUsuario(
                                "Ana López",
                                "anacorreo.com",
                                "clave12345"));

                verify(daoUsuario, never()).guardar(any(Usuario.class));
        }

        // CAMINO TRISTE: contraseña demasiado corta
        @Test
        public void rechazarRegistroConPasswordCorta() {

                assertThrows(IllegalArgumentException.class, () -> servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "123"));

                verify(daoUsuario, never()).guardar(any(Usuario.class));
        }

        // CAMINO TRISTE: correo duplicado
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

        // CONSULTA: buscar usuario por ID existente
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

        // CONSULTA: buscar usuario por ID inexistente
        @Test
        public void consultarUsuarioInexistente() {

                // Act
                Usuario encontrado = servicio.consultarUsuario(999);

                // Assert
                assertNull(encontrado);
                verify(daoUsuario).buscarPorId(999);
        }

        // CONSULTA: lista vacía al inicio
        @Test
        public void obtenerUsuariosInicialmenteVacia() {

                // Act
                List<Usuario> usuarios = servicio.obtenerUsuarios();

                // Assert
                assertNotNull(usuarios);
                assertTrue(usuarios.isEmpty());
                verify(daoUsuario).listarTodos();
        }

        // CONSULTA: listar usuarios registrados en el HashMap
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

        // MODIFICACIÓN: actualizar usuario con datos válidos
        @Test
        public void modificarUsuarioConDatosValidos() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosNuevos = new Usuario(
                                "Ana María López",
                                "ana.maria@correo.com",
                                "nuevaClave12");
                datosNuevos.setId(registrado.getId());

                // Act
                Usuario actualizado = servicio.modificarUsuario(datosNuevos);

                // Assert
                assertNotNull(actualizado);
                assertEquals(registrado.getId(), actualizado.getId());
                verificarDatosAlmacenados(
                                registrado.getId(),
                                "Ana María López",
                                "ana.maria@correo.com",
                                "nuevaClave12");
                verify(daoUsuario).actualizar(datosNuevos);
        }

        // MODIFICACIÓN: actualizar conservando el mismo correo del usuario
        @Test
        public void modificarUsuarioConservandoMismoCorreo() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosNuevos = new Usuario(
                                "Ana Actualizada",
                                "ana@correo.com",
                                "otraClave99");
                datosNuevos.setId(registrado.getId());

                // Act
                Usuario actualizado = servicio.modificarUsuario(datosNuevos);

                // Assert
                assertNotNull(actualizado);
                verificarDatosAlmacenados(
                                registrado.getId(),
                                "Ana Actualizada",
                                "ana@correo.com",
                                "otraClave99");
                verify(daoUsuario).actualizar(datosNuevos);
        }

        // CAMINO TRISTE: modificar usuario con ID inexistente
        @Test
        public void rechazarModificacionConIdInexistente() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario inexistente = new Usuario(
                                "Luis Ruiz",
                                "luis@correo.com",
                                "clave67890");
                inexistente.setId(999);

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(inexistente));

                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                assertEquals(1, baseDeDatos.size());
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // CAMINO TRISTE: modificar con usuario nulo
        @Test
        public void rechazarModificacionConUsuarioNulo() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(null));

                verify(daoUsuario, never()).actualizar(any());
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // CAMINO TRISTE: modificar con nombre vacío
        @Test
        public void rechazarModificacionConNombreVacio() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosInvalidos = new Usuario(
                                "",
                                "ana.maria@correo.com",
                                "nuevaClave12");
                datosInvalidos.setId(original.getId());

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(datosInvalidos));

                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // CAMINO TRISTE: modificar con correo inválido
        @Test
        public void rechazarModificacionConCorreoInvalido() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosInvalidos = new Usuario(
                                "Ana María López",
                                "anacorreo.com",
                                "nuevaClave12");
                datosInvalidos.setId(original.getId());

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(datosInvalidos));

                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // CAMINO TRISTE: modificar con correo repetido de otro usuario
        @Test
        public void rechazarModificacionConCorreoRepetido() {

                // Arrange
                servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                Usuario segundo = servicio.registrarUsuario(
                                "Luis Ruiz",
                                "luis@correo.com",
                                "clave67890");

                Usuario datosInvalidos = new Usuario(
                                "Luis Actualizado",
                                "ana@correo.com",
                                "otraClave12");
                datosInvalidos.setId(segundo.getId());

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(datosInvalidos));

                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                verificarDatosAlmacenados(segundo.getId(), "Luis Ruiz", "luis@correo.com", "clave67890");
        }

        // CAMINO TRISTE: modificar con contraseña de 7 caracteres
        @Test
        public void rechazarModificacionConPasswordDe7Caracteres() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosInvalidos = new Usuario(
                                "Ana María López",
                                "ana.maria@correo.com",
                                "1234567");
                datosInvalidos.setId(original.getId());

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(datosInvalidos));

                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // CAMINO TRISTE: modificar con contraseña de 17 caracteres
        @Test
        public void rechazarModificacionConPasswordDe17Caracteres() {

                // Arrange
                Usuario original = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                Usuario datosInvalidos = new Usuario(
                                "Ana María López",
                                "ana.maria@correo.com",
                                "12345678901234567");
                datosInvalidos.setId(original.getId());

                // Act y Assert
                assertThrows(IllegalArgumentException.class, () -> servicio.modificarUsuario(datosInvalidos));

                verify(daoUsuario, never()).actualizar(any(Usuario.class));
                verificarDatosAlmacenados(original.getId(), "Ana López", "ana@correo.com", "clave12345");
        }

        // ELIMINACIÓN: eliminar usuario existente y comprobar conteo en el HashMap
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

        // ELIMINACIÓN: intentar eliminar un ID que no existe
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

        // ELIMINACIÓN: intentar eliminar el mismo usuario dos veces
        @Test
        public void eliminarUsuarioDosVecesDevuelveFalseEnSegundoIntento() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                // Act
                boolean primerIntento = servicio.eliminarUsuario(registrado.getId());
                boolean segundoIntento = servicio.eliminarUsuario(registrado.getId());

                // Assert
                assertTrue(primerIntento);
                assertFalse(segundoIntento);
                assertTrue(baseDeDatos.isEmpty());
                assertTrue(servicio.obtenerUsuarios().isEmpty());
                verify(daoUsuario, times(2)).eliminarPorId(registrado.getId());
        }

        // ELIMINACIÓN: intentar eliminar con ID cero o negativo
        @Test
        public void eliminarUsuarioConIdCeroONegativoDevuelveFalse() {

                // Arrange
                Usuario registrado = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");

                // Act
                boolean eliminadoConCero = servicio.eliminarUsuario(0);
                boolean eliminadoConNegativo = servicio.eliminarUsuario(-1);

                // Assert
                assertFalse(eliminadoConCero);
                assertFalse(eliminadoConNegativo);
                assertEquals(1, baseDeDatos.size());
                assertNotNull(servicio.consultarUsuario(registrado.getId()));
                verify(daoUsuario).eliminarPorId(0);
                verify(daoUsuario).eliminarPorId(-1);
        }

        // ELIMINACIÓN: registrar otro usuario con el mismo correo después de eliminar
        // el anterior
        @Test
        public void permitirRegistrarMismoCorreoDespuesDeEliminarUsuario() {

                // Arrange
                Usuario anterior = servicio.registrarUsuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                assertTrue(servicio.eliminarUsuario(anterior.getId()));

                // Act
                Usuario nuevo = servicio.registrarUsuario(
                                "Ana Nueva",
                                "ana@correo.com",
                                "otraClave12");

                // Assert
                assertNotNull(nuevo);
                assertNotEquals(anterior.getId(), nuevo.getId());
                assertEquals(1, baseDeDatos.size());
                verificarDatosAlmacenados(nuevo.getId(), "Ana Nueva", "ana@correo.com", "otraClave12");
        }

        private void verificarDatosAlmacenados(int id, String nombre, String email, String password) {
                Usuario usuarioAlmacenado = servicio.consultarUsuario(id);
                assertNotNull(usuarioAlmacenado);
                assertEquals(nombre, usuarioAlmacenado.getNombre());
                assertEquals(email, usuarioAlmacenado.getEmail());
                assertEquals(password, usuarioAlmacenado.getPassword());
        }
}
