package explorador.fuentes.bo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Punto unico de composicion de adapters de fuente.
 * El resto del sistema solo depende de FuenteAdapter; agregar una fuente nueva
 * implica sumarla a la lista de porDefecto (y declarar su mapeo de categorias).
 */
public final class RegistroFuentes {

    public static final String FUENTE_POR_DEFECTO = "arxiv";

    private final Map<String, FuenteAdapter> adapters;

    public RegistroFuentes(List<FuenteAdapter> adapters) {
        Map<String, FuenteAdapter> mapa = new HashMap<>();
        for (FuenteAdapter adapter : adapters) {
            mapa.put(adapter.nombre(), adapter);
        }
        this.adapters = Map.copyOf(mapa);
    }

    public static RegistroFuentes porDefecto() {
        return new RegistroFuentes(List.of(
                new ArxivAdapter()
        ));
    }

    public FuenteAdapter obtener(String nombre) {
        return adapters.get(nombre);
    }

    public Set<String> nombres() {
        return adapters.keySet();
    }
}
