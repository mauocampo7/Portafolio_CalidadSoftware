package com.fca.desarrollo.unitarias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Pruebas funcionales con Selenium 4.54.0 (Chrome) para las operaciones CRUD de
 * usuarios
 * en https://mern-crud-mpfr.onrender.com/.
 */
public class MernCrudUsuarioIT {

    private static final String URL_APLICACION = "https://mern-crud-mpfr.onrender.com/";
    private static final Duration TIMEOUT = Duration.ofSeconds(60);

    private static final By BOTON_ADD_NEW = By.xpath("//button[normalize-space()='Add New']");
    private static final By TABLA_FILAS = By.cssSelector("table.ui.single.line.table tbody tr");
    private static final By MODAL_ACTIVO = By.cssSelector(".ui.modal.visible.active");
    private static final By MODAL_HEADER = By.cssSelector(".ui.modal.visible.active .header");
    private static final By DIMMER_MODAL = By.cssSelector(".ui.modals.dimmer");
    private static final By ICONO_CERRAR_MODAL = By.cssSelector(".ui.modal.visible.active i.close.icon");
    private static final By INPUT_NAME = By.name("name");
    private static final By INPUT_EMAIL = By.name("email");
    private static final By INPUT_AGE = By.name("age");
    private static final By DROPDOWN_GENDER = By.cssSelector(".ui.modal.visible.active .ui.selection.dropdown");
    private static final By BOTON_ADD_MODAL = By
            .xpath("//div[contains(@class,'modal') and contains(@class,'visible')]//button[normalize-space()='Add']");
    private static final By BOTON_SAVE_MODAL = By
            .xpath("//div[contains(@class,'modal') and contains(@class,'visible')]//button[normalize-space()='Save']");
    private static final By FORM_EXITO = By.cssSelector(".ui.modal.visible.active form.ui.form.success");
    private static final By MENSAJE_EXITO = By.cssSelector(".ui.modal.visible.active .ui.green.success.message");
    private static final By MENSAJE_EXITO_TEXTO = By
            .cssSelector(".ui.modal.visible.active .ui.green.success.message p");
    private static final By FORM_ADVERTENCIA = By.cssSelector(".ui.modal.visible.active form.ui.form.warning");
    private static final By MENSAJE_ADVERTENCIA = By.cssSelector(".ui.modal.visible.active .ui.yellow.warning.message");
    private static final By MENSAJE_ADVERTENCIA_TEXTO = By
            .cssSelector(".ui.modal.visible.active .ui.yellow.warning.message p");
    private static final By BOTON_CONFIRMAR_ELIMINAR = By.cssSelector(".ui.modal.visible.active button.ui.red.button");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void configurarNavegador() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(TIMEOUT);
        wait = new WebDriverWait(driver, TIMEOUT);

