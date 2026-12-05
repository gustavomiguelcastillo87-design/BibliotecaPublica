package biblioteca;

import java.time.LocalDate;
import java.util.List;

// Composite — Hoja del catálogo.
// State — Contexto.
final class Ejemplar implements ComponenteCatalogo {
    private final String codigo;
    private final Libro libro;
    private final ReservasEjemplar reservas = new ReservasEjemplar();
    private Estado estado = new Estado.Disponible();
    private Prestamo prestamoActivo;

    Ejemplar(String codigo, Libro libro) {
        this.codigo = codigo;
        this.libro = libro;
    }

    String referencia() {
        return codigo + " | " + libro.titulo();
    }

    String categoria() {
        return libro.categoria();
    }

    @Override
    public void listar(StringBuilder texto, String sangria) {
        texto.append(sangria).append(referencia()).append(" | ").append(libro.autor())
                .append(" | ").append(estado.nombre()).append('\n');
    }

    Prestamo prestar(Usuario usuario, Prestamo.Detalle detalle, LocalDate fecha) {
        return estado.prestar(this, usuario, detalle, fecha);
    }

    int reservar(Usuario usuario) {
        return estado.reservar(this, usuario);
    }

    Prestamo devolver(LocalDate fecha) {
        actualizarEstado(fecha);
        return estado.devolver(this, fecha);
    }

    void listarReservas(List<String> avisos) {
        reservas.listar(referencia(), avisos);
    }

    void actualizarEstado(LocalDate fecha) {
        estado.actualizar(this, fecha);
    }

    private Prestamo abrirPrestamo(Usuario usuario, Prestamo.Detalle detalle, LocalDate fecha) {
        prestamoActivo = new Prestamo(this, usuario, detalle, fecha);
        estado = new Estado.Prestado();
        return prestamoActivo;
    }

    private Prestamo cerrarPrestamo(LocalDate fecha) {
        Prestamo devuelto = prestamoActivo;
        devuelto.registrarDevolucion(fecha);
        prestamoActivo = null;

        if (reservas.tieneReservas()) {
            estado = new Estado.Reservado();
            // Observer — Notificación al devolver.
            reservas.avisarAlPrimero();
        } else {
            estado = new Estado.Disponible();
        }
        return devuelto;
    }

    // State — Estado base.
    private abstract static class Estado {
        abstract String nombre();

        Prestamo prestar(Ejemplar ejemplar, Usuario usuario, Prestamo.Detalle detalle, LocalDate fecha) {
            throw new IllegalStateException("El ejemplar está " + nombre().toLowerCase() + ".");
        }

        int reservar(Ejemplar ejemplar, Usuario usuario) {
            if (ejemplar.prestamoActivo != null && ejemplar.prestamoActivo.dni().equals(usuario.dni())) {
                throw new IllegalStateException("Ese DNI ya tiene este ejemplar en préstamo.");
            }
            return ejemplar.reservas.suscribir(usuario);
        }

        Prestamo devolver(Ejemplar ejemplar, LocalDate fecha) {
            if (ejemplar.prestamoActivo == null) {
                throw new IllegalStateException("El ejemplar no tiene un préstamo activo.");
            }
            return ejemplar.cerrarPrestamo(fecha);
        }

        void actualizar(Ejemplar ejemplar, LocalDate fecha) {
        }

        // State — Estado Disponible.
        private static final class Disponible extends Estado {
            @Override
            String nombre() {
                return "Disponible";
            }

            @Override
            Prestamo prestar(Ejemplar ejemplar, Usuario usuario, Prestamo.Detalle detalle, LocalDate fecha) {
                return ejemplar.abrirPrestamo(usuario, detalle, fecha);
            }

            @Override
            int reservar(Ejemplar ejemplar, Usuario usuario) {
                int turno = super.reservar(ejemplar, usuario);
                ejemplar.estado = new Reservado();
                ejemplar.reservas.avisarAlPrimero();
                return turno;
            }
        }

        // State — Estado Reservado.
        private static final class Reservado extends Estado {
            @Override
            String nombre() {
                return "Reservado";
            }

            @Override
            Prestamo prestar(Ejemplar ejemplar, Usuario usuario, Prestamo.Detalle detalle, LocalDate fecha) {
                if (!ejemplar.reservas.esPrimerTurno(usuario.dni())) {
                    throw new IllegalStateException("El ejemplar está reservado para otro DNI.");
                }
                Prestamo prestamo = ejemplar.abrirPrestamo(usuario, detalle, fecha);
                ejemplar.reservas.completarPrimerTurno();
                return prestamo;
            }
        }

        // State — Estado Prestado.
        private static final class Prestado extends Estado {
            @Override
            String nombre() {
                return "Prestado";
            }

            @Override
            void actualizar(Ejemplar ejemplar, LocalDate fecha) {
                if (ejemplar.prestamoActivo.estaVencido(fecha)) {
                    ejemplar.estado = new Vencido();
                }
            }
        }

        // State — Estado Vencido.
        private static final class Vencido extends Estado {
            @Override
            String nombre() {
                return "Vencido";
            }
        }
    }
}
