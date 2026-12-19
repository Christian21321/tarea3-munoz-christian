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

        if (!campos[1].matches("[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}-[0-9K]")) {
            errores.add(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        } else {
            String numero = campos[1].substring(0, 10).replace(".", "");
            int suma = 0;
            int multiplicador = 2;
            for (int i = numero.length() - 1; i >= 0; i--) {
                suma += (numero.charAt(i) - '0') * multiplicador;
                multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
            }
            int resto = 11 - suma % 11;
            char dv = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
            if (campos[1].charAt(11) != dv) {
                errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
            }
        }

        if (!campos[2].equals("estudiante") && !campos[2].equals("docente") && !campos[2].equals("funcionario")) {
            errores.add(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }
        boolean tipoValido = errores.isEmpty() || !errores.get(errores.size() - 1).campo().equals("tipo_usuario");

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
        } else if (prestamo != null && tipoValido) {
            if (!devolucion.isAfter(prestamo)) {
                errores.add(new ErrorValidacion("fecha_devolucion",
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            } else {
                long dias = ChronoUnit.DAYS.between(prestamo, devolucion);
                int maximo = campos[2].equals("estudiante") ? 7 : campos[2].equals("funcionario") ? 10 : 14;
                if (dias > maximo) {
                    errores.add(new ErrorValidacion("fecha_devolucion",
                        "El plazo excede el máximo permitido para el tipo de usuario"));
                }
            }
        }

        return new ResultadoValidacion(errores);
    }
}
