package biblioteca;

final class Libro {
    private final String titulo;
    private final String autor;
    private final String categoria;

    Libro(String titulo, String autor, String categoria) {
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
    }

    String titulo() {
        return titulo;
    }

    String autor() {
        return autor;
    }

    String categoria() {
        return categoria;
    }
}
