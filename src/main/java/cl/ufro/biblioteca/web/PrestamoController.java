package cl.ufro.biblioteca.web;

import cl.ufro.biblioteca.validacion.PrestamoValidator;
import cl.ufro.biblioteca.validacion.ResultadoValidacion;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint que valida una solicitud de préstamo.
 */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator validator;
    private final Clock reloj;

    public PrestamoController(PrestamoValidator validator, Clock reloj) {
        this.validator = validator;
        this.reloj = reloj;
    }

    /**
     * Responde 200 con el resultado de las 5 reglas, o 400 si la cadena no tiene
     * exactamente 5 campos.
     */
    @PostMapping("/validar")
    public ResponseEntity<RespuestaValidacion> validar(@RequestBody SolicitudValidacion solicitud) {
        ResultadoValidacion resultado = validator.validar(solicitud.cadena());
        String timestamp = Instant.now(reloj).truncatedTo(ChronoUnit.SECONDS).toString();

        if (resultado.esValido()) {
            return ResponseEntity.ok(RespuestaValidacion.exitosa(timestamp));
        }
        HttpStatus estado = resultado.esCadenaInvalida() ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return ResponseEntity.status(estado).body(RespuestaValidacion.fallida(resultado.errores(), timestamp));
    }
}
