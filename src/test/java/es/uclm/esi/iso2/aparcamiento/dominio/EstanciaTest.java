package es.uclm.esi.iso2.aparcamiento.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.aparcamiento.excepciones.EstanciaInvalidaException;
import es.uclm.esi.iso2.aparcamiento.excepciones.FechaNulaException;
import es.uclm.esi.iso2.aparcamiento.excepciones.SalidaAnteriorException;

/**
 * Pruebas de la unidad UP1 (constructor de Estancia): casos que terminan en excepción.
 * Los identificadores (IN01, EU01...) son los del documento ISO2-2026-GrupoB04-Testing-P1.pdf
 * de la pareja 2. Paso 3 realizado por la pareja 3.
 */
class EstanciaTest {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    static LocalDateTime f(String texto) {
        return LocalDateTime.parse(texto, FORMATO);
    }

    // ---------- Casos de valores inválidos (apartado 7, IN01-IN06) ----------

    @Test
    @DisplayName("IN01: entrada nula -> FechaNulaException(entrada)")
    void in01EntradaNula() {
        FechaNulaException e = assertThrows(FechaNulaException.class,
                () -> new Estancia(null, f("24/11/2026 10:45:00")));
        assertTrue(e.getMessage().contains("entrada"));
    }

    @Test
    @DisplayName("IN02: salida nula -> FechaNulaException(salida)")
    void in02SalidaNula() {
        FechaNulaException e = assertThrows(FechaNulaException.class,
                () -> new Estancia(f("24/11/2026 10:00:00"), null));
        assertTrue(e.getMessage().contains("salida"));
    }

    @Test
    @DisplayName("IN03: las dos nulas -> se avisa de la entrada")
    void in03AmbasNulas() {
        FechaNulaException e = assertThrows(FechaNulaException.class, () -> new Estancia(null, null));
        assertTrue(e.getMessage().contains("entrada"));
    }

    @Test
    @DisplayName("IN04: salida 1 s antes -> SalidaAnteriorException")
    void in04SalidaUnSegundoAntes() {
        assertThrows(SalidaAnteriorException.class,
                () -> new Estancia(f("24/11/2026 10:00:00"), f("24/11/2026 09:59:59")));
    }

    @Test
    @DisplayName("IN05: salida 1 min antes -> SalidaAnteriorException")
    void in05SalidaUnMinutoAntes() {
        assertThrows(SalidaAnteriorException.class,
                () -> new Estancia(f("24/11/2026 10:00:00"), f("24/11/2026 09:59:00")));
    }

    @Test
    @DisplayName("IN06: salida un día antes -> SalidaAnteriorException")
    void in06SalidaUnDiaAntes() {
        assertThrows(SalidaAnteriorException.class,
                () -> new Estancia(f("28/02/2028 23:50:00"), f("27/02/2028 23:50:00")));
    }

    // ---------- Casos each use que terminan en excepción (apartado 6) ----------

    @Test
    @DisplayName("EU01: entrada nula -> FechaNulaException(entrada)")
    void eu01() {
        FechaNulaException e = assertThrows(FechaNulaException.class,
                () -> new Estancia(null, f("24/11/2026 10:00:00")));
        assertTrue(e.getMessage().contains("entrada"));
    }

    @Test
    @DisplayName("EU02: salida nula -> FechaNulaException(salida)")
    void eu02() {
        FechaNulaException e = assertThrows(FechaNulaException.class,
                () -> new Estancia(f("24/11/2026 10:00:00"), null));
        assertTrue(e.getMessage().contains("salida"));
    }

    @Test
    @DisplayName("EU03: salida anterior -> SalidaAnteriorException")
    void eu03() {
        assertThrows(SalidaAnteriorException.class,
                () -> new Estancia(f("31/12/2026 23:50:00"), f("29/12/2026 23:20:01")));
    }

    // ---------- Comprobaciones adicionales del objeto válido ----------

    @Test
    @DisplayName("Una estancia válida guarda sus fechas")
    void estanciaValidaGuardaFechas() throws EstanciaInvalidaException {
        LocalDateTime entrada = f("24/11/2026 10:00:00");
        LocalDateTime salida = f("24/11/2026 11:15:00");
        Estancia estancia = new Estancia(entrada, salida);
        assertEquals(entrada, estancia.getEntrada());
        assertEquals(salida, estancia.getSalida());
        assertEquals(75, estancia.getMinutos());
    }

    @Test
    @DisplayName("SG = 1: 30 min 1 s se redondea a 31 min")
    void redondeoHaciaArriba() throws EstanciaInvalidaException {
        Estancia estancia = new Estancia(f("24/11/2026 10:00:00"), f("24/11/2026 10:30:01"));
        assertEquals(31, estancia.getMinutos());
    }
}
