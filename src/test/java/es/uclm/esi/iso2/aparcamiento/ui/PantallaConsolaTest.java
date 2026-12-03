package es.uclm.esi.iso2.aparcamiento.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la unidad UP4 (PantallaConsola): formato de la salida por pantalla.
 * Paso 3 realizado por la pareja 3.
 */
class PantallaConsolaTest {

    private static final String NL = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private PantallaConsola pantalla;

    @BeforeEach
    void preparar() {
        buffer = new ByteArrayOutputStream();
        pantalla = new PantallaConsola(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String salida() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("mostrarCoste usa coma decimal y el texto EUR")
    void mostrarCoste() {
        pantalla.mostrarCoste(75, new BigDecimal("2.25"));
        assertEquals("Duración de la estancia: 75 minutos" + NL + "Coste total: 2,25 EUR" + NL, salida());
    }

    @Test
    @DisplayName("mostrarCoste con 0,00 EUR")
    void mostrarCosteCero() {
        pantalla.mostrarCoste(0, new BigDecimal("0.00"));
        assertEquals("Duración de la estancia: 0 minutos" + NL + "Coste total: 0,00 EUR" + NL, salida());
    }

    @Test
    @DisplayName("mostrarError antepone ERROR:")
    void mostrarError() {
        pantalla.mostrarError("algo ha fallado");
        assertEquals("ERROR: algo ha fallado" + NL, salida());
    }

    @Test
    @DisplayName("mostrarMensaje escribe el texto y salta de línea")
    void mostrarMensaje() {
        pantalla.mostrarMensaje("Hola");
        assertEquals("Hola" + NL, salida());
    }

    @Test
    @DisplayName("pedir escribe el texto sin saltar de línea")
    void pedir() {
        pantalla.pedir("Fecha: ");
        assertEquals("Fecha: ", salida());
    }
}
