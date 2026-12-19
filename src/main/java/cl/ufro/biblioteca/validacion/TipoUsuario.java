package cl.ufro.biblioteca.validacion;

import java.util.Arrays;
import java.util.Optional;

/**
 * Tipos de usuario aceptados y su plazo máximo de préstamo en días.
 */
public enum TipoUsuario {

    ESTUDIANTE("estudiante", 7),
    FUNCIONARIO("funcionario", 10),
    DOCENTE("docente", 14);

    private final String valor;
    private final int plazoMaximoDias;

    TipoUsuario(String valor, int plazoMaximoDias) {
        this.valor = valor;
        this.plazoMaximoDias = plazoMaximoDias;
    }

    /**
     * Busca el tipo cuyo valor coincide exactamente (en minúsculas) con el texto recibido.
     */
    public static Optional<TipoUsuario> desdeValor(String valor) {
        return Arrays.stream(values())
            .filter(tipo -> tipo.valor.equals(valor))
            .findFirst();
    }

    public int plazoMaximoDias() {
        return plazoMaximoDias;
    }
}
