package cl.ufro.biblioteca.validacion;

import cl.ufro.biblioteca.catalogo.CatalogoLibros;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Valida una solicitud de préstamo con el formato
 * {@code codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion}.
 *
 * <p>Cada campo informa como máximo un error (el primero que falla) y los errores se
 * devuelven en el orden de la cadena.
 */
@Component
public class PrestamoValidator {

    private static final int CANTIDAD_CAMPOS = 5;
    // Posición de cada campo dentro de la cadena
    private static final int POS_CODIGO_LIBRO = 0;
    private static final int POS_RUT_USUARIO = 1;
    private static final int POS_TIPO_USUARIO = 2;
    private static final int POS_FECHA_PRESTAMO = 3;
    private static final int POS_FECHA_DEVOLUCION = 4;
    private static final Pattern FORMATO_CODIGO = Pattern.compile("[A-Z]{3}-\\d{4}");
    private static final Pattern FORMATO_FECHA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private final CatalogoLibros catalogo;
    private final Clock reloj;

    public PrestamoValidator(CatalogoLibros catalogo, Clock reloj) {
        this.catalogo = catalogo;
        this.reloj = reloj;
    }

    public ResultadoValidacion validar(String cadena) {
        String[] campos = separarCampos(cadena);
        if (campos.length != CANTIDAD_CAMPOS) {
            return ResultadoValidacion.cadenaInvalida();
        }

        List<ErrorValidacion> errores = new ArrayList<>();
        validarCodigoLibro(campos[POS_CODIGO_LIBRO])
            .ifPresent(mensaje -> errores.add(new ErrorValidacion(CampoSolicitud.CODIGO_LIBRO, mensaje)));
        validarRut(campos[POS_RUT_USUARIO])
            .ifPresent(mensaje -> errores.add(new ErrorValidacion(CampoSolicitud.RUT_USUARIO, mensaje)));

        Optional<TipoUsuario> tipo = TipoUsuario.desdeValor(campos[POS_TIPO_USUARIO]);
        if (tipo.isEmpty()) {
            errores.add(new ErrorValidacion(CampoSolicitud.TIPO_USUARIO, MensajesError.TIPO_USUARIO));
        }

        LocalDate hoy = LocalDate.now(reloj);
        Optional<LocalDate> prestamo = parsearFecha(campos[POS_FECHA_PRESTAMO]);
        if (prestamo.isEmpty()) {
            errores.add(new ErrorValidacion(CampoSolicitud.FECHA_PRESTAMO, MensajesError.FORMATO_FECHA));
        } else if (prestamo.get().isAfter(hoy)) {
            errores.add(new ErrorValidacion(CampoSolicitud.FECHA_PRESTAMO, MensajesError.PRESTAMO_POSTERIOR_A_HOY));
        }
        Optional<LocalDate> prestamoValido = prestamo.filter(fecha -> !fecha.isAfter(hoy));

        Optional<LocalDate> devolucion = parsearFecha(campos[POS_FECHA_DEVOLUCION]);
        if (devolucion.isEmpty()) {
            errores.add(new ErrorValidacion(CampoSolicitud.FECHA_DEVOLUCION, MensajesError.FORMATO_FECHA));
        } else if (prestamoValido.isPresent() && tipo.isPresent()) {
            // Solo se comparan fechas si fecha_prestamo y tipo_usuario son válidos,
            // para no informar errores que en realidad vienen de otro campo.
            validarPlazo(prestamoValido.get(), devolucion.get(), tipo.get())
                .ifPresent(mensaje -> errores.add(new ErrorValidacion(CampoSolicitud.FECHA_DEVOLUCION, mensaje)));
        }

        return new ResultadoValidacion(errores);
    }

    /**
     * Separa la cadena por comas conservando los campos vacíos del final
     * (por ejemplo, {@code "a,b,c,d,"} tiene 5 campos).
     */
    private static String[] separarCampos(String cadena) {
        return cadena == null ? new String[0] : cadena.split(",", -1);
    }

    private Optional<String> validarCodigoLibro(String codigo) {
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            return Optional.of(MensajesError.FORMATO_CODIGO);
        }
        if (!catalogo.existe(codigo)) {
            return Optional.of(MensajesError.CODIGO_NO_ENCONTRADO);
        }
        return Optional.empty();
    }

    private static Optional<String> validarRut(String rut) {
        if (!Rut.tieneFormatoValido(rut)) {
            return Optional.of(MensajesError.FORMATO_RUT);
        }
        if (!Rut.tieneDigitoVerificadorValido(rut)) {
            return Optional.of(MensajesError.DIGITO_VERIFICADOR);
        }
        return Optional.empty();
    }

    private static Optional<String> validarPlazo(LocalDate prestamo, LocalDate devolucion, TipoUsuario tipo) {
        if (!devolucion.isAfter(prestamo)) {
            return Optional.of(MensajesError.DEVOLUCION_NO_POSTERIOR);
        }
        if (ChronoUnit.DAYS.between(prestamo, devolucion) > tipo.plazoMaximoDias()) {
            return Optional.of(MensajesError.PLAZO_EXCEDIDO);
        }
        return Optional.empty();
    }

    /**
     * Convierte una fecha yyyy-MM-dd. Devuelve vacío si el formato no calza o si la fecha
     * no existe en el calendario (por ejemplo, 2026-02-30).
     */
    private static Optional<LocalDate> parsearFecha(String texto) {
        if (!FORMATO_FECHA.matcher(texto).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(texto));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
