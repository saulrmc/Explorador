package explorador.fuentes.bo;

import explorador.fuentes.dao.FuenteHabilitadaDAO;
import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.FuenteHabilitada;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuenteHabilitadaConsultaImplTest {

    @Test
    void sinConfiguracionDevuelveFuentePorDefectoMarcada() {
        FuenteHabilitadaConsultaImpl consulta = new FuenteHabilitadaConsultaImpl(dao(List.of()));

        assertEquals(List.of(new FuenteEfectiva("arxiv", true)), consulta.listarEfectivas());
    }

    @Test
    void fuenteHabilitadaExplicitaNoSeMarcaPorDefecto() {
        FuenteHabilitadaConsultaImpl consulta = new FuenteHabilitadaConsultaImpl(
                dao(List.of(new FuenteHabilitada("arxiv", true))));

        assertEquals(List.of(new FuenteEfectiva("arxiv", false)), consulta.listarEfectivas());
    }

    @Test
    void todasDeshabilitadasDevuelveVacio() {
        FuenteHabilitadaConsultaImpl consulta = new FuenteHabilitadaConsultaImpl(
                dao(List.of(new FuenteHabilitada("arxiv", false))));

        assertTrue(consulta.listarEfectivas().isEmpty());
    }

    @Test
    void variasHabilitadasMantienenOrdenYNoSonPorDefecto() {
        FuenteHabilitadaConsultaImpl consulta = new FuenteHabilitadaConsultaImpl(dao(List.of(
                new FuenteHabilitada("arxiv", true),
                new FuenteHabilitada("otra", true),
                new FuenteHabilitada("deshabilitada", false))));

        assertEquals(List.of(
                new FuenteEfectiva("arxiv", false),
                new FuenteEfectiva("otra", false)), consulta.listarEfectivas());
    }

    private FuenteHabilitadaDAO dao(List<FuenteHabilitada> todas) {
        return new FuenteHabilitadaDAO() {
            @Override
            public List<FuenteHabilitada> listarTodas() {
                return todas;
            }

            @Override
            public List<String> listarHabilitadas() {
                return todas.stream()
                        .filter(FuenteHabilitada::isHabilitada)
                        .map(FuenteHabilitada::getNombre)
                        .toList();
            }

            @Override
            public boolean setHabilitada(String nombre, boolean habilitada) {
                return true;
            }
        };
    }
}
