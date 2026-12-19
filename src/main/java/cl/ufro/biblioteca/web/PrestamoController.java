package cl.ufro.biblioteca.web;

import cl.ufro.biblioteca.validacion.PrestamoValidator;
import cl.ufro.biblioteca.validacion.ResultadoValidacion;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator validator;
    private final Clock reloj;

    public PrestamoController(PrestamoValidator validator, Clock reloj) {
        this.validator = validator;
        this.reloj = reloj;
    }

    @PostMapping("/validar")
    public ResponseEntity<RespuestaValidacion> validar(@RequestBody SolicitudValidacion solicitud) {
        ResultadoValidacion resultado = validator.validar(solicitud.cadena());
        String timestamp = Instant.now(reloj).truncatedTo(ChronoUnit.SECONDS).toString();
        if (resultado.esValido()) {
            return ResponseEntity.ok(new RespuestaValidacion(true, "Préstamo validado correctamente", null, timestamp));
        }
        if (resultado.errores().get(0).campo().equals("cadena")) {
            return ResponseEntity.badRequest().body(new RespuestaValidacion(false, null, resultado.errores(), timestamp));
        }
        return ResponseEntity.ok(new RespuestaValidacion(false, null, resultado.errores(), timestamp));
    }
}
