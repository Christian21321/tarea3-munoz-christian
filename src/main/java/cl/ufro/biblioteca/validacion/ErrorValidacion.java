package cl.ufro.biblioteca.validacion;

/**
 * Error detectado en un campo de la solicitud de préstamo.
 *
 * @param campo   nombre del campo con error (por ejemplo, {@code rut_usuario})
 * @param mensaje mensaje de error definido por la biblioteca
 */
public record ErrorValidacion(String campo, String mensaje) {
}
