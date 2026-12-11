package Bibliotech;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.CallableStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GestionLibros {

    // 1. Mostrar libros publicados después de un año.
    public void mostrarLibrosDespuesDe(int anio) {

        String sql = "SELECT * FROM libros WHERE anio_publicacion > ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, anio);

            try (ResultSet resultado = ps.executeQuery()) {

                while (resultado.next()) {

                    System.out.println("ID: " + resultado.getInt("id_libro"));
                    System.out.println("Título: " + resultado.getString("titulo"));
                    System.out.println("ISBN: " + resultado.getString("isbn"));
                    System.out.println("Año: " + resultado.getInt("anio_publicacion"));
                    System.out.println("ID Autor: " + resultado.getInt("id_autor"));
                    System.out.println("Disponible: " + resultado.getBoolean("disponible"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al mostrar los libros: " + e.getMessage());
        }
    }

    // 2. Insertar un libro nuevo.
    public void insertarLibro() {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Introduce el título del libro: ");
        String titulo = scanner.nextLine();

        System.out.print("Introduce el ISBN: ");
        String isbn = scanner.nextLine();

        System.out.print("Introduce el año de publicación: ");
        int anio = scanner.nextInt();

        System.out.print("Introduce el ID del autor: ");
        int idAutor = scanner.nextInt();

        String sql = "INSERT INTO libros (titulo, isbn, anio_publicacion, id_autor, disponible) " +
                "VALUES (?, ?, ?, ?, TRUE)";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, isbn);
            ps.setInt(3, anio);
            ps.setInt(4, idAutor);

            ps.executeUpdate();

            System.out.println("Libro insertado correctamente.");

        } catch (SQLException e) {
            System.out.println("Error al insertar el libro: " + e.getMessage());
        }
    }

    // 3. Modificar el autor de un libro.
    public void modificarAutorLibro(int idLibro, int nuevoIdAutor) {

        String sql = "UPDATE libros SET id_autor = ? WHERE id_libro = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, nuevoIdAutor);
            ps.setInt(2, idLibro);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                System.out.println("Autor del libro actualizado correctamente.");
            } else {
                System.out.println("No se ha encontrado ningún libro con ese ID.");
            }

        } catch (SQLException e) {
            System.out.println("Error al modificar el autor: " + e.getMessage());
        }
    }

    // 4. Eliminar un libro por su ID.
    public void eliminarLibro(int idLibro) {

        String sql = "DELETE FROM libros WHERE id_libro = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idLibro);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                System.out.println("Libro eliminado correctamente.");
            } else {
                System.out.println("No se ha encontrado ningún libro con ese ID.");
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar el libro: " + e.getMessage());
        }
    }

    // 5. Buscar libros por autor.
    public List<Libro> buscarPerAutor(String autor) {

        List<Libro> libros = new ArrayList<>();

        String sql = "SELECT l.* FROM libros l " +
                "INNER JOIN autores a ON l.id_autor = a.id_autor " +
                "WHERE a.nombre LIKE ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, "%" + autor + "%");

            try (ResultSet resultado = ps.executeQuery()) {

                while (resultado.next()) {

                    Libro libro = new Libro(
                            resultado.getInt("id_libro"),
                            resultado.getString("titulo"),
                            resultado.getString("isbn"),
                            resultado.getInt("anio_publicacion"),
                            resultado.getInt("id_autor"),
                            resultado.getBoolean("disponible")
                    );

                    libros.add(libro);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar libros por autor: " + e.getMessage());
        }

        return libros;
    }

    // 6. Ejecutar procedimiento almacenado por autor.
    public void ejecutarProcedimientoAutor(String nombreAutor) {

        String sql = "{CALL obtener_libros_por_autor(?)}";

        try (Connection conexion = Conexion.conectar();
             CallableStatement cs = conexion.prepareCall(sql)) {

            cs.setString(1, nombreAutor);

            try (ResultSet resultado = cs.executeQuery()) {

                System.out.println("\n--- LIBROS DEL AUTOR ---");

                while (resultado.next()) {

                    System.out.println("ID: " + resultado.getInt("id_libro"));
                    System.out.println("Título: " + resultado.getString("titulo"));
                    System.out.println("ISBN: " + resultado.getString("isbn"));
                    System.out.println("Año: " + resultado.getInt("anio_publicacion"));
                    System.out.println("-------------------------");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al ejecutar el procedimiento: " + e.getMessage());
        }
    }
}