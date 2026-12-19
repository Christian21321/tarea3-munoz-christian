package cl.ufro.biblioteca.web;

import cl.ufro.biblioteca.validacion.ErrorValidacion;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Respuesta del endpoint de validación. Los campos nulos no se envían, así la respuesta
 * exitosa solo trae {@code mensaje} y la fallida solo trae {@code errores}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaValidacion(boolean valido, String mensaje, List<ErrorValidacion> errores, String timestamp) {

    static final String MENSAJE_EXITO = "Préstamo validado correctamente";

    static RespuestaValidacion exitosa(String timestamp) {
        return new RespuestaValidacion(true, MENSAJE_EXITO, null, timestamp);
    }

    static RespuestaValidacion fallida(List<ErrorValidacion> errores, String timestamp) {
        return new RespuestaValidacion(false, null, errores, timestamp);
    }
}
