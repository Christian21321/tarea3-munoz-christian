package cl.ufro.biblioteca.validacion;

import java.util.regex.Pattern;

/**
 * Utilidades para validar un RUT chileno con formato {@code XX.XXX.XXX-X}.
 */
final class Rut {

    private static final Pattern FORMATO = Pattern.compile("\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]");

    private Rut() {
    }

    static boolean tieneFormatoValido(String rut) {
        return FORMATO.matcher(rut).matches();
    }

    /**
     * Compara el dígito verificador del RUT con el calculado por módulo 11.
     * Supone que el RUT ya tiene un formato válido.
     */
    static boolean tieneDigitoVerificadorValido(String rut) {
        String cuerpo = rut.substring(0, rut.indexOf('-')).replace(".", "");
        char digitoVerificador = rut.charAt(rut.length() - 1);
        return calcularDigitoVerificador(cuerpo) == digitoVerificador;
    }

    /**
     * Calcula el dígito verificador con el algoritmo módulo 11: cada dígito, de derecha a
     * izquierda, se multiplica por la serie 2, 3, 4, 5, 6, 7, 2, 3...
     */
    static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - suma % 11;
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return Character.forDigit(resultado, 10);
    }
}
