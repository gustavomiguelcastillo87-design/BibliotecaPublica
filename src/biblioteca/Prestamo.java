package biblioteca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

final class Prestamo {
    private final String referenciaEjemplar;
    private final Usuario usuario;
    private final Usuario.PoliticaPrestamo politica;
    private final Detalle detalle;
    private final LocalDate fechaInicio;
    private final LocalDate fechaLimite;
    private LocalDate fechaDevolucion;

    Prestamo(Ejemplar ejemplar, Usuario usuario, Detalle detalle, LocalDate fecha) {
        this.referenciaEjemplar = ejemplar.referencia();
        this.usuario = usuario;
        // Factory Method — Obtiene la política del tipo de usuario.
        this.politica = usuario.crearPolitica();
        this.detalle = detalle;
        this.fechaInicio = fecha;
        this.fechaLimite = fecha.plusDays(politica.dias() + detalle.diasExtra());
    }

    String dni() {
        return usuario.dni();
    }

    boolean estaVencido(LocalDate fecha) {
        return fecha.isAfter(fechaLimite);
    }

    void registrarDevolucion(LocalDate fecha) {
        fechaDevolucion = fecha;
    }

    String resumen() {
        String situacion = fechaDevolucion == null ? "Activo" : "Devuelto el " + fechaDevolucion;
        String resumen = referenciaEjemplar + " | DNI " + dni() + " (" + usuario.tipo() + ")"
                + " | Inicio " + fechaInicio + " | Límite " + fechaLimite + " | " + situacion;
        if (fechaDevolucion != null) {
            long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion));
            BigDecimal multa = politica.calcularMulta(diasAtraso);
            resumen += " | Atraso " + diasAtraso + " día(s) | Multa S/ " + multa;
        }
        return resumen + "\n  " + detalle.descripcion();
    }

    // Decorator — Componente común.
    interface Detalle {
        String descripcion();

        int diasExtra();

        // Decorator — Componente concreto.
        final class Basico implements Detalle {
            @Override
            public String descripcion() {
                return "Préstamo básico";
            }

            @Override
            public int diasExtra() {
                return 0;
            }
        }

        // Decorator — Decorador base que delega en el detalle envuelto.
        abstract class ServicioAdicional implements Detalle {
            private final Detalle detalle;

            ServicioAdicional(Detalle detalle) {
                this.detalle = detalle;
            }

            @Override
            public String descripcion() {
                return detalle.descripcion();
            }

            @Override
            public int diasExtra() {
                return detalle.diasExtra();
            }
        }

        // Decorator — Renovación prioritaria.
        final class RenovacionPrioritaria extends ServicioAdicional {
            private static final int DIAS_ADICIONALES = 3;

            RenovacionPrioritaria(Detalle detalle) {
                super(detalle);
            }

            @Override
            public String descripcion() {
                return super.descripcion() + " + Renovación prioritaria (+" + DIAS_ADICIONALES + " días)";
            }

            @Override
            public int diasExtra() {
                return super.diasExtra() + DIAS_ADICIONALES;
            }
        }

        // Decorator — Envío a domicilio.
        final class EnvioDomicilio extends ServicioAdicional {
            private final String direccion;

            EnvioDomicilio(Detalle detalle, String direccion) {
                super(detalle);
                this.direccion = direccion;
            }

            @Override
            public String descripcion() {
                return super.descripcion() + " + Envío a domicilio | Dirección: " + direccion;
            }
        }
    }
}
