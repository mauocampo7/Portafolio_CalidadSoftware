
package com.fca.desarrollo.unitarias;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CalculadoraTest {

    private final Calculadora calculadora = new Calculadora();

    @Test
    public void probarSuma() {
        assertEquals(10.0, calculadora.suma(5, 5), 0.001);
    }

    @Test
    public void probarSumaNegativos() {
        assertEquals(-8.0, calculadora.suma(-5, -3), 0.001);
        assertEquals(5.0, calculadora.suma(-5, 10), 0.001);
    }

    @Test
    public void probarSumaConCero() {
        assertEquals(7.0, calculadora.suma(7, 0), 0.001);
        assertEquals(-4.0, calculadora.suma(0, -4), 0.001);
    }

    @Test
    public void probarSumaDecimales() {
        assertEquals(0.3, calculadora.suma(0.1, 0.2), 0.001);
    }

    @Test
    public void probarResta() {
        assertEquals(5.0, calculadora.resta(10, 5), 0.001);
    }

    @Test
    public void probarRestaNegativos() {
        assertEquals(-2.0, calculadora.resta(-5, -3), 0.001);
        assertEquals(-15.0, calculadora.resta(-5, 10), 0.001);
    }

    @Test
    public void probarRestaConCero() {
        assertEquals(7.0, calculadora.resta(7, 0), 0.001);
        assertEquals(-4.0, calculadora.resta(0, 4), 0.001);
    }

    @Test
    public void probarRestaDecimales() {
        assertEquals(0.2, calculadora.resta(0.5, 0.3), 0.001);
    }

    @Test
    public void probarMultiplicacion() {
        assertEquals(25.0, calculadora.multiplica(5, 5), 0.001);
    }

    @Test
    public void probarMultiplicacionNegativos() {
        assertEquals(15.0, calculadora.multiplica(-5, -3), 0.001);
        assertEquals(-50.0, calculadora.multiplica(-5, 10), 0.001);
    }

    @Test
    public void probarMultiplicacionPorCero() {
        assertEquals(0.0, calculadora.multiplica(7, 0), 0.001);
        assertEquals(0.0, calculadora.multiplica(0, -4), 0.001);
    }

    @Test
    public void probarMultiplicacionDecimales() {
        assertEquals(1.5, calculadora.multiplica(0.5, 3), 0.001);
    }

    @Test
    public void probarDivision() {
        assertEquals(5.0, calculadora.divide(25, 5), 0.001);
    }

    @Test
    public void probarDivisionNegativos() {
        assertEquals(5.0, calculadora.divide(-25, -5), 0.001);
        assertEquals(-5.0, calculadora.divide(-25, 5), 0.001);
    }

    @Test
    public void probarDivisionCeroEntreNumero() {
        assertEquals(0.0, calculadora.divide(0, 5), 0.001);
        assertEquals(0.0, calculadora.divide(0, -4), 0.001);
    }

    @Test
    public void probarDivisionDecimales() {
        assertEquals(2.5, calculadora.divide(5.0, 2.0), 0.001);
    }

    @Test
    public void probarDivisionEntreCero() {
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> calculadora.divide(10, 0));

        assertEquals("No se puede dividir entre cero", excepcion.getMessage());
    }
}
