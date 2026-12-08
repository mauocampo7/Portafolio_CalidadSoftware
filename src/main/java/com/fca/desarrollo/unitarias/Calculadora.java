
package com.fca.desarrollo.unitarias;

public class Calculadora {

    public double suma(double operador1, double operador2) {
        return operador1 + operador2;
    }

    public double resta(double operador1, double operador2) {
        return operador1 - operador2;
    }

    public double multiplica(double operador1, double operador2) {
        return operador1 * operador2;
    }

    public double divide(double operador1, double operador2) {
        if (operador2 == 0) {
            throw new IllegalArgumentException(
                "No se puede dividir entre cero"
            );
        }

        return operador1 / operador2;
    }
}

