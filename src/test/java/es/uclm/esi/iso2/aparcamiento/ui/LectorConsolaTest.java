package es.uclm.esi.iso2.aparcamiento.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import es.uclm.esi.iso2.aparcamiento.excepciones.FormatoFechaInvalidoException;

/**
 * Pruebas de la unidad UP2 (LectorConsola): valores del apartado 4 del documento
 * ISO2-2026-GrupoB04-Testing-P1.pdf de la pareja 2 y casos DE-P1 a DE-P4 (apartados 8 y 9).
 * Paso 3 realizado por la pareja 3.
 */
class LectorConsolaTest {

    private static LectorConsola lectorCon(String texto) {
        return new LectorConsola(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
    }

    private final LectorConsola lector = lectorCon("");

    // ---------- parsearFecha: textos válidos ----------

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @DisplayName("parsearFecha con fechas válidas")
    @CsvSource(delimiter = '|', value = {
        "24/11/2026 10:00|2026-11-24T10:00",                 // DE-P2, CE
        "    24/11/2026 10:00      |2026-11-24T10:00",      // CJ: se recortan los espacios
        "29/02/2028 10:00|2028-02-29T10:00",                 // VL: bisiesto
        "24/11/2026 23:59|2026-11-24T23:59"                  // VL: última hora del día
    }, ignoreLeadingAndTrailingWhitespace = false)
    void fechasValidas(String texto, String esperada) throws FormatoFechaInvalidoException {
        assertEquals(LocalDateTime.parse(esperada), lector.parsearFecha(texto));
    }

    // ---------- parsearFecha: nulo, vacío y en blanco (D7 verdadera) ----------

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @DisplayName("DE-P1 (null), DE-P4 (\"\") y solo espacios -> excepción")
    @NullAndEmptySource
    @ValueSource(strings = { "     " })
    void nuloOVacio(String texto) {
        assertThrows(FormatoFechaInvalidoException.class, () -> lector.parsearFecha(texto));
    }

    // ---------- parsearFecha: formato incorrecto (rama catch) ----------

    @ParameterizedTest(name = "\"{0}\"")
    @DisplayName("parsearFecha con textos inválidos -> excepción")
    @ValueSource(strings = {
        "29/02/2026 10:00",      // VL: 2026 no es bisiesto
        "31/04/2026 10:00",      // CJ: abril tiene 30 días
        "24/11/2026 24:00",      // VL: hora fuera de rango
        "00/11/2026 10:00",      // VL: día 0
        "24/13/2026 10:00",      // VL: mes 13
        "2026-11-24 10:00",      // CE: otro formato
        "24/11/26 10:00",        // CE: año con dos cifras
        "24/11/2026",            // CE: falta la hora
        "4/11/2026 10:00",       // CE: día con una cifra
        "24/11/2026 10:00:30",   // CJ: segundos no admitidos
        "abc"                    // DE-P3, CE: texto no numérico
    })
    void textosInvalidos(String texto) {
        assertThrows(FormatoFechaInvalidoException.class, () -> lector.parsearFecha(texto));
    }

    // ---------- leerLinea ----------

    @Test
    @DisplayName("leerLinea devuelve las líneas recortadas y null al acabarse la entrada")
    void leerLinea() {
        LectorConsola l = lectorCon("  hola  \nsalir\n");
        assertEquals("hola", l.leerLinea());
        assertEquals("salir", l.leerLinea());
        assertNull(l.leerLinea());
    }
}
