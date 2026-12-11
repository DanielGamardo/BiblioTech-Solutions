package Bibliotech;

public class Libro {

    private int idLibro;
    private String titulo;
    private String isbn;
    private int anioPublicacion;
    private int idAutor;
    private boolean disponible;

    public Libro(int idLibro, String titulo, String isbn,
                 int anioPublicacion, int idAutor, boolean disponible) {
        this.idLibro = idLibro;
        this.titulo = titulo;
        this.isbn = isbn;
        this.anioPublicacion = anioPublicacion;
        this.idAutor = idAutor;
        this.disponible = disponible;
    }

    public int getIdLibro() {
        return idLibro;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public int getIdAutor() {
        return idAutor;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
