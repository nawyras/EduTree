package com.mycompany.edutree;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;

public class ArchivoDatos {

    public void guardar(Arbol arbol, File archivo) throws IOException {
        try (BufferedWriter salida = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            guardarRecursivo(arbol.getRaiz(), 0, salida);
        }
    }

    private void guardarRecursivo(Nodo actual, int nivel, BufferedWriter salida) throws IOException {
        String nombreCodificado = Base64.getEncoder().encodeToString(
                actual.getNombre().getBytes(StandardCharsets.UTF_8));
        salida.write(nivel + "|" + actual.getTipo() + "|" + nombreCodificado);
        salida.newLine();

        for (Nodo hijo : actual.getHijos()) {
            guardarRecursivo(hijo, nivel + 1, salida);
        }
    }

    public Arbol cargar(File archivo) throws IOException {
        Arbol nuevoArbol = new Arbol();
        ArrayList<Nodo> niveles = new ArrayList<>();

        try (BufferedReader entrada = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            boolean primera = true;

            while ((linea = entrada.readLine()) != null) {
                String[] partes = linea.split("\\|", 3);
                if (partes.length != 3) throw new IOException("El archivo de datos tiene un formato inválido.");

                int nivel;
                String tipo;
                String nombre;
                try {
                    nivel = Integer.parseInt(partes[0]);
                    tipo = partes[1];
                    nombre = new String(Base64.getDecoder().decode(partes[2]), StandardCharsets.UTF_8);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("No se pudo interpretar un registro del archivo.", ex);
                }

                if (primera) {
                    if (nivel != 0 || !tipo.equals("RAIZ")) {
                        throw new IOException("El archivo no contiene una raíz válida.");
                    }
                    nuevoArbol = new Arbol();
                    nuevoArbol.getRaiz().setNombre(nombre);
                    niveles.add(nuevoArbol.getRaiz());
                    primera = false;
                } else {
                    if (nivel <= 0 || nivel > niveles.size()) {
                        throw new IOException("La jerarquía del archivo está dañada.");
                    }
                    while (niveles.size() > nivel) niveles.remove(niveles.size() - 1);
                    Nodo padre = niveles.get(nivel - 1);
                    Nodo hijo = new Nodo(nombre, tipo);
                    padre.agregarHijo(hijo);
                    if (niveles.size() == nivel) niveles.add(hijo);
                    else niveles.set(nivel, hijo);
                }
            }
        }
        return nuevoArbol;
    }
}
