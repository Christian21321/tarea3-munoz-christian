package cl.ufro.biblioteca.validacion;

import cl.ufro.biblioteca.catalogo.CatalogoLibros;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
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
        List<ErrorValidacion> errores = new ArrayList<>();
        if (cadena == null || cadena.split(",", -1).length != 5) {
            errores.add(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));
            return new ResultadoValidacion(errores);
        }
        String[] campos = cadena.split(",", -1);

        if (!campos[0].matches("[A-Z]{3}-[0-9]{4}")) {
            errores.add(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
        } else if (!catalogo.existe(campos[0])) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }

        return new ResultadoValidacion(errores);
    }
}
