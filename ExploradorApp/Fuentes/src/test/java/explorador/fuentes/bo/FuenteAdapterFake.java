package explorador.fuentes.bo;

import explorador.fuentes.modelo.PublicacionOriginal;

import java.util.List;
import java.util.Set;

class FuenteAdapterFake implements FuenteAdapter {

    private final String nombre;
    private final List<PublicacionOriginal> resultados;

    int llamadas;
    int ultimoMaxResultados;
    Set<String> ultimosCodigos;

    FuenteAdapterFake(String nombre, List<PublicacionOriginal> resultados) {
        this.nombre = nombre;
        this.resultados = resultados;
    }

    @Override
    public String nombre() {
        return nombre;
    }

    @Override
    public List<PublicacionOriginal> consultarRecientes(Set<String> categorias, int maxResultados) {
        llamadas++;
        ultimosCodigos = categorias;
        ultimoMaxResultados = maxResultados;
        return resultados;
    }
}
