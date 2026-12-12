package org.example;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.nio.file.Path;

public class AppTareas {
    private static final Path ARCHIVO_TXT = Path.of("src", "tareas.txt");

    private final Path archivo;
    private Scanner scanner;
    private final GestorTareas gestor;
    private boolean ejecutando;

    public AppTareas() {
        this(new Scanner(System.in), ARCHIVO_TXT);
    }

    AppTareas(Scanner scanner, Path archivo) {
        this.scanner = scanner;
        this.archivo = archivo;
        this.gestor = new GestorTareas();
        this.ejecutando = true;
    }

    public void iniciar() {
        mostrarGestor();
        cargarTareasGuardadas();

        while (ejecutando) {
            mostrarMenu();
            procesarOpcion();
        }

        cerrar();
    }

    private void cargarTareasGuardadas() {
        try {
            int cantidadCargada = gestor.cargarTareas(archivo);
            if (cantidadCargada > 0) {
                System.out.println("Tareas guardadas encontradas:");
                listarTareas(false);
            }
        } catch (IOException | TareaInvalidaException e) {
            System.out.println("No se pudieron cargar las tareas guardadas: " + e.getMessage());
        }
    }

    private void mostrarGestor() {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("                GESTOR DE TAREAS              ");
        System.out.println("==============================================");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("----------------------------------------------");
        System.out.println("Menu principal");
        System.out.println("----------------------------------------------");
        System.out.println("1. Agregar tarea");
        System.out.println("2. Ver todas las tareas");
        System.out.println("3. Ver tareas pendientes");
        System.out.println("4. Marcar tarea como completada");
        System.out.println("5. Eliminar tarea");
        System.out.println("6. Guardar cambios");
        System.out.println("0. Salir");
        System.out.println("----------------------------------------------");
    }

    private void procesarOpcion() {
        int opcion = leerEntero("Elegí una opción: ");
        System.out.println();

        switch (opcion) {
            case 1:
                agregarTarea();
                break;
            case 2:
                listarTareas(false);
                break;
            case 3:
                listarTareas(true);
                break;
            case 4:
                completarTarea();
                break;
            case 5:
                eliminarTarea();
                break;
            case 6:
                guardarTareasTxt();
                break;
            case 0:
                ejecutando = false;
                break;
            default:
                System.out.println("Opción inválida.");
        }

        if (ejecutando) {
            pausar();
        }
    }

    private void agregarTarea() {
        System.out.println("Nueva tarea");
        System.out.println("----------------------------------------------");
        String descripcion = leerTexto();

        try {
            Tarea tarea = gestor.agregarTarea(descripcion);

            System.out.println("Tarea creada correctamente:");
            System.out.println(tarea);
        } catch (TareaInvalidaException e) {
            System.out.println("No se pudo crear la tarea: " + e.getMessage());
        }
    }

    private void listarTareas(boolean soloPendientes) {
        String titulo = soloPendientes ? "Tareas pendientes" : "Todas las tareas";
        System.out.println(titulo);
        System.out.println("----------------------------------------------");

        List<Tarea> tareas = gestor.listarTareas(soloPendientes);
        for (Tarea tarea : tareas) {
            System.out.printf("%s | Estado: %s%n", tarea, tarea.getEstadoTexto());
        }

        if (tareas.isEmpty()) {
            System.out.println(soloPendientes
                    ? "No hay tareas pendientes."
                    : "Todavía no cargaste tareas.");
        }
    }

    private void completarTarea() {
        Tarea tarea = buscarPorId(true, "No hay tareas para completar.",
                "Ingresá el ID de la tarea completada: ");
        if (tarea == null) {
            return;
        }

        if (tarea.esCompletada()) {
            System.out.println("Esa tarea ya estaba marcada como completada.");
            return;
        }

        if (gestor.completarTarea(tarea.getId())) {
            System.out.println("Tarea completada:");
            System.out.println(tarea);
        } else {
            System.out.println("No se pudo completar la tarea.");
        }
    }

    private void eliminarTarea() {
        Tarea tarea = buscarPorId(false, "No hay tareas para eliminar.",
                "Ingresá el ID de la tarea a eliminar: ");
        if (tarea == null) {
            return;
        }

        boolean confirmar = leerConfirmacion();
        if (!confirmar) {
            System.out.println("Operación cancelada.");
            return;
        }

        if (gestor.eliminarTarea(tarea.getId())) {
            System.out.println("Tarea eliminada correctamente.");
        } else {
            System.out.println("No existe una tarea con ese ID.");
        }
    }

    private Tarea buscarPorId(boolean soloPendientes, String mensajeVacio, String mensajeId) {
        if (gestor.estaVacio()) {
            System.out.println(mensajeVacio);
            return null;
        }

        listarTareas(soloPendientes);
        int id = leerEntero(mensajeId);
        Tarea tarea = gestor.buscarPorId(id);
        if (tarea == null) {
            System.out.println("No existe una tarea con ese ID.");
        }
        return tarea;
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();

            boolean esNumero = !entrada.isEmpty();
            for (int i = 0; i < entrada.length(); i++) {
                if (!Character.isDigit(entrada.charAt(i))) {
                    esNumero = false;
                    break;
                }
            }

            if (esNumero) {
                try {
                    return Integer.parseInt(entrada);
                } catch (NumberFormatException e) {
                    System.out.println("El número es demasiado grande.");
                    continue;
                }
            }

            System.out.println("Ingresá un número válido.");
        }
    }

    private String leerTexto() {
        while (true) {
            System.out.print("Descripción: ");
            String entrada = scanner.nextLine().trim();

            if (!entrada.isEmpty()) {
                return entrada;
            }

            System.out.println("La descripción no puede estar vacía.");
        }
    }

    private boolean leerConfirmacion() {
        while (true) {
            System.out.print("¿Desea confirmar? (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();

            if (respuesta.equals("s") || respuesta.equals("si")) {
                return true;
            }

            if (respuesta.equals("n") || respuesta.equals("no")) {
                return false;
            }

            System.out.println("Respondé con 's' o 'n'.");
        }
    }

    private void pausar() {
        System.out.println();
        System.out.print("Presioná Enter para continuar...");
        scanner.nextLine();
    }

    private void guardarTareasTxt() {
        try {
            gestor.guardarTareas(archivo);
            System.out.println("Tareas guardadas en " + archivo.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("No se pudo guardar el archivo TXT: " + e.getMessage());
        }
    }

    private void cerrar() {
        System.out.println();
        System.out.println("Gestor cerrado");
        scanner.close();
    }

}
