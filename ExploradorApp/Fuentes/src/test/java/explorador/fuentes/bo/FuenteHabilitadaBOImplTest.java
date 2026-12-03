package explorador.fuentes.bo;

import explorador.fuentes.dao.FuenteHabilitadaDAO;
import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.FuenteHabilitada;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FuenteHabilitadaBOImplTest {

    @Test
    void listarEfectivasDevuelvePredeterminadaCuandoNoHayConfiguracion() {
        FuenteHabilitadaBOImpl bo = new FuenteHabilitadaBOImpl(dao(List.of()));

        assertEquals(List.of(new FuenteEfectiva("arxiv", true)), bo.listarEfectivas());
    }

    @Test
    void setHabilitadaDelegaEnElDao() {
        List<String> llamadas = new ArrayList<>();
        FuenteHabilitadaDAO dao = new FuenteHabilitadaDAO() {
            @Override
            public List<FuenteHabilitada> listarTodas() {
                return List.of();
            }

            @Override
            public List<String> listarHabilitadas() {
                return List.of();
            }

            @Override
            public boolean setHabilitada(String nombre, boolean habilitada) {
                llamadas.add(nombre + ":" + habilitada);
                return true;
            }
        };

        new FuenteHabilitadaBOImpl(dao).setHabilitada("arxiv", false);

        assertEquals(List.of("arxiv:false"), llamadas);
    }

    private FuenteHabilitadaDAO dao(List<FuenteHabilitada> todas) {
        return new FuenteHabilitadaDAO() {
            @Override
            public List<FuenteHabilitada> listarTodas() {
                return todas;
            }

            @Override
            public List<String> listarHabilitadas() {
                return List.of();
            }

            @Override
            public boolean setHabilitada(String nombre, boolean habilitada) {
                return true;
            }
        };
    }
}
