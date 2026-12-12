package org.example;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;
    private PrintStream salidaPrueba;

    @BeforeEach
    void prepararConsola() {
        entradaOriginal = System.in;
        salidaOriginal = System.out;
        salida = new ByteArrayOutputStream();
        salidaPrueba = new PrintStream(salida, true, StandardCharsets.UTF_8);
        System.setOut(salidaPrueba);
    }

    @AfterEach
    void restaurarConsola() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
        salidaPrueba.close();
    }

    @Test
    void mainMuestraElMenuYPermiteSalir() {
        ingresar("0\n");

        Main.main(new String[0]);

        assertTrue(obtenerSalida().contains("GESTOR DE TAREAS"));
        assertTrue(obtenerSalida().contains("Menu principal"));
        assertTrue(obtenerSalida().contains("Gestor cerrado"));
    }

    @Test
    void mainPermiteReintentarUnaOpcionInvalida() {
        ingresar("99\n\n0\n");

        Main.main(new String[0]);

        assertTrue(obtenerSalida().contains("Opción inválida."));
        assertTrue(obtenerSalida().contains("Gestor cerrado"));
    }

    private void ingresar(String texto) {
        System.setIn(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
    }

    private String obtenerSalida() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
