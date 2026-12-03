package es.uclm.esi.iso2.aparcamiento.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import es.uclm.esi.iso2.aparcamiento.dominio.TarifaEstandar;

/**
 * Pruebas de la unidad UP3 (ControladorAparcamiento): casos DE-C1 y DE-C2 (apartados 8 y 9)
 * y valores de "linea" del apartado 4 del documento ISO2-2026-GrupoB04-Testing-P1.pdf.
 * Se simula el teclado con un ByteArrayInputStream y se captura la pantalla.
 * Paso 3 realizado por la pareja 3.
 */
class ControladorAparcamientoTest {

    private ByteArrayOutputStream buffer;

    private ControladorAparcamiento controladorCon(String teclado) {
        buffer = new ByteArrayOutputStream();
        LectorConsola lector = new LectorConsola(
                new ByteArrayInputStream(teclado.getBytes(StandardCharsets.UTF_8)));
        PantallaConsola pantalla = new PantallaConsola(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        return new ControladorAparcamiento(lector, pantalla, new TarifaEstandar());
    }

    private String salida() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("DE-C1: error de formato, un coste, una salida anterior y 'salir'")
    void deC1() {
        String teclado = String.join("\n",
                "abc",                 // formato inválido: error y vuelve a preguntar
                "24/11/2026 10:00",    // entrada
                "24/11/2026 11:15",    // salida -> 75 min, 2,25 EUR
                "24/11/2026 11:15",    // entrada
                "24/11/2026 10:00",    // salida anterior -> error
                "salir") + "\n";
        controladorCon(teclado).ejecutar();
        String s = salida();
        assertTrue(s.contains("ERROR: 'abc' no es una fecha/hora válida"), s);
        assertTrue(s.contains("Duración de la estancia: 75 minutos"), s);
        assertTrue(s.contains("Coste total: 2,25 EUR"), s);
        assertTrue(s.contains("ERROR: La salida"), s);
        assertTrue(s.contains("es anterior a la entrada"), s);
        assertTrue(s.trim().endsWith("Hasta luego."), s);
    }

    @Test
    @DisplayName("DE-C2: la entrada se acaba (linea == null)")
    void deC2() {
        controladorCon("").ejecutar();
        assertTrue(salida().trim().endsWith("Hasta luego."), salida());
    }

    @ParameterizedTest(name = "\"{0}\" termina el programa")
    @DisplayName("'salir' sin distinguir mayúsculas ni espacios (CJ)")
    @ValueSource(strings = { "salir", "SALIR", "       Salir " })
    void salirEnCualquierFormato(String linea) {
        controladorCon(linea + "\n").ejecutar();
        String s = salida();
        assertTrue(s.trim().endsWith("Hasta luego."), s);
        assertTrue(!s.contains("ERROR"), s);
    }

    @Test
    @DisplayName("'salir' al pedir la fecha de salida también termina")
    void salirEnLaSegundaFecha() {
        controladorCon("24/11/2026 10:00\nsalir\n").ejecutar();
        assertTrue(salida().trim().endsWith("Hasta luego."), salida());
    }

    @Test
    @DisplayName("procesar con un par válido muestra el coste")
    void procesarValido() {
        controladorCon("").procesar(LocalDateTime.of(2026, 11, 24, 10, 0), LocalDateTime.of(2026, 11, 24, 10, 31));
        assertTrue(salida().contains("Coste total: 0,05 EUR"), salida());
    }

    @Test
    @DisplayName("procesar con salida anterior muestra el error")
    void procesarSalidaAnterior() {
        controladorCon("").procesar(LocalDateTime.of(2026, 11, 24, 10, 0), LocalDateTime.of(2026, 11, 24, 9, 59));
        assertTrue(salida().startsWith("ERROR: "), salida());
    }

    @Test
    @DisplayName("procesar con fecha nula muestra el error")
    void procesarNula() {
        controladorCon("").procesar(null, LocalDateTime.of(2026, 11, 24, 10, 0));
        assertTrue(salida().startsWith("ERROR: "), salida());
    }
}
