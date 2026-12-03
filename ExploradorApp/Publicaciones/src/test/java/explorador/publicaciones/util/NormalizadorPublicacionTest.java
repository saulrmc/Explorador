package explorador.publicaciones.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NormalizadorPublicacionTest {

    @Test
    void ignoraMayusculasAcentosYEspaciosExtra() {
        String a = NormalizadorPublicacion.claveNormalizada("  HÉLLO   Mundo ", List.of("Ana"));
        String b = NormalizadorPublicacion.claveNormalizada("hello mundo", List.of("ana"));

        assertEquals(b, a);
    }

    @Test
    void autoresEnDistintoOrdenProducenLaMismaClave() {
        String a = NormalizadorPublicacion.claveNormalizada("Titulo", List.of("Luis", "Ana"));
        String b = NormalizadorPublicacion.claveNormalizada("Titulo", List.of("Ana", "Luis"));

        assertEquals(b, a);
    }

    @Test
    void tituloYAutoresVaciosDevuelvenNull() {
        assertNull(NormalizadorPublicacion.claveNormalizada(null, null));
        assertNull(NormalizadorPublicacion.claveNormalizada("  ", List.of()));
    }

    @Test
    void soloTituloDevuelveTituloNormalizado() {
        assertEquals("hola mundo", NormalizadorPublicacion.claveNormalizada("HOLA   mundo", List.of()));
    }

    @Test
    void soloAutoresDevuelveAutoresOrdenadosYUnidos() {
        assertEquals("ana|luis", NormalizadorPublicacion.claveNormalizada(null, List.of("Luis", "Ana")));
    }
}
