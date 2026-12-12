package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TareaTest {
    @Test
    void crearTareaConDescripcionYEstadoPendiente() throws TareaInvalidaException {
        Tarea tarea = new Tarea(1, " Estudiar Java ");

        assertEquals(1, tarea.getId());
        assertEquals("Estudiar Java", tarea.getDescripcion());
        assertFalse(tarea.esCompletada());
        assertEquals("Pendiente", tarea.getEstadoTexto());
    }

    @Test
    void completarTareaCambiaSuEstado() throws TareaInvalidaException {
        Tarea tarea = new Tarea(1, "Estudiar Java");

        tarea.completar();

        assertTrue(tarea.esCompletada());
        assertEquals("Completada", tarea.getEstadoTexto());
        assertEquals("[X] Tarea #1 - Estudiar Java", tarea.toString());
    }

    @Test
    void settersRechazanValoresInvalidosSinModificarLaTarea() throws TareaInvalidaException {
        Tarea tarea = new Tarea(1, "Estudiar Java");

        assertThrows(TareaInvalidaException.class, () -> tarea.setId(-1));
        assertEquals(1, tarea.getId(), "El ID debe conservar su valor anterior");
        assertThrows(TareaInvalidaException.class, () -> tarea.setId(0));
        assertEquals(1, tarea.getId(), "El ID debe conservar su valor anterior");

        assertThrows(TareaInvalidaException.class, () -> tarea.setDescripcion(""));
        assertEquals("Estudiar Java", tarea.getDescripcion());
        assertThrows(TareaInvalidaException.class, () -> tarea.setDescripcion(null));
        assertEquals("Estudiar Java", tarea.getDescripcion());
    }
}
