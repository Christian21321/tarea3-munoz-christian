package cl.ufro.biblioteca.validacion;

import java.util.regex.Pattern;

/**
 * Utilidades para validar un RUT chileno con formato {@code XX.XXX.XXX-X}.
 */
final class Rut {

    private static final Pattern FORMATO = Pattern.compile("\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]");

    /** Divisor del algoritmo módulo 11. */
    private static final int MODULO = 11;
    /** La serie de multiplicadores va de 2 a 7 y luego vuelve a empezar. */
    private static final int MULTIPLICADOR_INICIAL = 2;
    private static final int MULTIPLICADOR_MAXIMO = 7;
    /** Resultados del cálculo que no son un dígito: 11 equivale a 0 y 10 equivale a K. */
    private static final int RESULTADO_CERO = 11;
    private static final int RESULTADO_K = 10;
    private static final int BASE_DECIMAL = 10;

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
        int multiplicador = MULTIPLICADOR_INICIAL;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == MULTIPLICADOR_MAXIMO) ? MULTIPLICADOR_INICIAL : (multiplicador + 1);
        }
        int resultado = MODULO - (suma % MODULO);
        if (resultado == RESULTADO_CERO) {
            return '0';
        }
        if (resultado == RESULTADO_K) {
            return 'K';
        }
        return Character.forDigit(resultado, BASE_DECIMAL);
    }
}
