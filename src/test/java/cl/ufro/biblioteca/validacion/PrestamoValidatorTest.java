package cl.ufro.biblioteca.validacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cl.ufro.biblioteca.catalogo.CatalogoLibros;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PrestamoValidatorTest {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    /** "Hoy" queda fijo para que las pruebas no dependan del día en que se ejecutan. */
    private static final LocalDate HOY = LocalDate.of(2026, 12, 20);

    private static final String SOLICITUD_VALIDA = "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17";

    private PrestamoValidator validator;

    @BeforeEach
    void setUp() {
        Clock reloj = Clock.fixed(HOY.atTime(12, 0).atZone(ZONA).toInstant(), ZONA);
        validator = new PrestamoValidator(new CatalogoLibros(), reloj);
    }

    private static String solicitud(String codigo, String rut, String tipo, String prestamo, String devolucion) {
        return String.join(",", codigo, rut, tipo, prestamo, devolucion);
    }

    private void assertValida(String cadena) {
        ResultadoValidacion resultado = validator.validar(cadena);
        assertTrue(resultado.esValido(), () -> "Se esperaba una solicitud válida, errores: " + resultado.errores());
    }

    private void assertErrores(String cadena, ErrorValidacion... esperados) {
        assertEquals(List.of(esperados), validator.validar(cadena).errores(),
            () -> "Errores inesperados para la cadena: " + cadena);
    }

    private void assertUnicoError(String cadena, String campo, String mensaje) {
        assertErrores(cadena, new ErrorValidacion(campo, mensaje));
    }

    @Nested
    @DisplayName("Cadena de la solicitud")
    class EstructuraCadena {

        private static final String MENSAJE = "La cadena debe contener exactamente 5 campos";

        @Test
        void solicitudDelEnunciadoEsValida() {
            assertValida(SOLICITUD_VALIDA);
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "INF-0042,20.345.678-6,estudiante,2026-11-10",
            "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra",
            "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,",
            "INF-0042;20.345.678-6;estudiante;2026-11-10;2026-11-17",
            ""
        })
        void cadenaSinExactamenteCincoCamposEsInvalida(String cadena) {
            assertUnicoError(cadena, "cadena", MENSAJE);
        }

        @Test
        void cadenaNulaEsInvalida() {
            assertUnicoError(null, "cadena", MENSAJE);
        }
    }

    @Nested
    @DisplayName("Regla 1: codigo_libro")
    class ReglaCodigoLibro {

        @ParameterizedTest
        @ValueSource(strings = {"INF-0001", "INF-0042", "MAT-0107", "FIS-0230", "QUI-0015", "HIS-0500"})
        void codigoDelCatalogoEsValido(String codigo) {
            assertValida(solicitud(codigo, "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"inf-0042", "IN-0042", "INFO-0042", "INF0042", "INF-042", "INF-00421", "INF-00A2", ""})
        void codigoConFormatoIncorrectoEsInvalido(String codigo) {
            assertUnicoError(solicitud(codigo, "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17"),
                "codigo_libro", "Formato de código no válido");
        }

        @ParameterizedTest
        @ValueSource(strings = {"INF-9999", "ABC-1234"})
        void codigoQueNoEstaEnElCatalogoEsInvalido(String codigo) {
            assertUnicoError(solicitud(codigo, "20.345.678-6", "estudiante", "2026-11-10", "2026-11-17"),
                "codigo_libro", "Código no encontrado en el catálogo");
        }
    }

    @Nested
    @DisplayName("Regla 2: rut_usuario")
    class ReglaRutUsuario {

        @ParameterizedTest
        @ValueSource(strings = {"20.345.678-6", "16.543.210-K", "19.876.543-0", "12.345.678-5"})
        void rutConDigitoVerificadorCorrectoEsValido(String rut) {
            assertValida(solicitud("INF-0042", rut, "estudiante", "2026-11-10", "2026-11-17"));
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "20345678-6", "20.345.678-k", "20.345.6786", "2.345.678-6", "20.345.678-",
            "20.345.678-66", "AB.CDE.FGH-1", "20.345.678 6", ""
        })
        void rutConFormatoIncorrectoEsInvalido(String rut) {
            assertUnicoError(solicitud("INF-0042", rut, "estudiante", "2026-11-10", "2026-11-17"),
                "rut_usuario", "Formato de RUT no válido");
        }

        @ParameterizedTest
        @ValueSource(strings = {"20.345.678-5", "16.543.210-1", "19.876.543-K", "12.345.678-0"})
        void rutConDigitoVerificadorIncorrectoEsInvalido(String rut) {
            assertUnicoError(solicitud("INF-0042", rut, "estudiante", "2026-11-10", "2026-11-17"),
                "rut_usuario", "Dígito verificador incorrecto");
        }
    }

    @Nested
    @DisplayName("Regla 3: tipo_usuario")
    class ReglaTipoUsuario {

        @ParameterizedTest
        @ValueSource(strings = {"estudiante", "docente", "funcionario"})
        void tipoAceptadoEsValido(String tipo) {
            assertValida(solicitud("INF-0042", "20.345.678-6", tipo, "2026-11-10", "2026-11-17"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"Estudiante", "DOCENTE", "alumno", "administrativo", " docente", ""})
        void tipoNoAceptadoEsInvalido(String tipo) {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", tipo, "2026-11-10", "2026-11-17"),
                "tipo_usuario", "Tipo de usuario no válido");
        }
    }

    @Nested
    @DisplayName("Regla 4: fecha_prestamo")
    class ReglaFechaPrestamo {

        @ParameterizedTest
        @CsvSource({
            "2026-12-20, 2026-12-27",   // hoy
            "2026-11-10, 2026-11-17",   // fecha pasada
            "2024-02-29, 2024-03-07"    // 29 de febrero de un año bisiesto
        })
        void fechaExistenteYNoPosteriorAHoyEsValida(String prestamo, String devolucion) {
            assertValida(solicitud("INF-0042", "20.345.678-6", "estudiante", prestamo, devolucion));
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "2026-02-30", "2025-02-29", "2026-13-01", "2026-11-31", "2026-00-10",
            "10-11-2026", "2026/11/10", "2026-1-10", "20261110", "+2026-11-10", ""
        })
        void fechaConFormatoIncorrectoOInexistenteEsInvalida(String prestamo) {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "estudiante", prestamo, "2026-11-17"),
                "fecha_prestamo", "Formato de fecha no válido");
        }

        @ParameterizedTest
        @ValueSource(strings = {"2026-12-21", "2027-01-05"})
        void fechaPosteriorAHoyEsInvalida(String prestamo) {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "estudiante", prestamo, "2027-01-06"),
                "fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual");
        }
    }

    @Nested
    @DisplayName("Regla 5: fecha_devolucion")
    class ReglaFechaDevolucion {

        private static final String POSTERIOR = "La fecha de devolución debe ser posterior a la fecha de préstamo";
        private static final String PLAZO = "El plazo excede el máximo permitido para el tipo de usuario";

        @Test
        void fechaPosteriorAlPrestamoEsValida() {
            assertValida(solicitud("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", "2026-11-11"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"2026-11-31", "2026-02-30", "17-11-2026", "2026-11-17T00:00", ""})
        void fechaConFormatoIncorrectoOInexistenteEsInvalida(String devolucion) {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", devolucion),
                "fecha_devolucion", "Formato de fecha no válido");
        }

        @ParameterizedTest
        @ValueSource(strings = {"2026-11-10", "2026-11-09", "2025-11-17"})
        void fechaIgualOAnteriorAlPrestamoEsInvalida(String devolucion) {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "estudiante", "2026-11-10", devolucion),
                "fecha_devolucion", POSTERIOR);
        }

        @ParameterizedTest(name = "{0}: {1} días está dentro del plazo")
        @CsvSource({
            "estudiante, 7, 2026-11-17",
            "funcionario, 10, 2026-11-20",
            "docente, 14, 2026-11-24"
        })
        void plazoMaximoDelTipoDeUsuarioEsValido(String tipo, int dias, String devolucion) {
            assertValida(solicitud("INF-0042", "20.345.678-6", tipo, "2026-11-10", devolucion));
        }

        @ParameterizedTest(name = "{0}: {1} días excede el plazo")
        @CsvSource({
            "estudiante, 8, 2026-11-18",
            "funcionario, 11, 2026-11-21",
            "docente, 15, 2026-11-25",
            "estudiante, 51, 2026-12-31"
        })
        void plazoExcedidoEsInvalido(String tipo, int dias, String devolucion) {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", tipo, "2026-11-10", devolucion),
                "fecha_devolucion", PLAZO);
        }

        @Test
        void plazoSeCalculaEnDiasCorridosEntreMeses() {
            assertValida(solicitud("INF-0042", "20.345.678-6", "docente", "2026-02-20", "2026-03-06"));
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "docente", "2026-02-20", "2026-03-07"),
                "fecha_devolucion", PLAZO);
        }

        @Test
        void siFechaPrestamoTieneFormatoInvalidoSoloSeValidaElFormato() {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "estudiante", "2026-02-30", "2026-01-01"),
                "fecha_prestamo", "Formato de fecha no válido");
        }

        @Test
        void siFechaPrestamoEsPosteriorAHoySoloSeValidaElFormato() {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "estudiante", "2027-01-10", "2027-01-05"),
                "fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual");
        }

        @Test
        void siTipoUsuarioEsInvalidoSoloSeValidaElFormato() {
            assertUnicoError(solicitud("INF-0042", "20.345.678-6", "alumno", "2026-11-01", "2026-12-15"),
                "tipo_usuario", "Tipo de usuario no válido");
        }

        @Test
        void conFechaPrestamoInvalidaIgualSeReportaElFormatoDeLaDevolucion() {
            assertErrores(solicitud("INF-0042", "20.345.678-6", "estudiante", "2026-02-30", "2026-02-31"),
                new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"),
                new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
        }
    }

    @Nested
    @DisplayName("Solicitudes con varios errores")
    class VariosErrores {

        @Test
        void seReportanLosErroresEnElOrdenDeLaCadena() {
            assertErrores("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-20",
                new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                new ErrorValidacion("fecha_devolucion",
                    "El plazo excede el máximo permitido para el tipo de usuario"));
        }

        @Test
        void cadaCampoReportaSoloSuPrimerError() {
            assertErrores("inf-9999,20345678-5,alumno,2026-02-30,2026-02-31",
                new ErrorValidacion("codigo_libro", "Formato de código no válido"),
                new ErrorValidacion("rut_usuario", "Formato de RUT no válido"),
                new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"),
                new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"),
                new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
        }
    }
}
