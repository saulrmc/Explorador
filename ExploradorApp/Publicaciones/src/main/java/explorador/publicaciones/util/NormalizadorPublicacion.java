package explorador.publicaciones.util;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class NormalizadorPublicacion {

    private NormalizadorPublicacion() {
    }

    // Normaliza titulo + autores para comparar duplicados (mismo contenido, distinta fuente/url)
    public static String claveNormalizada(String titulo, List<String> autores) {
        String tituloNorm = normalizarTexto(titulo);
        List<String> autoresNorm = normalizarAutores(autores);
        if (tituloNorm == null && autoresNorm.isEmpty()) {
            return null;
        }
        String autoresJoin = String.join("|", autoresNorm);
        if (tituloNorm == null) return autoresJoin;
        if (autoresJoin.isEmpty()) return tituloNorm;
        return tituloNorm + "||" + autoresJoin;
    }

    private static String normalizarTexto(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim().toLowerCase(Locale.ROOT);
        // quitar acentos/diacriticos
        limpio = Normalizer.normalize(limpio, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        // colapsar espacios
        limpio = limpio.replaceAll("\\s+", " ");
        if (limpio.isBlank()) return null;
        return limpio;
    }

    private static List<String> normalizarAutores(List<String> autores) {
        if (autores == null || autores.isEmpty()) {
            return List.of();
        }
        List<String> normalizados = new ArrayList<>();
        for (String autor : autores) {
            String n = normalizarTexto(autor);
            if (n != null) {
                normalizados.add(n);
            }
        }
        normalizados.sort(Comparator.naturalOrder());
        return normalizados;
    }
}
