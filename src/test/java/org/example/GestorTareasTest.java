package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GestorTareasTest {
    @Test
    void agregarTareasAsignaIdsConsecutivosYPermiteBuscarlas() throws TareaInvalidaException {
        GestorTareas gestor = new GestorTareas();

        Tarea primera = gestor.agregarTarea("Estudiar");
        Tarea segunda = gestor.agregarTarea("Practicar");

        assertEquals(1, primera.getId());
        assertEquals(2, segunda.getId());
        assertSame(primera, gestor.buscarPorId(1));
        assertSame(segunda, gestor.buscarPorId(2));
        assertNull(gestor.buscarPorId(99));
        assertEquals(2, gestor.listarTareas(false).size());
    }

    @Test
    void completarYEliminarTareaActualizaLaColeccion() throws TareaInvalidaException {
        GestorTareas gestor = new GestorTareas();
        Tarea tarea = gestor.agregarTarea("Estudiar");

        assertTrue(gestor.completarTarea(tarea.getId()));
        assertTrue(tarea.esCompletada());
        assertTrue(gestor.listarTareas(true).isEmpty());
        assertFalse(gestor.completarTarea(tarea.getId()));

        assertTrue(gestor.eliminarTarea(tarea.getId()));
        assertNull(gestor.buscarPorId(tarea.getId()));
        assertTrue(gestor.estaVacio());
        assertFalse(gestor.eliminarTarea(tarea.getId()));
    }
}
