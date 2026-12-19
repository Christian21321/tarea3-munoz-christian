package cl.ufro.biblioteca.validacion;

import cl.ufro.biblioteca.catalogo.CatalogoLibros;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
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

        if (!Rut.tieneFormatoValido(campos[1])) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        } else if (!Rut.tieneDigitoVerificadorValido(campos[1])) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }

        TipoUsuario tipo = TipoUsuario.desdeValor(campos[2]).orElse(null);
        if (tipo == null) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }

        LocalDate prestamo = null;
        if (campos[3].matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            try {
                prestamo = LocalDate.parse(campos[3]);
            } catch (DateTimeParseException e) {
                prestamo = null;
            }
        }
        if (prestamo == null) {
            errores.add(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
        } else if (prestamo.isAfter(LocalDate.now(reloj))) {
            errores.add(new ErrorValidacion("fecha_prestamo",
                "La fecha de préstamo no puede ser posterior a la fecha actual"));
            prestamo = null;
        }

        LocalDate devolucion = null;
        if (campos[4].matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            try {
                devolucion = LocalDate.parse(campos[4]);
            } catch (DateTimeParseException e) {
                devolucion = null;
            }
        }
        if (devolucion == null) {
            errores.add(new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
        } else if (prestamo != null && tipo != null) {
            if (!devolucion.isAfter(prestamo)) {
                errores.add(new ErrorValidacion("fecha_devolucion",
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            } else {
                long dias = ChronoUnit.DAYS.between(prestamo, devolucion);
                if (dias > tipo.plazoMaximoDias()) {
                    errores.add(new ErrorValidacion("fecha_devolucion",
                        "El plazo excede el máximo permitido para el tipo de usuario"));
                }
            }
        }

        return new ResultadoValidacion(errores);
    }
}
