package biblioteca;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

// Observer — Sujeto observable.
final class ReservasEjemplar {
    private final Deque<Reserva> reservas = new ArrayDeque<>();

    int suscribir(Usuario usuario) {
        for (Reserva reserva : reservas) {
            if (reserva.usuario.dni().equals(usuario.dni())) {
                throw new IllegalStateException("Ese DNI ya tiene una reserva para este ejemplar.");
            }
        }
        reservas.addLast(new Reserva(usuario));
        return reservas.size();
    }

    boolean tieneReservas() {
        return !reservas.isEmpty();
    }

    boolean esPrimerTurno(String dni) {
        Reserva primera = reservas.peekFirst();
        return primera != null && primera.usuario.dni().equals(dni);
    }

    void completarPrimerTurno() {
        reservas.removeFirst();
    }

    // Observer — Notificación al primer observador.
    void avisarAlPrimero() {
        Observador primero = reservas.getFirst();
        primero.recibirAviso();
    }

    void listar(String referencia, List<String> avisos) {
        for (Reserva reserva : reservas) {
            String estado = reserva.listaParaRetiro ? "Listo para retirar" : "En espera";
            avisos.add(referencia + " | DNI " + reserva.usuario.dni() + " | " + estado);
        }
    }

    // Observer — Interfaz del observador.
    private interface Observador {
        void recibirAviso();
    }

    // Observer — La reserva recibe el aviso de disponibilidad.
    private static final class Reserva implements Observador {
        private final Usuario usuario;
        private boolean listaParaRetiro;

        Reserva(Usuario usuario) {
            this.usuario = usuario;
        }

        @Override
        public void recibirAviso() {
            listaParaRetiro = true;
        }
    }
}