        driver.get(URL_APLICACION);
        wait.until(ExpectedConditions.elementToBeClickable(BOTON_ADD_NEW));
    }

    @AfterEach
    void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void crearUsuarioCaminoFeliz() {
        String sufijo = generarSufijo();
        // La API aplica formato Title Case a cada palabra del nombre; usar solo dígitos
        // evita alteración.
        String nombre = "Usuario Selenium " + generarSufijoNumerico();
        String email = "selenium_" + sufijo + "@correo.com";
        String edad = "26";

        try {
            WebElement mensajeExito = registrarUsuarioYEsperarConfirmacion(nombre, email, edad, "Male");

            assertEquals("Nice one!", mensajeExito.findElement(By.cssSelector(".header")).getText());
            assertEquals("Successfully added!", mensajeExito.findElement(By.tagName("p")).getText());
            assertFalse(driver.findElement(MENSAJE_ADVERTENCIA).isDisplayed());

            cerrarModalSiEstaAbierto();

            WebElement filaCreada = esperarFilaPorCorreo(email);
            verificarCeldasFila(filaCreada, nombre, email, edad, "m");
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void crearUsuarioConCorreoRepetidoMuestraError() {
        String emailRepetido = "repetido_" + generarSufijo() + "@correo.com";

        try {
            // Se registra primero un usuario base para garantizar un correo existente
            // aislado.
            registrarUsuarioYEsperarConfirmacion(
                    "Usuario Base " + generarSufijoNumerico(), emailRepetido, "28", "Female");
            cerrarModalSiEstaAbierto();
            esperarFilaPorCorreo(emailRepetido);

            abrirModalAgregarUsuario();
            llenarFormularioUsuario("Usuario Duplicado", emailRepetido, "31", "Male");
            enviarFormulario(BOTON_ADD_MODAL);

            WebElement mensajeAdvertencia = esperarMensajeAdvertencia("That email is already taken.");

            assertEquals("Woah!", mensajeAdvertencia.findElement(By.cssSelector(".header")).getText());
            assertEquals("That email is already taken.", mensajeAdvertencia.findElement(By.tagName("p")).getText());
            assertFalse(driver.findElement(MENSAJE_EXITO).isDisplayed());

            cerrarModalSiEstaAbierto();

            List<WebElement> filasConMismoCorreo = driver.findElements(locatorFilaPorCorreo(emailRepetido));
            assertEquals(1, filasConMismoCorreo.size(),
                    "No debe registrarse un segundo usuario con el mismo correo");
        } finally {
            eliminarUsuarioSiExiste(emailRepetido);
        }
    }

    @Test
    void actualizarUsuarioCorrectamente() {
        String sufijoOriginal = generarSufijo();
        String sufijoActualizado = generarSufijo();
        String emailOriginal = "actualizar_orig_" + sufijoOriginal + "@correo.com";
        String emailActualizado = "actualizar_nuevo_" + sufijoActualizado + "@correo.com";
        String nombreActualizado = "Usuario Actualizado " + generarSufijoNumerico();

        try {
            registrarUsuarioYEsperarConfirmacion(
                    "Usuario Original " + generarSufijoNumerico(), emailOriginal, "25", "Male");
            cerrarModalSiEstaAbierto();
            esperarFilaPorCorreo(emailOriginal);

            abrirModalEditarUsuario(emailOriginal);
            llenarFormularioUsuario(nombreActualizado, emailActualizado, "33", "Female");
            enviarFormulario(BOTON_SAVE_MODAL);

            WebElement mensajeExito = esperarMensajeExito("Successfully updated!");
            assertEquals("Nice one!", mensajeExito.findElement(By.cssSelector(".header")).getText());
            assertEquals("Successfully updated!", mensajeExito.findElement(By.tagName("p")).getText());
            assertFalse(driver.findElement(MENSAJE_ADVERTENCIA).isDisplayed());

            cerrarModalSiEstaAbierto();

            wait.until(ExpectedConditions.numberOfElementsToBe(locatorFilaPorCorreo(emailOriginal), 0));
            WebElement filaActualizada = esperarFilaPorCorreo(emailActualizado);
            verificarCeldasFila(filaActualizada, nombreActualizado, emailActualizado, "33", "f");
        } finally {
            eliminarUsuarioSiExiste(emailActualizado);
            eliminarUsuarioSiExiste(emailOriginal);
        }
    }

    @Test
    void actualizarUsuarioConCorreoInvalidoMuestraError() {
        String nombreOriginal = "Usuario Invalido " + generarSufijoNumerico();
        String emailOriginal = "editar_invalido_" + generarSufijo() + "@correo.com";
        String correoInvalido = "correo@invalido";

        try {
            registrarUsuarioYEsperarConfirmacion(nombreOriginal, emailOriginal, "29", "Male");
            cerrarModalSiEstaAbierto();
            esperarFilaPorCorreo(emailOriginal);

            abrirModalEditarUsuario(emailOriginal);
            llenarFormularioUsuario(nombreOriginal, correoInvalido, "29", "Male");
            enviarFormulario(BOTON_SAVE_MODAL);

            WebElement mensajeAdvertencia = esperarMensajeAdvertencia("Email must be valid.");
            assertEquals("Woah!", mensajeAdvertencia.findElement(By.cssSelector(".header")).getText());
            assertEquals("Email must be valid.", mensajeAdvertencia.findElement(By.tagName("p")).getText());
            assertFalse(driver.findElement(MENSAJE_EXITO).isDisplayed());

            cerrarModalSiEstaAbierto();

            assertTrue(driver.findElements(locatorFilaPorCorreo(correoInvalido)).isEmpty(),
                    "No debe guardarse el correo inválido");
            WebElement filaOriginal = esperarFilaPorCorreo(emailOriginal);
            verificarCeldasFila(filaOriginal, nombreOriginal, emailOriginal, "29", "m");
        } finally {
            eliminarUsuarioSiExiste(emailOriginal);
        }
    }

    @Test
    void borrarUsuarioCorrectamente() {
        String nombre = "Usuario Borrar " + generarSufijoNumerico();
        String email = "borrar_" + generarSufijo() + "@correo.com";

        try {
            registrarUsuarioYEsperarConfirmacion(nombre, email, "24", "Female");
            cerrarModalSiEstaAbierto();
            esperarFilaPorCorreo(email);

            WebElement botonEliminar = wait.until(ExpectedConditions.elementToBeClickable(
                    locatorBotonFila(email, "Delete")));
            botonEliminar.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
            assertEquals("Delete User", driver.findElement(MODAL_HEADER).getText());
            wait.until(ExpectedConditions.elementToBeClickable(BOTON_CONFIRMAR_ELIMINAR)).click();
            esperarCierreDeModal();
            wait.until(ExpectedConditions.numberOfElementsToBe(locatorFilaPorCorreo(email), 0));

            driver.navigate().refresh();
            wait.until(ExpectedConditions.elementToBeClickable(BOTON_ADD_NEW));
            assertTrue(driver.findElements(locatorFilaPorCorreo(email)).isEmpty(),
                    "El usuario eliminado no debe permanecer en la tabla después de recargar");
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    @Test
    void buscarUsuarioEnLaTabla() {
        String sufijo = generarSufijo();
        String nombre = "Usuario Buscar " + generarSufijoNumerico();
        String email = "buscar_" + sufijo + "@correo.com";
        String emailInexistente = "inexistente_" + sufijo + "@correo.com";

        try {
            registrarUsuarioYEsperarConfirmacion(nombre, email, "30", "Male");
            cerrarModalSiEstaAbierto();
            esperarFilaPorCorreo(email);

            Optional<WebElement> filaEncontrada = buscarFilaEnTablaPorCorreo(email);
            assertTrue(filaEncontrada.isPresent(), "El usuario registrado debe encontrarse en la tabla");
            verificarCeldasFila(filaEncontrada.get(), nombre, email, "30", "m");
            assertTrue(filaEncontrada.get().findElement(By.xpath(".//button[normalize-space()='Edit']")).isDisplayed());
            assertTrue(
                    filaEncontrada.get().findElement(By.xpath(".//button[normalize-space()='Delete']")).isDisplayed());

            assertTrue(buscarFilaEnTablaPorCorreo(emailInexistente).isEmpty(),
                    "Un correo no registrado no debe aparecer en la tabla");
        } finally {
            eliminarUsuarioSiExiste(email);
        }
    }

    private WebElement registrarUsuarioYEsperarConfirmacion(
            String nombre, String email, String edad, String genero) {
        abrirModalAgregarUsuario();
        llenarFormularioUsuario(nombre, email, edad, genero);
        enviarFormulario(BOTON_ADD_MODAL);
        return esperarMensajeExito("Successfully added!");
    }

    private void abrirModalAgregarUsuario() {
        wait.until(ExpectedConditions.elementToBeClickable(BOTON_ADD_NEW)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
    }

    private void abrirModalEditarUsuario(String email) {
        wait.until(ExpectedConditions.elementToBeClickable(locatorBotonFila(email, "Edit"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
        assertEquals("Edit User", driver.findElement(MODAL_HEADER).getText());
        // Espera a que el modal cargue los datos actuales del usuario vía API antes de
        // editar.
        wait.until(ExpectedConditions.attributeToBe(INPUT_EMAIL, "value", email));
    }

    private void llenarFormularioUsuario(String nombre, String email, String edad, String genero) {
        WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));

        reemplazarTexto(modal.findElement(INPUT_NAME), nombre);
        reemplazarTexto(modal.findElement(INPUT_EMAIL), email);
        reemplazarTexto(modal.findElement(INPUT_AGE), edad);

        WebElement dropdown = modal.findElement(DROPDOWN_GENDER);
        dropdown.click();
        WebElement opcionGenero = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath(
                        "//div[contains(@class,'modal') and contains(@class,'visible')]//div[@role='option'][normalize-space()='"
                                + genero + "']")));
        opcionGenero.click();
    }

    private void reemplazarTexto(WebElement campo, String texto) {
        campo.click();
        campo.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        campo.sendKeys(Keys.BACK_SPACE);
        if (!campo.getAttribute("value").isEmpty()) {
            campo.clear();
        }
        campo.sendKeys(texto);
    }

    private void enviarFormulario(By botonSubmit) {
        wait.until(ExpectedConditions.elementToBeClickable(botonSubmit)).click();
    }

    private WebElement esperarMensajeExito(String textoEsperado) {
        // Semantic UI mantiene el contenedor del mensaje en el DOM antes de enviar;
        // esperamos tanto form.success como el texto esperado para evitar lecturas
        // prematuras.
        wait.until(ExpectedConditions.presenceOfElementLocated(FORM_EXITO));
        WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_EXITO));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(MENSAJE_EXITO_TEXTO, textoEsperado));
        return mensajeExito;
    }

    private WebElement esperarMensajeAdvertencia(String textoEsperado) {
        wait.until(ExpectedConditions.presenceOfElementLocated(FORM_ADVERTENCIA));
        WebElement mensajeAdvertencia = wait.until(ExpectedConditions.visibilityOfElementLocated(MENSAJE_ADVERTENCIA));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(MENSAJE_ADVERTENCIA_TEXTO, textoEsperado));
        return mensajeAdvertencia;
    }

    private void cerrarModalSiEstaAbierto() {
        List<WebElement> iconosCerrar = driver.findElements(ICONO_CERRAR_MODAL);
        if (!iconosCerrar.isEmpty() && iconosCerrar.get(0).isDisplayed()) {
            iconosCerrar.get(0).click();
            esperarCierreDeModal();
        }
    }

    private void esperarCierreDeModal() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL_ACTIVO));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIMMER_MODAL));
    }

    private WebElement esperarFilaPorCorreo(String email) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locatorFilaPorCorreo(email)));
    }

    private Optional<WebElement> buscarFilaEnTablaPorCorreo(String email) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table.ui.single.line.table")));
        List<WebElement> filas = driver.findElements(TABLA_FILAS);
        for (WebElement fila : filas) {
            List<WebElement> celdas = fila.findElements(By.tagName("td"));
            if (celdas.size() >= 2 && email.equals(celdas.get(1).getText().trim())) {
                return Optional.of(fila);
            }
        }
        return Optional.empty();
    }

    private void verificarCeldasFila(
            WebElement fila, String nombreEsperado, String emailEsperado, String edadEsperada, String generoEsperado) {
        assertTrue(fila.isDisplayed());
        List<WebElement> celdas = fila.findElements(By.tagName("td"));
        assertEquals(nombreEsperado, celdas.get(0).getText());
        assertEquals(emailEsperado, celdas.get(1).getText());
        assertEquals(edadEsperada, celdas.get(2).getText());
        assertEquals(generoEsperado, celdas.get(3).getText());
    }

    private void eliminarUsuarioSiExiste(String email) {
        try {
            cerrarModalSiEstaAbierto();
            List<WebElement> botonesEliminar = driver.findElements(locatorBotonFila(email, "Delete"));
            if (!botonesEliminar.isEmpty()) {
                botonesEliminar.get(0).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ACTIVO));
                wait.until(ExpectedConditions.elementToBeClickable(BOTON_CONFIRMAR_ELIMINAR)).click();
                esperarCierreDeModal();
                wait.until(ExpectedConditions.numberOfElementsToBe(locatorFilaPorCorreo(email), 0));
            }
        } catch (Exception ignored) {
            // Evita ocultar un fallo previo de la prueba si la limpieza falla.
        }
    }

    private By locatorFilaPorCorreo(String email) {
        return By.xpath("//table//tr[td[normalize-space()='" + email + "']]");
    }

    private By locatorBotonFila(String email, String textoBoton) {
        return By.xpath(
                "//table//tr[td[normalize-space()='" + email + "']]//button[normalize-space()='" + textoBoton + "']");
    }

    private String generarSufijo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String generarSufijoNumerico() {
        return String.format("%06d", Integer.remainderUnsigned(UUID.randomUUID().hashCode(), 1_000_000));
    }
}
