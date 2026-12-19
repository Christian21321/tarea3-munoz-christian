package cl.ufro.biblioteca.validacion;

import java.util.List;

/**
 * Resultado de validar una solicitud de préstamo.
 *
 * @param errores errores encontrados, en el orden de los campos de la cadena
 */
public record ResultadoValidacion(List<ErrorValidacion> errores) {

    public ResultadoValidacion {
        errores = List.copyOf(errores);
    }

    /**
     * Resultado para una cadena que no tiene exactamente 5 campos.
     */
    static ResultadoValidacion cadenaInvalida() {
        return new ResultadoValidacion(
            List.of(new ErrorValidacion(CampoSolicitud.CADENA, MensajesError.CANTIDAD_CAMPOS)));
    }

    public boolean esValido() {
        return errores.isEmpty();
    }

    /**
     * Indica si la solicitud se rechazó por su estructura (cantidad de campos) y no por el
     * contenido de un campo.
     */
    public boolean esCadenaInvalida() {
        return errores.stream().anyMatch(error -> CampoSolicitud.CADENA.equals(error.campo()));
    }
}
