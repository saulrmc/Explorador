package explorador.fuentes.bo;

import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.FuenteHabilitada;

import java.util.List;

public interface FuenteHabilitadaBO {
    List<FuenteHabilitada> listarTodas();

    List<FuenteEfectiva> listarEfectivas();

    void setHabilitada(String nombre, boolean habilitada);
}
