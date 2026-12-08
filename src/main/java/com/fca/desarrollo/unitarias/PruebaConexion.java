
package com.fca.desarrollo.unitarias;

import com.fca.desarrollo.unitarias.unitcrud.dao.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("¡Conexión exitosa con MySQL!");
        } catch (SQLException e) {
            System.out.println("Error al conectar con MySQL:");
            e.printStackTrace();
        }
    }
}
