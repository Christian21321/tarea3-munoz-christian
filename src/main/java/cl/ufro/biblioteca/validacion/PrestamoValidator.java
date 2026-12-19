package cl.ufro.biblioteca.validacion;

import cl.ufro.biblioteca.catalogo.CatalogoLibros;
import java.time.Clock;
import org.springframework.stereotype.Component;

/**
 * Valida una solicitud de préstamo con el formato
 * {@code codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion}.
 */
@Component
public class PrestamoValidator {

    private final CatalogoLibros catalogo;
    private final Clock reloj;

    public PrestamoValidator(CatalogoLibros catalogo, Clock reloj) {
        this.catalogo = catalogo;
        this.reloj = reloj;
    }

    public ResultadoValidacion validar(String cadena) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
