package explorador.fuentes.modelo;

/**
 * Fuente que efectivamente se usara en una consulta.
 * porDefecto indica que no hay configuracion del usuario y se aplico la fuente predeterminada.
 */
public record FuenteEfectiva(String nombre, boolean porDefecto) {
}
