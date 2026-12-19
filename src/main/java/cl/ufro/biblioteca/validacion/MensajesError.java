package cl.ufro.biblioteca.validacion;

/**
 * Mensajes de error obligatorios del enunciado. Deben coincidir exactamente, incluidas
 * mayúsculas y tildes.
 */
public final class MensajesError {

    public static final String CANTIDAD_CAMPOS = "La cadena debe contener exactamente 5 campos";
    public static final String FORMATO_CODIGO = "Formato de código no válido";
    public static final String CODIGO_NO_ENCONTRADO = "Código no encontrado en el catálogo";
    public static final String FORMATO_RUT = "Formato de RUT no válido";
    public static final String DIGITO_VERIFICADOR = "Dígito verificador incorrecto";
    public static final String TIPO_USUARIO = "Tipo de usuario no válido";
    public static final String FORMATO_FECHA = "Formato de fecha no válido";
    public static final String PRESTAMO_POSTERIOR_A_HOY =
        "La fecha de préstamo no puede ser posterior a la fecha actual";
    public static final String DEVOLUCION_NO_POSTERIOR =
        "La fecha de devolución debe ser posterior a la fecha de préstamo";
    public static final String PLAZO_EXCEDIDO =
        "El plazo excede el máximo permitido para el tipo de usuario";

    private MensajesError() {
    }
}
