package biblioteca;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class Biblioteca {
    private final List<Libro> libros = new ArrayList<>();
    private final Map<String, Ejemplar> ejemplares = new LinkedHashMap<>();
    private final LocalDate fecha;
    private int siguienteNumeroEjemplar = 1;

    Biblioteca(LocalDate fechaInicial) {
        fecha = fechaInicial;
    }

    LocalDate fecha() {
        return fecha;
    }

    Libro buscarLibro(String titulo, String autor) {
        for (Libro libro : libros) {
            if (libro.titulo().equalsIgnoreCase(titulo) && libro.autor().equalsIgnoreCase(autor)) {
                return libro;
            }
        }
        return null;
    }

    String registrarEjemplar(Libro libro) {
        Libro libroRegistrado = buscarLibro(libro.titulo(), libro.autor());
        if (libroRegistrado == null) {
            libroRegistrado = libro;
            libros.add(libro);
        }

        String codigoEjemplar = "E" + siguienteNumeroEjemplar;
        Ejemplar ejemplar = new Ejemplar(codigoEjemplar, libroRegistrado);
        ejemplares.put(codigoEjemplar, ejemplar);
        siguienteNumeroEjemplar++;
        return codigoEjemplar;
    }

    String mostrarCatalogo() {
        Map<String, List<Ejemplar>> categorias = new LinkedHashMap<>();
        for (Ejemplar ejemplar : ejemplares.values()) {
            String clave = ejemplar.categoria().toLowerCase(Locale.ROOT);
            categorias.computeIfAbsent(clave, nombre -> new ArrayList<>()).add(ejemplar);
        }

        StringBuilder texto = new StringBuilder("Catálogo de la biblioteca\n");
        for (List<Ejemplar> grupo : categorias.values()) {
            texto.append("  Categoría: ").append(grupo.getFirst().categoria()).append('\n');
            for (Ejemplar ejemplar : grupo) {
                texto.append("    ").append(ejemplar.ficha()).append('\n');
            }
        }
        return texto.toString();
    }

    Prestamo prestar(Ejemplar ejemplar, Usuario usuario, Prestamo.Detalle detalle, LocalDate fechaPrestamo) {
        Prestamo prestamo = ejemplar.prestar(usuario, detalle, fechaPrestamo);
        ejemplar.actualizarEstado(fecha);
        return prestamo;
    }

    int reservar(Ejemplar ejemplar, Usuario usuario) {
        return ejemplar.reservar(usuario);
    }

    Prestamo devolver(String codigoEjemplar) {
        return buscarEjemplar(codigoEjemplar).devolver(fecha);
    }

    List<String> consultarAvisos() {
        List<String> avisos = new ArrayList<>();
        for (Ejemplar ejemplar : ejemplares.values()) {
            ejemplar.listarReservas(avisos);
        }
        return avisos;
    }

    Ejemplar buscarEjemplar(String codigo) {
        Ejemplar ejemplar = ejemplares.get(codigo);
        if (ejemplar == null) {
            throw new IllegalArgumentException("No existe el ejemplar " + codigo + ".");
        }
        return ejemplar;
    }
}
