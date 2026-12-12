package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ArchivoTareas {
    private ArchivoTareas() {
    }

    public static void guardarEnTxt(Path ruta, List<Tarea> tareas) throws IOException {
        Path directorio = ruta.getParent();
        if (directorio != null) {
            Files.createDirectories(directorio);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(ruta)) {
            for (Tarea tarea : tareas) {
                String descripcion = tarea.getDescripcion().replace("\\", "\\\\").replace("|", "\\|");
                String linea = tarea.getId() + "|" + tarea.esCompletada() + "|" + descripcion;
                writer.write(linea);
                writer.newLine();
            }
        }
    }

    public static List<Tarea> cargarDesdeTxt(Path ruta) throws IOException, TareaInvalidaException {
        List<Tarea> tareas = new ArrayList<>();

        if (!Files.exists(ruta)) {
            return tareas;
        }

        try (BufferedReader reader = Files.newBufferedReader(ruta)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }

                String[] partes = separarCampos(linea);
                if (partes.length < 3) {
                    throw new IOException("La línea del archivo no tiene el formato esperado: " + linea);
                }

                int id = Integer.parseInt(partes[0]);
                boolean completada = Boolean.parseBoolean(partes[1]);
                String descripcion = partes[2].replace("\\|", "|").replace("\\\\", "\\");
                tareas.add(new Tarea(id, descripcion, completada));
            }
        } catch (NumberFormatException e) {
            throw new IOException("El archivo contiene un ID que no es válido.", e);
        }

        return tareas;
    }

    private static String[] separarCampos(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean escapar = false;

        for (int i = 0; i < linea.length(); i++) {
            char caracter = linea.charAt(i);

            if (escapar) {
                campo.append(caracter);
                escapar = false;
            } else if (caracter == '\\') {
                escapar = true;
            } else if (caracter == '|') {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(caracter);
            }
        }

        campos.add(campo.toString());
        return campos.toArray(new String[0]);
    }
}
