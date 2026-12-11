package Bibliotech;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;
import java.sql.Statement;

public class GestionPrestamos {

    public void mostrarListadoPrestamos() {

        String sql = "SELECT p.id_prestamo, l.titulo, a.nombre AS autor, " +
                "u.nombre AS usuario " +
                "FROM prestamos p " +
                "INNER JOIN usuarios u ON p.id_usuario = u.id_usuario " +
                "INNER JOIN detalles_prestamo dp ON p.id_prestamo = dp.id_prestamo " +
                "INNER JOIN libros l ON dp.id_libro = l.id_libro " +
                "INNER JOIN autores a ON l.id_autor = a.id_autor";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            System.out.println("\n--- LISTADO DE PRÉSTAMOS ---");

            while (resultado.next()) {

                int idPrestamo = resultado.getInt("id_prestamo");
                String titulo = resultado.getString("titulo");
                String autor = resultado.getString("autor");
                String usuario = resultado.getString("usuario");

                System.out.println("ID Préstamo: " + idPrestamo);
                System.out.println("Libro: " + titulo);
                System.out.println("Autor: " + autor);
                System.out.println("Usuario: " + usuario);
                System.out.println("-----------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Error al mostrar los préstamos: " + e.getMessage());
        }
    }

    public void registrarPrestamo(List<Integer> idsLibros, int idUsuario, Date fechaDevolucion) {

        String sqlPrestamo = "INSERT INTO prestamos (id_usuario) VALUES (?)";

        String sqlComprobar = "SELECT disponible FROM libros WHERE id_libro = ?";

        String sqlDetalle = "INSERT INTO detalles_prestamo " +
                "(id_prestamo, id_libro, fecha_devolucion_prevista) VALUES (?, ?, ?)";

        String sqlActualizar = "UPDATE libros SET disponible = FALSE WHERE id_libro = ?";

        String sqlHistorico = "INSERT INTO historico_movimientos (id_libro, tipo_movimiento) " +
                "VALUES (?, 'PRESTAMO')";

        Connection conexion = null;

        try {

            conexion = Conexion.conectar();
            conexion.setAutoCommit(false);

            int idPrestamo;

            // Insertamos el préstamo y obtenemos su ID.
            try (PreparedStatement ps = conexion.prepareStatement(sqlPrestamo, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, idUsuario);
                ps.executeUpdate();

                try (ResultSet resultado = ps.getGeneratedKeys()) {

                    if (resultado.next()) {
                        idPrestamo = resultado.getInt(1);
                    } else {
                        throw new SQLException("No se ha podido obtener el ID del préstamo.");
                    }
                }
            }

            // Recorremos todos los libros que queremos prestar.
            for (int idLibro : idsLibros) {

                boolean disponible;

                // Comprobamos si el libro existe y está disponible.
                try (PreparedStatement ps = conexion.prepareStatement(sqlComprobar)) {

                    ps.setInt(1, idLibro);

                    try (ResultSet resultado = ps.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException("El libro " + idLibro + " no existe.");
                        }

                        disponible = resultado.getBoolean("disponible");
                    }
                }

                if (!disponible) {
                    throw new SQLException("El libro " + idLibro + " no está disponible.");
                }

                // Guardamos el libro en los detalles del préstamo.
                try (PreparedStatement ps = conexion.prepareStatement(sqlDetalle)) {

                    ps.setInt(1, idPrestamo);
                    ps.setInt(2, idLibro);
                    ps.setDate(3, fechaDevolucion);

                    ps.executeUpdate();
                }

                // Cambiamos el libro a no disponible.
                try (PreparedStatement ps = conexion.prepareStatement(sqlActualizar)) {

                    ps.setInt(1, idLibro);
                    ps.executeUpdate();
                }

                // Guardamos el movimiento en el histórico.
                try (PreparedStatement ps = conexion.prepareStatement(sqlHistorico)) {

                    ps.setInt(1, idLibro);
                    ps.executeUpdate();
                }
            }

            conexion.commit();

            System.out.println("Préstamo registrado correctamente. ID: " + idPrestamo);

        } catch (SQLException e) {

            System.out.println("Error al registrar el préstamo: " + e.getMessage());

            try {
                if (conexion != null) {
                    conexion.rollback();
                    System.out.println("Se han deshecho los cambios.");
                }
            } catch (SQLException error) {
                System.out.println("Error al realizar el rollback: " + error.getMessage());
            }

        } finally {

            try {
                if (conexion != null) {
                    conexion.setAutoCommit(true);
                    conexion.close();
                }
            } catch (SQLException e) {
                System.out.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}