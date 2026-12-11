package Bibliotech;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class GestionAutores {

    public void listarLibrosPorAutor() {

        String sql = "SELECT autores.id_autor, autores.nombre, " +
                "COUNT(libros.id_libro) AS total_libros " +
                "FROM autores " +
                "LEFT JOIN libros ON autores.id_autor = libros.id_autor " +
                "GROUP BY autores.id_autor, autores.nombre";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            System.out.println("\n--- LISTADO DE LIBROS POR AUTOR ---");

            while (resultado.next()) {

                int idAutor = resultado.getInt("id_autor");
                String nombre = resultado.getString("nombre");
                int totalLibros = resultado.getInt("total_libros");

                System.out.println("ID Autor: " + idAutor);
                System.out.println("Nombre: " + nombre);
                System.out.println("Número de libros: " + totalLibros);
                System.out.println("-----------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error al listar los libros por autor: " + e.getMessage());
        }
    }
}


