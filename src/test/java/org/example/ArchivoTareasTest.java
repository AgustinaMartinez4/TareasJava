package org.example;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ArchivoTareasTest {
    @TempDir
    Path carpeta;

    @Test
    void guardarYCargarConservaLosDatosDeLasTareas() throws Exception {
        Path archivo = carpeta.resolve("tareas.txt");
        List<Tarea> tareas = new ArrayList<>();
        tareas.add(new Tarea(1, "Estudiar | Java", true));
        tareas.add(new Tarea(2, "Practicar", false));

        ArchivoTareas.guardarEnTxt(archivo, tareas);
        List<Tarea> cargadas = ArchivoTareas.cargarDesdeTxt(archivo);

        assertEquals(2, cargadas.size());
        assertEquals(1, cargadas.get(0).getId());
        assertEquals("Estudiar | Java", cargadas.get(0).getDescripcion());
        assertTrue(cargadas.get(0).esCompletada());
        assertEquals(2, cargadas.get(1).getId());
        assertEquals("Practicar", cargadas.get(1).getDescripcion());
        assertFalse(cargadas.get(1).esCompletada());
    }

    @Test
    void cargarArchivoInexistenteDevuelveListaVacia() throws Exception {
        Path archivo = carpeta.resolve("inexistente.txt");

        List<Tarea> tareas = ArchivoTareas.cargarDesdeTxt(archivo);

        assertTrue(tareas.isEmpty());
    }
}
