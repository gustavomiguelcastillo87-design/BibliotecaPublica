package biblioteca;

import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private final Scanner consola = new Scanner(System.in, StandardCharsets.UTF_8);
    private final Biblioteca biblioteca = new Biblioteca(LocalDate.now(ZoneId.of("America/Lima")));

    public static void main(String[] args) {
        Main menu = new Main();
        menu.cargarDatosDeEjemplo();
        menu.iniciar();
    }

    private void iniciar() {
        while (true) {
            mostrarMenu();
            try {
                switch (leer("Opción")) {
                    case "1":
                        gestionarCatalogo();
                        break;
                    case "2":
                        registrarPrestamo();
                        break;
                    case "3":
                        Prestamo devuelto = biblioteca.devolver(leerCodigo("Código del ejemplar"));
                        System.out.println("Devolución registrada.");
                        System.out.println(devuelto.resumen());
                        break;
                    case "4":
                        registrarReserva();
                        break;
                    case "5":
                        consultarAvisos();
                        break;
                    case "0":
                        System.out.println("Sesión finalizada.");
                        return;
                    default:
                        System.out.println("Elige una opción del menú.");
                }
            } catch (NoSuchElementException finDeEntrada) {
                return;
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException problema) {
                System.out.println("Operación rechazada. " + problema.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n=== Biblioteca Pública | " + biblioteca.fecha() + " ===");
        System.out.print("""
                1. Catálogo
                2. Registrar préstamo
                3. Registrar devolución y calcular multa
                4. Reservar ejemplar
                5. Consultar avisos de reserva
                0. Salir
                """);
    }

    private void gestionarCatalogo() {
        System.out.print("""
                1. Mostrar el catálogo
                2. Registrar ejemplar
                0. Volver
                """);
        switch (leer("Opción del catálogo")) {
            case "1" -> System.out.print(biblioteca.mostrarCatalogo());
            case "2" -> registrarEjemplar();
            case "0" -> { }
            default -> System.out.println("Elige una opción del catálogo.");
        }
    }

    private void registrarEjemplar() {
        String titulo = leer("Título");
        String autor = leer("Autor");
        Libro libro = biblioteca.buscarLibro(titulo, autor);
        if (libro == null) {
            libro = new Libro(titulo, autor, leer("Categoría"));
        }
        String codigoEjemplar = biblioteca.registrarEjemplar(libro);
        System.out.println("Ejemplar " + codigoEjemplar + " registrado para " + libro.titulo() + ".");
    }

    private void registrarPrestamo() {
        Ejemplar ejemplar = biblioteca.buscarEjemplar(leerCodigo("Código del ejemplar"));
        Usuario usuario = leerUsuario();
        Prestamo.Detalle detalle = elegirDetallePrestamo();
        Prestamo prestamo = biblioteca.prestar(ejemplar, usuario, detalle, biblioteca.fecha());
        System.out.println("Préstamo registrado.");
        System.out.println(prestamo.resumen());
    }

    private void registrarReserva() {
        Ejemplar ejemplar = biblioteca.buscarEjemplar(leerCodigo("Código del ejemplar"));
        int turno = biblioteca.reservar(ejemplar, leerUsuario());
        System.out.println("Reserva registrada. Posición en la cola: " + turno + ".");
    }

    private void consultarAvisos() {
        List<String> avisos = biblioteca.consultarAvisos();
        if (avisos.isEmpty()) {
            System.out.println("No hay reservas activas.");
        }
        avisos.forEach(System.out::println);
    }

    private Usuario leerUsuario() {
        String dni = leer("DNI");
        if (!dni.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
        }
        return switch (leer("Tipo de usuario (1. Estudiante, 2. Docente, 3. Externo)")) {
            case "1" -> new Usuario.Estudiante(dni);
            case "2" -> new Usuario.Docente(dni);
            case "3" -> new Usuario.Externo(dni);
            default -> throw new IllegalArgumentException("Elige un tipo de usuario del 1 al 3.");
        };
    }

    // Decorator — Composición de servicios adicionales.
    private Prestamo.Detalle elegirDetallePrestamo() {
        System.out.println("0. Básico | 1. Renovación prioritaria | 2. Envío a domicilio | 3. Ambos");
        Prestamo.Detalle basico = new Prestamo.Detalle.Basico();
        return switch (leer("Servicio del préstamo")) {
            case "0" -> basico;
            case "1" -> new Prestamo.Detalle.RenovacionPrioritaria(basico);
            case "2" -> new Prestamo.Detalle.EnvioDomicilio(basico, leer("Dirección de entrega"));
            case "3" -> new Prestamo.Detalle.EnvioDomicilio(
                    new Prestamo.Detalle.RenovacionPrioritaria(basico), leer("Dirección de entrega"));
            default -> throw new IllegalArgumentException("Elige un servicio del 0 al 3.");
        };
    }

    private String leer(String mensaje) {
        System.out.print(mensaje + ": ");
        String entrada = consola.nextLine().strip();
        if (entrada.isEmpty()) {
            throw new IllegalArgumentException("El campo es obligatorio.");
        }
        return entrada;
    }

    private String leerCodigo(String mensaje) {
        return leer(mensaje).toUpperCase(Locale.ROOT);
    }

    private void cargarDatosDeEjemplo() {
        Libro tradiciones = new Libro("Tradiciones peruanas", "Ricardo Palma", "Literatura");
        biblioteca.registrarEjemplar(tradiciones);
        biblioteca.registrarEjemplar(tradiciones);
        String codigoVencido = biblioteca.registrarEjemplar(
                new Libro("Patrones de diseño", "Erich Gamma y otros", "Informática"));

        biblioteca.prestar(biblioteca.buscarEjemplar(codigoVencido), new Usuario.Estudiante("00000001"),
                new Prestamo.Detalle.Basico(), biblioteca.fecha().minusDays(8));
    }
}
