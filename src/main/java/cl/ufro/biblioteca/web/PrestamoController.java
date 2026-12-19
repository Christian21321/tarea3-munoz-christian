package cl.ufro.biblioteca.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    @PostMapping("/validar")
    public ResponseEntity<RespuestaValidacion> validar(@RequestBody SolicitudValidacion solicitud) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
