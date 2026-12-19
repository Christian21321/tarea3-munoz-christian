package cl.ufro.biblioteca.web;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.biblioteca.catalogo.CatalogoLibros;
import cl.ufro.biblioteca.validacion.PrestamoValidator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(PrestamoController.class)
@Import({PrestamoValidator.class, CatalogoLibros.class, PrestamoControllerTest.RelojFijo.class})
class PrestamoControllerTest {

    private static final String URL = "/api/prestamos/validar";

    @TestConfiguration
    static class RelojFijo {
        @Bean
        Clock reloj() {
            // 20-12-2026 a las 07:20 en Chile (UTC-3) equivale a 10:20 UTC.
            return Clock.fixed(Instant.parse("2026-12-20T10:20:00Z"), ZoneId.of("America/Santiago"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    private ResultActions enviar(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void solicitudValidaRespondeOkConMensaje() throws Exception {
        enviar("""
            { "cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17" }
            """)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valido").value(true))
            .andExpect(jsonPath("$.mensaje").value("Préstamo validado correctamente"))
            .andExpect(jsonPath("$.timestamp").value("2026-12-20T10:20:00Z"))
            .andExpect(jsonPath("$.errores").doesNotExist());
    }

    @Test
    void solicitudConErroresRespondeOkConTodosLosErroresEnOrden() throws Exception {
        enviar("""
            { "cadena": "INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-20" }
            """)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valido").value(false))
            .andExpect(jsonPath("$.errores", hasSize(2)))
            .andExpect(jsonPath("$.errores[0].campo").value("rut_usuario"))
            .andExpect(jsonPath("$.errores[0].mensaje").value("Dígito verificador incorrecto"))
            .andExpect(jsonPath("$.errores[1].campo").value("fecha_devolucion"))
            .andExpect(jsonPath("$.errores[1].mensaje")
                .value("El plazo excede el máximo permitido para el tipo de usuario"))
            .andExpect(jsonPath("$.timestamp").value("2026-12-20T10:20:00Z"))
            .andExpect(jsonPath("$.mensaje").doesNotExist());
    }

    @Test
    void cadenaSinCincoCamposRespondeBadRequest() throws Exception {
        enviar("""
            { "cadena": "INF-0042,20.345.678-6,estudiante" }
            """)
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.valido").value(false))
            .andExpect(jsonPath("$.errores", hasSize(1)))
            .andExpect(jsonPath("$.errores[0].campo").value("cadena"))
            .andExpect(jsonPath("$.errores[0].mensaje").value("La cadena debe contener exactamente 5 campos"))
            .andExpect(jsonPath("$.timestamp").value("2026-12-20T10:20:00Z"));
    }

    @Test
    void cuerpoSinCadenaRespondeBadRequest() throws Exception {
        enviar("{}")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.valido").value(false))
            .andExpect(jsonPath("$.errores[0].campo").value("cadena"));
    }
}
