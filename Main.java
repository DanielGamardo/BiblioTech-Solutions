package Bibliotech;

import java.util.Scanner;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        GestionLibros gestionLibros = new GestionLibros();
        GestionAutores gestionAutores = new GestionAutores();
        GestionPrestamos gestionPrestamos = new GestionPrestamos();

        int opcion;

        do {
            System.out.println("\n BIBLIOTECH ");
            System.out.println("1. Mostrar libros publicados después de un año");
            System.out.println("2. Insertar libro nuevo");
            System.out.println("3. Modificar el autor de un libro");
            System.out.println("4. Eliminar un libro");
            System.out.println("5. Listado de préstamos");
            System.out.println("6. Listados por autor");
            System.out.println("7. Buscar por autor");
            System.out.println("8. Ejecutar procedimiento");
            System.out.println("9. Crear un préstamo");
            System.out.println("0. Salir");

            System.out.print("Selecciona una opción: ");
            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {

                case 1:
                    System.out.print("Introduce el año: ");
                    int anio = scanner.nextInt();
                    scanner.nextLine();

                    gestionLibros.mostrarLibrosDespuesDe(anio);
                    break;

                case 2:
                    gestionLibros.insertarLibro();
                    break;

                case 3:
                    System.out.print("Introduce el ID del libro: ");
                    int idLibro = scanner.nextInt();

                    System.out.print("Introduce el nuevo ID del autor: ");
                    int nuevoIdAutor = scanner.nextInt();
                    scanner.nextLine();

                    gestionLibros.modificarAutorLibro(idLibro, nuevoIdAutor);
                    break;

                case 4:
                    System.out.print("Introduce el ID del libro que quieres eliminar: ");
                    int idEliminar = scanner.nextInt();
                    scanner.nextLine();

                    gestionLibros.eliminarLibro(idEliminar);
                    break;

                case 5:
                    gestionPrestamos.mostrarListadoPrestamos();
                    break;

                case 6:
                    gestionAutores.listarLibrosPorAutor();
                    break;

                case 7:
                    System.out.print("Introduce el nombre del autor: ");
                    String nombreAutor = scanner.nextLine();

                    List<Libro> libros = gestionLibros.buscarPerAutor(nombreAutor);

                    if (libros.isEmpty()) {
                        System.out.println("No se han encontrado libros de ese autor.");

                    } else {
                        System.out.println("\n--- LIBROS ENCONTRADOS ---");

                        for (Libro libro : libros) {

                            System.out.println("ID: " + libro.getIdLibro());
                            System.out.println("Título: " + libro.getTitulo());
                            System.out.println("ISBN: " + libro.getIsbn());
                            System.out.println("Año: " + libro.getAnioPublicacion());
                            System.out.println("Disponible: " + libro.isDisponible());
                            System.out.println("-----------------------------");
                        }
                    }
                    break;

                case 8:
                    System.out.print("Introduce el nombre del autor: ");
                    String autorProcedimiento = scanner.nextLine();

                    gestionLibros.ejecutarProcedimientoAutor(autorProcedimiento);
                    break;

                case 9:
                    // Creamos una lista para guardar los IDs de los libros.
                    List<Integer> idsLibros = new ArrayList<>();

                    System.out.print("Introduce el ID del usuario: ");
                    int idUsuario = scanner.nextInt();

                    int id;

                    // Permitimos añadir varios libros.
                    do {
                        System.out.print("Introduce el ID de un libro (0 para terminar): ");
                        id = scanner.nextInt();

                        if (id != 0) {
                            idsLibros.add(id);
                            System.out.println("Libro añadido a la lista.");
                        }

                    } while (id != 0);

                    scanner.nextLine();

                    if (idsLibros.isEmpty()) {
                        System.out.println("No has añadido ningún libro.");
                    } else {
                        System.out.print("Introduce la fecha de devolución (AAAA-MM-DD): ");
                        String fechaTexto = scanner.nextLine();

                        try {
                            Date fechaDevolucion = Date.valueOf(fechaTexto);

                            gestionPrestamos.registrarPrestamo(
                                    idsLibros,
                                    idUsuario,
                                    fechaDevolucion
                            );
                        } catch (IllegalArgumentException e) {
                            System.out.println("Formato de fecha incorrecto: " + e.getMessage());
                        }
                    }
                    break;

                case 0:
                    System.out.println("Saliendo del programa...");
                    break;

                default:

                    System.out.println("Opción no válida. Inténtalo de nuevo.");
                    break;
            }
        } while (opcion != 0);

        scanner.close();
    }
}
