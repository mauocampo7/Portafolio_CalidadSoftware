package com.fca.desarrollo.unitarias;

import com.fca.desarrollo.unitarias.unitcrud.dao.UsuarioDAO;

public class PruebaDAO {

    public static void main(String[] args) {

        UsuarioDAO dao = new UsuarioDAO();

        try {
            // Eliminar usuario por ID
            boolean eliminado = dao.eliminarPorId(1);

            if (eliminado) {
                System.out.println("¡Usuario eliminado correctamente!");
                System.out.println("ID eliminado: 1");
            } else {
                System.out.println("No se encontró el usuario para eliminar.");
            }

        } catch (RuntimeException e) {
            System.out.println("Error al eliminar usuario:");
            e.printStackTrace();
        }
    }
}