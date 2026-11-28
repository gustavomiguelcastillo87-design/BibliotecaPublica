package biblioteca;

import java.math.BigDecimal;

// Factory Method — Creador abstracto de políticas de préstamo.
abstract class Usuario {
    private final String dni;
    private final String tipo;

    private Usuario(String dni, String tipo) {
        this.dni = dni;
        this.tipo = tipo;
    }

    String dni() {
        return dni;
    }

    String tipo() {
        return tipo;
    }

    // Factory Method — Cada tipo de usuario define su política.
    abstract PoliticaPrestamo crearPolitica();

    // Factory Method — Creador concreto para estudiantes.
    static final class Estudiante extends Usuario {
        Estudiante(String dni) {
            super(dni, "Estudiante");
        }

        @Override
        PoliticaPrestamo crearPolitica() {
            return new PoliticaEstudiante();
        }
    }

    // Factory Method — Creador concreto para docentes.
    static final class Docente extends Usuario {
        Docente(String dni) {
            super(dni, "Docente");
        }

        @Override
        PoliticaPrestamo crearPolitica() {
            return new PoliticaDocente();
        }
    }

    // Factory Method — Creador concreto para usuarios externos.
    static final class Externo extends Usuario {
        Externo(String dni) {
            super(dni, "Externo");
        }

        @Override
        PoliticaPrestamo crearPolitica() {
            return new PoliticaExterno();
        }
    }

    // Factory Method — Producto abstracto.
    abstract static class PoliticaPrestamo {
        private final int dias;
        private final BigDecimal multaDiaria;

        private PoliticaPrestamo(int dias, String multaDiaria) {
            this.dias = dias;
            this.multaDiaria = new BigDecimal(multaDiaria);
        }

        int dias() {
            return dias;
        }

        BigDecimal calcularMulta(long diasAtraso) {
            return multaDiaria.multiply(BigDecimal.valueOf(diasAtraso));
        }
    }

    // Factory Method — Productos concretos.
    private static final class PoliticaEstudiante extends PoliticaPrestamo {
        PoliticaEstudiante() {
            super(7, "1.00");
        }
    }

    private static final class PoliticaDocente extends PoliticaPrestamo {
        PoliticaDocente() {
            super(14, "0.50");
        }
    }

    private static final class PoliticaExterno extends PoliticaPrestamo {
        PoliticaExterno() {
            super(5, "2.00");
        }
    }
}
