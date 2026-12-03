package explorador.fuentes.bo;

import explorador.fuentes.dao.FuenteHabilitadaDAO;
import explorador.fuentes.dao.FuenteHabilitadaDAOImpl;
import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.FuenteHabilitada;

import java.util.List;

public class FuenteHabilitadaBOImpl implements FuenteHabilitadaBO {

    private final FuenteHabilitadaDAO dao;
    private final FuenteHabilitadaConsulta consulta;

    public FuenteHabilitadaBOImpl() {
        this(new FuenteHabilitadaDAOImpl());
    }

    public FuenteHabilitadaBOImpl(FuenteHabilitadaDAO dao) {
        this.dao = dao;
        this.consulta = new FuenteHabilitadaConsultaImpl(dao);
    }

    @Override
    public List<FuenteHabilitada> listarTodas() {
        return dao.listarTodas();
    }

    @Override
    public List<FuenteEfectiva> listarEfectivas() {
        return consulta.listarEfectivas();
    }

    @Override
    public void setHabilitada(String nombre, boolean habilitada) {
        dao.setHabilitada(nombre, habilitada);
    }
}
