package cl.ufro.biblioteca.catalogo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Catálogo de libros de la biblioteca, cargado desde {@code libros.csv}.
 */
@Component
public class CatalogoLibros {

    private final Set<String> codigos = new HashSet<>();

    public CatalogoLibros() {
        try (InputStream in = getClass().getResourceAsStream("/libros.csv");
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            reader.readLine();
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (!linea.isBlank()) {
                    codigos.add(linea.split(",")[0]);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer libros.csv", e);
        }
    }

    public boolean existe(String codigo) {
        return codigos.contains(codigo);
    }
}
