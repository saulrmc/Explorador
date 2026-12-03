package explorador.publicaciones.bo;

import explorador.fuentes.modelo.PublicacionOriginal;
import explorador.publicaciones.dao.PublicacionDAO;
import explorador.publicaciones.modelo.Publicacion;
import explorador.publicaciones.util.NormalizadorPublicacion;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PublicacionesBOImplTest {

    @Test
    void mismaUrlNoCreaDuplicado() {
        PublicacionDAOFake dao = new PublicacionDAOFake();
        dao.urls.add("u1");
        PublicacionesBOImpl bo = new PublicacionesBOImpl(dao);

        assertTrue(bo.registrar(List.of(original("u1", "Titulo", List.of("Ana")))).isEmpty());
        assertTrue(dao.creadas.isEmpty());
    }

    @Test
    void mismoTituloYAutoresConOtraUrlNoCreaDuplicado() {
        PublicacionDAOFake dao = new PublicacionDAOFake();
        PublicacionesBOImpl bo = new PublicacionesBOImpl(dao);

        assertEquals(1, bo.registrar(List.of(original("u1", "Titulo", List.of("Ana")))).size());
        assertTrue(bo.registrar(List.of(original("u2", "Titulo", List.of("Ana")))).isEmpty());
        assertEquals(1, dao.creadas.size());
    }

    @Test
    void tituloDistintoCreaNuevaPublicacion() {
        PublicacionDAOFake dao = new PublicacionDAOFake();
        PublicacionesBOImpl bo = new PublicacionesBOImpl(dao);

        bo.registrar(List.of(original("u1", "Titulo A", List.of("Ana"))));
        bo.registrar(List.of(original("u2", "Titulo B", List.of("Ana"))));

        assertEquals(2, dao.creadas.size());
    }

    @Test
    void pasaLaClaveNormalizadaAlDao() {
        PublicacionDAOFake dao = new PublicacionDAOFake();
        PublicacionesBOImpl bo = new PublicacionesBOImpl(dao);

        bo.registrar(List.of(original("u1", "Titulo", List.of("Luis", "Ana"))));

        assertEquals(NormalizadorPublicacion.claveNormalizada("Titulo", List.of("Luis", "Ana")), dao.ultimaClave);
    }

    private PublicacionOriginal original(String url, String titulo, List<String> autores) {
        PublicacionOriginal publicacion = new PublicacionOriginal();
        publicacion.setUrl(url);
        publicacion.setTitulo(titulo);
        publicacion.setAutores(autores);
        return publicacion;
    }

    private static class PublicacionDAOFake implements PublicacionDAO {
        private final List<Publicacion> creadas = new ArrayList<>();
        private final Set<String> urls = new HashSet<>();
        private final Set<String> claves = new HashSet<>();
        private String ultimaClave;

        @Override
        public Publicacion crear(PublicacionOriginal modelo, String tituloNormalizado) {
            Publicacion publicacion = new Publicacion();
            publicacion.setId(creadas.size() + 1);
            publicacion.setTitulo(modelo.getTitulo());
            publicacion.setUrl(modelo.getUrl());
            creadas.add(publicacion);
            urls.add(modelo.getUrl());
            if (tituloNormalizado != null && !tituloNormalizado.isBlank()) {
                claves.add(tituloNormalizado);
            }
            ultimaClave = tituloNormalizado;
            return publicacion;
        }

        @Override
        public boolean actualizar(Publicacion modelo) {
            return true;
        }

        @Override
        public boolean eliminar(Integer id) {
            return true;
        }

        @Override
        public Publicacion leer(Integer id) {
            return null;
        }

        @Override
        public List<Publicacion> leerTodos() {
            return new ArrayList<>(creadas);
        }

        @Override
        public boolean existePorUrl(String url) {
            return urls.contains(url);
        }

        @Override
        public boolean existeDuplicado(String url, String tituloNormalizado) {
            return urls.contains(url)
                    || (tituloNormalizado != null && !tituloNormalizado.isBlank()
                    && claves.contains(tituloNormalizado));
        }
    }
}
