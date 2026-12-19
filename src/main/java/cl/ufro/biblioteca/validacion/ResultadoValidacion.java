package cl.ufro.biblioteca.validacion;

import java.util.List;

/**
 * Resultado de validar una solicitud de préstamo.
 *
 * @param errores errores encontrados, en el orden de los campos de la cadena
 */
public record ResultadoValidacion(List<ErrorValidacion> errores) {

    public boolean esValido() {
        return errores.isEmpty();
    }
}
