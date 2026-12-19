package cl.ufro.biblioteca.web;

/**
 * Cuerpo de la solicitud del endpoint de validación.
 *
 * @param cadena solicitud de préstamo con 5 campos separados por coma
 */
public record SolicitudValidacion(String cadena) {
}
