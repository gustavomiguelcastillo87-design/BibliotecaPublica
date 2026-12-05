package biblioteca;

import java.util.ArrayList;
import java.util.List;

// Composite — Componente común del catálogo.
interface ComponenteCatalogo {
    void listar(StringBuilder texto, String sangria);

    // Composite — Componente compuesto que agrupa ejemplares.
    final class Categoria implements ComponenteCatalogo {
        private final String nombre;
        private final List<ComponenteCatalogo> componentes = new ArrayList<>();

        Categoria(String nombre) {
            this.nombre = nombre;
        }

        void agregar(Ejemplar ejemplar) {
            componentes.add(ejemplar);
        }

        @Override
        public void listar(StringBuilder texto, String sangria) {
            texto.append(sangria).append("Categoría: ").append(nombre).append('\n');
            for (ComponenteCatalogo componente : componentes) {
                componente.listar(texto, sangria + "  ");
            }
        }
    }
}
