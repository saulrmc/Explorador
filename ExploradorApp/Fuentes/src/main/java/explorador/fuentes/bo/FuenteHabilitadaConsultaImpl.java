package explorador.fuentes.bo;

import explorador.fuentes.dao.FuenteHabilitadaDAO;
import explorador.fuentes.dao.FuenteHabilitadaDAOImpl;
import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.FuenteHabilitada;

import java.util.List;

public class FuenteHabilitadaConsultaImpl implements FuenteHabilitadaConsulta {

    private final FuenteHabilitadaDAO dao;

    public FuenteHabilitadaConsultaImpl() {
        this(new FuenteHabilitadaDAOImpl());
    }

    public FuenteHabilitadaConsultaImpl(FuenteHabilitadaDAO dao) {
        this.dao = dao;
    }

    @Override
    public List<FuenteEfectiva> listarEfectivas() {
        List<FuenteHabilitada> todas = dao.listarTodas();
        if (todas.isEmpty()) {
            // Nunca se configuraron fuentes: se usa la predeterminada y se informa como tal.
            return List.of(new FuenteEfectiva(RegistroFuentes.FUENTE_POR_DEFECTO, true));
        }
        return todas.stream()
                .filter(FuenteHabilitada::isHabilitada)
                .map(fuente -> new FuenteEfectiva(fuente.getNombre(), false))
                .toList();
    }
}
