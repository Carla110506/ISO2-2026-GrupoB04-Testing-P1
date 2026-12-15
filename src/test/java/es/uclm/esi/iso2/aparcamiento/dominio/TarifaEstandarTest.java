package es.uclm.esi.iso2.aparcamiento.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import es.uclm.esi.iso2.aparcamiento.excepciones.EstanciaInvalidaException;

/**
 * Pruebas de la unidad UP1 (Estancia + TarifaEstandar.calcularCoste): casos que calculan un coste.
 * Cada fila es: caso, entrada, salida, minutos facturables, coste esperado (EUR).
 * Los identificadores son los del documento ISO2-2026-GrupoB04-Testing-P1.pdf de la pareja 2.
 * Paso 3 realizado por la pareja 3.
 */
class TarifaEstandarTest {

    private final CalculadoraTarifa tarifa = new TarifaEstandar();

    private void comprobar(String entrada, String salida, long minutos, String coste)
            throws EstanciaInvalidaException {
        Estancia estancia = new Estancia(EstanciaTest.f(entrada), EstanciaTest.f(salida));
        assertEquals(minutos, estancia.getMinutos(), "minutos facturables");
        // BigDecimal con escala 2: "20.00" no es igual que "20.0", por eso se compara con 2 decimales
        assertEquals(new BigDecimal(coste), tarifa.calcularCoste(estancia), "coste");
    }

    // ---------- Apartado 6: each use (casos válidos EU04-EU12) ----------

    @ParameterizedTest(name = "{0}: {1} -> {2} = {3} min, {4} EUR")
    @DisplayName("Each use")
    @CsvSource({
        "EU04, 28/02/2028 23:50:00, 28/02/2029 00:20:00, 525630, 7301.50",
        "EU05, 24/11/2026 10:00:00, 24/11/2026 10:31:00, 31, 0.05",
        "EU06, 31/12/2026 23:50:00, 01/01/2027 06:29:01, 400, 18.50",
        "EU07, 28/02/2028 23:50:00, 01/03/2028 06:30:00, 1840, 40.00",
        "EU08, 24/11/2026 10:00:00, 26/11/2026 16:41:00, 3281, 60.00",
        "EU09, 31/12/2026 23:50:00, 01/01/2027 06:59:00, 429, 19.95",
        "EU10, 28/02/2028 23:50:00, 29/02/2028 07:00:59, 431, 20.00",
        "EU11, 24/11/2026 10:00:00, 25/11/2026 17:11:00, 1871, 40.00",
        "EU12, 31/12/2026 23:50:00, 01/01/2027 23:49:01, 1440, 20.00"
    })
    void eachUse(String caso, String entrada, String salida, long minutos, String coste)
            throws EstanciaInvalidaException {
        comprobar(entrada, salida, minutos, coste);
    }

    // ---------- Apartado 7: pairwise (casos válidos PW01-PW48) ----------
    // Incluye los casos de cobertura de decisiones y MC/DC de UP1 (apartados 8 y 9): PW01, PW02 y PW41.

