package explorador.fuentes.bo;

import explorador.data.ExploradorConfig;
import explorador.fuentes.dao.CheckpointDAO;
import explorador.fuentes.dao.CheckpointDAOImpl;
import explorador.fuentes.mapeo.CategoriaFuenteMapper;
import explorador.fuentes.modelo.CheckpointFuente;
import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.PublicacionOriginal;
import explorador.usuario.bo.UsuarioBO;
import explorador.usuario.bo.UsuarioBOImpl;
import explorador.usuario.modelo.CategoriaGenerica;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FuentesBOImpl implements FuentesBO {

    private final UsuarioBO usuarioBO;
    private final FuenteHabilitadaConsulta fuenteHabilitadaConsulta;
    private final CheckpointDAO checkpointDao;
    private final RegistroFuentes registroFuentes;

    public FuentesBOImpl() {
        this(new UsuarioBOImpl(), new FuenteHabilitadaConsultaImpl(), new CheckpointDAOImpl(), RegistroFuentes.porDefecto());
    }

    public FuentesBOImpl(UsuarioBO usuarioBO, FuenteHabilitadaConsulta fuenteHabilitadaConsulta,
                         CheckpointDAO checkpointDao, RegistroFuentes registroFuentes) {
        this.usuarioBO = usuarioBO;
        this.fuenteHabilitadaConsulta = fuenteHabilitadaConsulta;
        this.checkpointDao = checkpointDao;
        this.registroFuentes = registroFuentes;
    }

    @Override
    public List<PublicacionOriginal> procesar() {
        List<CategoriaGenerica> intereses = usuarioBO.listarIntereses();
        List<FuenteEfectiva> fuentes = fuenteHabilitadaConsulta.listarEfectivas();

        List<PublicacionOriginal> nuevasTotales = new ArrayList<>();
        for (FuenteEfectiva fuente : fuentes) {
            String nombreFuente = fuente.nombre();
            FuenteAdapter adapter = registroFuentes.obtener(nombreFuente);
            if (adapter == null) {
                continue; // no hay adapter para esta fuente, se omite
            }
            Set<String> codigos = CategoriaFuenteMapper.mapear(intereses, nombreFuente);
            if (codigos.isEmpty()) {
                continue; // sin mapeo para estas categorias, se omite
            }
            nuevasTotales.addAll(procesarFuente(adapter, codigos, maxResultados(nombreFuente)));
        }
        return nuevasTotales;
    }

    // Lee el maximo de resultados de la configuracion de la fuente, con un valor comun como respaldo.
    int maxResultados(String nombreFuente) {
        String claveFuente = "fuente." + nombreFuente + ".consulta_max";
        String valor = ExploradorConfig.obtener(claveFuente,
                ExploradorConfig.obtener("fuente.consulta_max", "50"));
        return Integer.parseInt(valor);
    }

    private List<PublicacionOriginal> procesarFuente(FuenteAdapter adapter, Set<String> codigos, int maxResultados) {
        CheckpointFuente checkpoint = checkpointDao.leer(adapter.nombre());
        List<PublicacionOriginal> recientes = adapter.consultarRecientes(codigos, maxResultados);

        List<PublicacionOriginal> nuevas = new ArrayList<>();
        for (PublicacionOriginal pub : recientes) {
            if (!checkpoint.getIdsVistos().contains(pub.getUrl())) {
                nuevas.add(pub);
            }
        }

        for (PublicacionOriginal pub : nuevas) {
            checkpoint.getIdsVistos().add(pub.getUrl());
        }
        checkpoint.setFechaUltimaConsulta(LocalDateTime.now());
        checkpointDao.escribir(checkpoint);

        return nuevas;
    }
}
