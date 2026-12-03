package explorador.fuentes.bo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistroFuentesTest {

    @Test
    void porDefectoRegistraArxiv() {
        RegistroFuentes registro = RegistroFuentes.porDefecto();

        assertNotNull(registro.obtener("arxiv"));
        assertTrue(registro.nombres().contains("arxiv"));
    }

    @Test
    void fuenteDesconocidaDevuelveNull() {
        assertNull(RegistroFuentes.porDefecto().obtener("desconocida"));
    }

    @Test
    void registroVacioNoDevuelveFuentes() {
        RegistroFuentes registro = new RegistroFuentes(List.of());

        assertNull(registro.obtener("arxiv"));
        assertTrue(registro.nombres().isEmpty());
    }
}
