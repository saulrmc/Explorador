package explorador.fuentes.bo;

import explorador.fuentes.dao.CheckpointDAO;
import explorador.fuentes.modelo.CheckpointFuente;
import explorador.fuentes.modelo.FuenteEfectiva;
import explorador.fuentes.modelo.PublicacionOriginal;
import explorador.usuario.bo.UsuarioBO;
import explorador.usuario.modelo.CategoriaGenerica;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuentesBOImplTest {

    @Test
    void sinInteresesNoConsultaNingunAdapter() {
        FuenteAdapterFake adapter = new FuenteAdapterFake("arxiv", List.of(publicacion("u1")));
        FuentesBOImpl bo = bo(usuario(), consulta(new FuenteEfectiva("arxiv", false)), new CheckpointFake(), adapter);

        assertTrue(bo.procesar().isEmpty());
        assertEquals(0, adapter.llamadas);
    }

    @Test
    void sinConfiguracionUsaLaFuentePredeterminada() {
        FuenteAdapterFake adapter = new FuenteAdapterFake("arxiv", List.of(publicacion("u1")));
        FuentesBOImpl bo = bo(usuario(CategoriaGenerica.COMPUTACION),
                consulta(new FuenteEfectiva("arxiv", true)), new CheckpointFake(), adapter);

        List<PublicacionOriginal> resultado = bo.procesar();

        assertEquals(1, resultado.size());
        assertEquals(1, adapter.llamadas);
    }

    @Test
    void todasDeshabilitadasNoConsultaNingunAdapter() {
        FuenteAdapterFake adapter = new FuenteAdapterFake("arxiv", List.of(publicacion("u1")));
        FuentesBOImpl bo = bo(usuario(CategoriaGenerica.COMPUTACION), consulta(), new CheckpointFake(), adapter);

        assertTrue(bo.procesar().isEmpty());
        assertEquals(0, adapter.llamadas);
    }

    @Test
    void fuenteHabilitadaSinAdapterSeOmite() {
        FuentesBOImpl bo = new FuentesBOImpl(
                usuario(CategoriaGenerica.COMPUTACION),
                consulta(new FuenteEfectiva("arxiv", false)),
                new CheckpointFake(),
                new RegistroFuentes(List.of()));

        assertTrue(bo.procesar().isEmpty());
    }

    @Test
    void fuenteSinMapeoSeOmite() {
        FuenteAdapterFake adapter = new FuenteAdapterFake("otra", List.of(publicacion("u1")));
        FuentesBOImpl bo = bo(usuario(CategoriaGenerica.COMPUTACION),
                consulta(new FuenteEfectiva("otra", false)), new CheckpointFake(), adapter);

        assertTrue(bo.procesar().isEmpty());
        assertEquals(0, adapter.llamadas);
    }

    @Test
    void registraNuevasYActualizaCheckpoint() {
        CheckpointFake checkpoint = new CheckpointFake();
        FuenteAdapterFake adapter = new FuenteAdapterFake("arxiv",
                List.of(publicacion("u1"), publicacion("u2")));
        FuentesBOImpl bo = bo(usuario(CategoriaGenerica.COMPUTACION),
                consulta(new FuenteEfectiva("arxiv", false)), checkpoint, adapter);

        List<PublicacionOriginal> resultado = bo.procesar();

        assertEquals(List.of("u1", "u2"), resultado.stream().map(PublicacionOriginal::getUrl).toList());
        CheckpointFuente guardado = checkpoint.datos.get("arxiv");
        assertNotNull(guardado);
        assertEquals(Set.of("u1", "u2"), guardado.getIdsVistos());
        assertNotNull(guardado.getFechaUltimaConsulta());
    }

    @Test
    void filtraUrlsYaVistas() {
        CheckpointFake checkpoint = new CheckpointFake();
        CheckpointFuente previo = new CheckpointFuente();
        previo.setNombreFuente("arxiv");
        previo.setIdsVistos(new HashSet<>(Set.of("u1")));
        checkpoint.datos.put("arxiv", previo);

        FuenteAdapterFake adapter = new FuenteAdapterFake("arxiv",
                List.of(publicacion("u1"), publicacion("u2")));
        FuentesBOImpl bo = bo(usuario(CategoriaGenerica.COMPUTACION),
                consulta(new FuenteEfectiva("arxiv", false)), checkpoint, adapter);

        List<PublicacionOriginal> resultado = bo.procesar();

        assertEquals(List.of("u2"), resultado.stream().map(PublicacionOriginal::getUrl).toList());
    }

    @Test
    void maxResultadosUsaConfiguracionPorFuenteYValorComun() {
        FuentesBOImpl bo = new FuentesBOImpl(usuario(), consulta(), new CheckpointFake(), new RegistroFuentes(List.of()));

        assertEquals(50, bo.maxResultados("sin-config"));
        assertEquals(7, bo.maxResultados("fake"));
    }

    private FuentesBOImpl bo(UsuarioBO usuario, FuenteHabilitadaConsulta consulta,
                             CheckpointDAO checkpoint, FuenteAdapter adapter) {
        return new FuentesBOImpl(usuario, consulta, checkpoint, new RegistroFuentes(List.of(adapter)));
    }

    private UsuarioBO usuario(CategoriaGenerica... intereses) {
        return new UsuarioBO() {
            @Override
            public List<CategoriaGenerica> listarIntereses() {
                return List.of(intereses);
            }

            @Override
            public boolean actualizar(String nombre, String correo) {
                return false;
            }
        };
    }

    private FuenteHabilitadaConsulta consulta(FuenteEfectiva... fuentes) {
        return () -> List.of(fuentes);
    }

    private PublicacionOriginal publicacion(String url) {
        PublicacionOriginal publicacion = new PublicacionOriginal();
        publicacion.setTitulo("titulo " + url);
        publicacion.setUrl(url);
        return publicacion;
    }

    private static class CheckpointFake implements CheckpointDAO {
        private final Map<String, CheckpointFuente> datos = new HashMap<>();

        @Override
        public CheckpointFuente leer(String nombreFuente) {
            return datos.computeIfAbsent(nombreFuente, nombre -> {
                CheckpointFuente checkpoint = new CheckpointFuente();
                checkpoint.setNombreFuente(nombre);
                checkpoint.setIdsVistos(new HashSet<>());
                return checkpoint;
            });
        }

        @Override
        public void escribir(CheckpointFuente checkpoint) {
            datos.put(checkpoint.getNombreFuente(), checkpoint);
        }
    }
}
