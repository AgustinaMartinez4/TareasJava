package org.example;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GestorTareas {
    private final Map<Integer, Tarea> tareas = new LinkedHashMap<>();
    private int proximoId = 1;

    public Tarea agregarTarea(String descripcion) throws TareaInvalidaException {
        Tarea tarea = new Tarea(proximoId, descripcion);
        tareas.put(proximoId, tarea);
        proximoId++;
        return tarea;
    }

    public List<Tarea> listarTareas(boolean soloPendientes) {
        List<Tarea> resultado = new ArrayList<>();
        for (Tarea tarea : tareas.values()) {
            if (!soloPendientes || !tarea.esCompletada()) {
                resultado.add(tarea);
            }
        }
        return resultado;
    }

    public boolean estaVacio() {
        return tareas.isEmpty();
    }

    public Tarea buscarPorId(int id) {
        return tareas.get(id);
    }

    public boolean completarTarea(int id) {
        Tarea tarea = buscarPorId(id);
        if (tarea == null || tarea.esCompletada()) {
            return false;
        }
        tarea.completar();
        return true;
    }

    public boolean eliminarTarea(int id) {
        return tareas.remove(id) != null;
    }

    public int cargarTareas(Path ruta) throws IOException, TareaInvalidaException {
        List<Tarea> cargadas = ArchivoTareas.cargarDesdeTxt(ruta);
        for (Tarea tarea : cargadas) {
            tareas.put(tarea.getId(), tarea);
            if (tarea.getId() >= proximoId) {
                proximoId = tarea.getId() + 1;
            }
        }
        return cargadas.size();
    }

    public void guardarTareas(Path ruta) throws IOException {
        ArchivoTareas.guardarEnTxt(ruta, listarTareas(false));
    }
}
