package org.example;

public class Tarea {
    private int id;
    private String descripcion;
    private boolean completada;

    public Tarea(int id, String descripcion) throws TareaInvalidaException {
        setId(id);
        setDescripcion(descripcion);
        this.completada = false;
    }

    public Tarea(int id, String descripcion, boolean completada) throws TareaInvalidaException {
        this(id, descripcion);
        this.completada = completada;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) throws TareaInvalidaException {
        if (id <= 0) {
            throw new TareaInvalidaException("El ID debe ser mayor que cero.");
        }
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws TareaInvalidaException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new TareaInvalidaException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public boolean esCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    public String getEstadoTexto() {
        return completada ? "Completada" : "Pendiente";
    }

    public void completar() {
        this.completada = true;
    }


    @Override
    public String toString() {
        String estado = completada ? "[X]" : "[ ]";
        return String.format("%s Tarea #%d - %s", estado, id, descripcion);
    }
}
