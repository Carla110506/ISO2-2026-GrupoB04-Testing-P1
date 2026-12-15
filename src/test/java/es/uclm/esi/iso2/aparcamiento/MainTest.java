package es.uclm.esi.iso2.aparcamiento;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Prueba de humo de Main: arranca el programa con "salir" como entrada.
 * Paso 3 realizado por la pareja 3.
 */
class MainTest {

    @Test
    @DisplayName("Main arranca y termina al escribir 'salir'")
    void arrancaYTermina() {
        InputStream entradaOriginal = System.in;
        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("salir\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(entradaOriginal);
            System.setOut(salidaOriginal);
        }
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("Hasta luego."));
    }
}
