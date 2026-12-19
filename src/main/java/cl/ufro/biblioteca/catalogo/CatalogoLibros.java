package cl.ufro.biblioteca.catalogo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Catálogo de libros de la biblioteca, cargado una sola vez desde
 * {@code src/main/resources/libros.csv} (columnas {@code codigo,titulo}).
 */
@Component
public class CatalogoLibros {

    private static final String ARCHIVO = "libros.csv";
    /** Cada línea se separa en dos partes: el código y el resto (título). */
    private static final int PARTES_POR_LINEA = 2;

    private final Set<String> codigos;

    public CatalogoLibros() {
        this.codigos = leerCodigos(new ClassPathResource(ARCHIVO));
    }

    public boolean existe(String codigo) {
        return codigos.contains(codigo);
    }

    private static Set<String> leerCodigos(ClassPathResource archivo) {
        try {
            return archivo.getContentAsString(StandardCharsets.UTF_8)
                .lines()
                .skip(1) // encabezado
                .filter(linea -> !linea.isBlank())
                .map(linea -> linea.split(",", PARTES_POR_LINEA)[0].strip())
                .collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el catálogo " + ARCHIVO, e);
        }
    }
}