    @ParameterizedTest(name = "{0}: {1} -> {2} = {3} min, {4} EUR")
    @DisplayName("Pairwise")
    @CsvSource({
        "PW01, 24/11/2026 10:00:00, 24/11/2026 10:00:00, 0, 0.00",
        "PW02, 31/12/2026 23:50:00, 01/01/2027 23:50:01, 1441, 20.05",
        "PW03, 28/02/2028 23:50:00, 01/03/2028 23:50:59, 2881, 40.05",
        "PW04, 24/11/2026 10:00:00, 24/11/2027 10:00:01, 525601, 7300.05",
        "PW05, 31/12/2026 23:50:00, 31/12/2026 23:51:59, 2, 0.00",
        "PW06, 28/02/2028 23:50:00, 29/02/2028 23:51:00, 1441, 20.05",
        "PW07, 24/11/2026 10:00:00, 26/11/2026 10:01:01, 2882, 40.10",
        "PW08, 31/12/2026 23:50:00, 31/12/2027 23:51:00, 525601, 7300.05",
        "PW09, 28/02/2028 23:50:00, 29/02/2028 00:19:01, 30, 0.00",
        "PW10, 24/11/2026 10:00:00, 25/11/2026 10:29:59, 1470, 21.50",
        "PW11, 31/12/2026 23:50:00, 03/01/2027 00:19:00, 2909, 41.45",
        "PW12, 28/02/2028 23:50:00, 28/02/2029 00:19:59, 525630, 7301.50",
        "PW13, 24/11/2026 10:00:00, 24/11/2026 10:30:00, 30, 0.00",
        "PW14, 31/12/2026 23:50:00, 02/01/2027 00:20:01, 1471, 21.55",
        "PW15, 28/02/2028 23:50:00, 02/03/2028 00:20:59, 2911, 41.55",
        "PW16, 24/11/2026 10:00:00, 24/11/2027 10:30:00, 525630, 7301.50",
        "PW17, 31/12/2026 23:50:00, 01/01/2027 00:21:01, 32, 0.10",
        "PW18, 28/02/2028 23:50:00, 01/03/2028 00:21:59, 1472, 21.60",
        "PW19, 24/11/2026 10:00:00, 26/11/2026 10:31:00, 2911, 41.55",
        "PW20, 31/12/2026 23:50:00, 01/01/2028 00:21:01, 525632, 7301.60",
        "PW21, 28/02/2028 23:50:00, 29/02/2028 06:29:59, 400, 18.50",
        "PW22, 24/11/2026 10:00:00, 25/11/2026 16:39:00, 1839, 39.95",
        "PW23, 31/12/2026 23:50:00, 03/01/2027 06:29:01, 3280, 60.00",
        "PW24, 28/02/2028 23:50:00, 28/02/2029 06:29:59, 526000, 7320.00",
        "PW25, 24/11/2026 10:00:00, 24/11/2026 16:40:00, 400, 18.50",
        "PW26, 31/12/2026 23:50:00, 02/01/2027 06:30:01, 1841, 40.00",
        "PW27, 28/02/2028 23:50:00, 02/03/2028 06:30:59, 3281, 60.00",
        "PW28, 24/11/2026 10:00:00, 24/11/2027 16:40:00, 526000, 7320.00",
        "PW29, 31/12/2026 23:50:00, 01/01/2027 06:31:01, 402, 18.60",
        "PW30, 28/02/2028 23:50:00, 01/03/2028 06:31:59, 1842, 40.00",
        "PW31, 24/11/2026 10:00:00, 26/11/2026 16:41:00, 3281, 60.00",
        "PW32, 31/12/2026 23:50:00, 01/01/2028 06:31:01, 526002, 7320.00",
        "PW33, 28/02/2028 23:50:00, 29/02/2028 06:59:59, 430, 20.00",
        "PW34, 24/11/2026 10:00:00, 25/11/2026 17:09:00, 1869, 40.00",
        "PW35, 31/12/2026 23:50:00, 03/01/2027 06:59:01, 3310, 60.00",
        "PW36, 28/02/2028 23:50:00, 28/02/2029 06:59:59, 526030, 7320.00",
        "PW37, 24/11/2026 10:00:00, 24/11/2026 17:10:00, 430, 20.00",
        "PW38, 31/12/2026 23:50:00, 02/01/2027 07:00:01, 1871, 40.00",
        "PW39, 28/02/2028 23:50:00, 02/03/2028 07:00:59, 3311, 60.00",
        "PW40, 24/11/2026 10:00:00, 24/11/2027 17:10:00, 526030, 7320.00",
        "PW41, 31/12/2026 23:50:00, 01/01/2027 07:01:01, 432, 20.00",
        "PW42, 28/02/2028 23:50:00, 01/03/2028 07:01:59, 1872, 40.00",
        "PW43, 24/11/2026 10:00:00, 26/11/2026 17:11:00, 3311, 60.00",
        "PW44, 31/12/2026 23:50:00, 01/01/2028 07:01:01, 526032, 7320.00",
        "PW45, 28/02/2028 23:50:00, 29/02/2028 23:49:59, 1440, 20.00",
        "PW46, 24/11/2026 10:00:00, 26/11/2026 09:59:00, 2879, 40.00",
        "PW47, 31/12/2026 23:50:00, 03/01/2027 23:49:01, 4320, 60.00",
        "PW48, 28/02/2028 23:50:00, 28/02/2029 23:49:59, 527040, 7320.00"
    })
    void pairwise(String caso, String entrada, String salida, long minutos, String coste)
            throws EstanciaInvalidaException {
        comprobar(entrada, salida, minutos, coste);
    }

    // ---------- Apartado 4: conjetura de errores CJ-1 ----------

    @Test
    @DisplayName("CJ-1: calcularCoste(null) lanza NullPointerException")
    void cj1EstanciaNula() {
        assertThrows(NullPointerException.class, () -> tarifa.calcularCoste(null));
    }
}
