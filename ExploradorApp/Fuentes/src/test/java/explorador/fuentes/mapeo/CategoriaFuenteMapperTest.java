package explorador.fuentes.mapeo;

import explorador.usuario.modelo.CategoriaGenerica;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoriaFuenteMapperTest {

    @Test
    void mapeaArxivParaComputacion() {
        Set<String> codigos = CategoriaFuenteMapper.mapear(List.of(CategoriaGenerica.COMPUTACION), "arxiv");

        assertEquals(Set.of("cs.AI", "cs.LG", "cs.CL", "cs.CV", "cs.SE", "cs.PL"), codigos);
    }

    @Test
    void fuenteDesconocidaDevuelveVacio() {
        assertTrue(CategoriaFuenteMapper.mapear(List.of(CategoriaGenerica.FISICA), "desconocida").isEmpty());
    }

    @Test
    void genericasNulasOVaciasDevuelvenVacio() {
        assertTrue(CategoriaFuenteMapper.mapear(null, "arxiv").isEmpty());
        assertTrue(CategoriaFuenteMapper.mapear(List.of(), "arxiv").isEmpty());
    }

    @Test
    void genericaNulaNoAportaCodigos() {
        assertTrue(CategoriaFuenteMapper.mapear(Collections.singletonList(null), "arxiv").isEmpty());
    }
}
