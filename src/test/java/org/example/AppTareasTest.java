package org.example;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class AppTareasTest {
    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;
    private ByteArrayOutputStream salida;
    private PrintStream salidaPrueba;

    @TempDir
    Path carpeta;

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
    void agregarCompletarYGuardarDesdeElMenu() throws Exception {
        Path archivo = carpeta.resolve("tareas.txt");
        ingresar("1\nEstudiar Java\n\n4\n1\n\n6\n\n0\n");
        AppTareas app = new AppTareas(new Scanner(System.in), archivo);

        app.iniciar();

        List<Tarea> tareas = ArchivoTareas.cargarDesdeTxt(archivo);
        assertEquals(1, tareas.size());
        assertEquals(1, tareas.get(0).getId());
        assertEquals("Estudiar Java", tareas.get(0).getDescripcion());
        assertTrue(tareas.get(0).esCompletada());
        assertTrue(obtenerSalida().contains("Tarea creada correctamente:"));
        assertTrue(obtenerSalida().contains("Tarea completada:"));
        assertTrue(obtenerSalida().contains("Tareas guardadas en "));
    }

    @Test
    void eliminarSoloCuandoElUsuarioConfirma() throws Exception {
        Path archivo = carpeta.resolve("tareas.txt");
        ingresar("1\nEstudiar Java\n\n5\n1\nn\n\n2\n\n5\n1\ns\n\n6\n\n0\n");
        AppTareas app = new AppTareas(new Scanner(System.in), archivo);

        app.iniciar();

        assertTrue(obtenerSalida().contains("Operación cancelada."));
        assertTrue(obtenerSalida().contains("Todas las tareas"
                + System.lineSeparator()
                + "----------------------------------------------"
                + System.lineSeparator()
                + "[ ] Tarea #1 - Estudiar Java | Estado: Pendiente"));
        assertTrue(obtenerSalida().contains("Tarea eliminada correctamente."));
        assertTrue(ArchivoTareas.cargarDesdeTxt(archivo).isEmpty());
    }

    private void ingresar(String texto) {
        System.setIn(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
    }

    private String obtenerSalida() {
        return salida.toString(StandardCharsets.UTF_8);
    }
}
