package com.fca.desarrollo.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;
import com.fca.desarrollo.unitarias.unitcrud.servicio.LoginService;

@ExtendWith(MockitoExtension.class)
public class LoginServiceTest {

        @Mock
        private IDAOUsuario daoUsuario;

        private LoginService loginService;

        @BeforeEach
        public void prepararPrueba() {
                loginService = new LoginService(daoUsuario);
        }

        // CAMINO FELIZ: inicio de sesión exitoso
        @Test
        public void loginExitosoConCredencialesCorrectas() {

                // Arrange
                Usuario registrado = new Usuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                when(daoUsuario.buscarPorCorreo("ana@correo.com"))
                                .thenReturn(registrado);

                // Act
                boolean resultado = loginService.login("ana@correo.com", "clave12345");

                // Assert
                assertTrue(resultado);
                verify(daoUsuario).buscarPorCorreo("ana@correo.com");
        }

        // CAMINO TRISTE: contraseña incorrecta
        @Test
        public void loginFallidoConPasswordIncorrecta() {

                // Arrange
                Usuario registrado = new Usuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                when(daoUsuario.buscarPorCorreo("ana@correo.com"))
                                .thenReturn(registrado);

                // Act
                boolean resultado = loginService.login("ana@correo.com", "claveEquivocada");

                // Assert
                assertFalse(resultado);
                verify(daoUsuario).buscarPorCorreo("ana@correo.com");
        }

        // CAMINO TRISTE: usuario inexistente
        @Test
        public void loginFallidoConUsuarioInexistente() {

                // Arrange
                when(daoUsuario.buscarPorCorreo("noexiste@correo.com"))
                                .thenReturn(null);

                // Act
                boolean resultado = loginService.login("noexiste@correo.com", "clave12345");

                // Assert
                assertFalse(resultado);
                verify(daoUsuario).buscarPorCorreo("noexiste@correo.com");
        }

        // CAMINO TRISTE: contraseña nula o vacía
        @Test
        public void loginFallidoConPasswordNulaOVacia() {

                // Act
                boolean conNula = loginService.login("ana@correo.com", null);
                boolean conVacia = loginService.login("ana@correo.com", "");
                boolean conEspacios = loginService.login("ana@correo.com", "   ");

                // Assert
                assertFalse(conNula);
                assertFalse(conVacia);
                assertFalse(conEspacios);
                verify(daoUsuario, never()).buscarPorCorreo(any());
        }

        // VERIFICACIÓN DAO: comprobar que solo consulta buscarPorCorreo una vez
        @Test
        public void verificarLlamadasAlDaoDuranteLogin() {

                // Arrange
                Usuario registrado = new Usuario(
                                "Ana López",
                                "ana@correo.com",
                                "clave12345");
                when(daoUsuario.buscarPorCorreo("ana@correo.com"))
                                .thenReturn(registrado);

                // Act
                loginService.login("ana@correo.com", "clave12345");

                // Assert
                verify(daoUsuario, times(1)).buscarPorCorreo("ana@correo.com");
                verifyNoMoreInteractions(daoUsuario);
        }
}
