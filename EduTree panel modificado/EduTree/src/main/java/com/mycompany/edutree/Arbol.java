
package com.mycompany.edutree;

import java.util.ArrayList;
import java.util.Queue;
import java.util.Deque;
import java.util.ArrayDeque;

public class Arbol {

    private Nodo raiz;

    public Arbol() {
        raiz = new Nodo("EduTree", "RAIZ");
    }

    public Nodo getRaiz() {
        return raiz;
    }

    private boolean nombreRepetido(Nodo padre, String nombre) {
        for (Nodo hijo : padre.getHijos()) {
            if (hijo.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    public Nodo crearMateria(String nombre) {
        return crearElemento(raiz, nombre, "MATERIA");
    }

    public Nodo crearCarpeta(Nodo padre, String nombre) {
        if (padre == null || !padre.esCarpeta()
                || padre.getTipo().equals("RAIZ")) {
            throw new IllegalArgumentException(
                    "Selecciona una materia o carpeta para crear la subcarpeta.");
        }

        return crearElemento(padre, nombre, "CARPETA");
    }

    // Ahora permite crear archivos directamente en la raíz.
    public Nodo crearArchivo(Nodo padre, String nombre) {
        if (padre == null || !padre.esCarpeta()) {
            throw new IllegalArgumentException(
                    "Selecciona una materia o carpeta para guardar el archivo.");
        }

        return crearElemento(padre, nombre, "ARCHIVO");
    }

    private Nodo crearElemento(Nodo padre, String nombre, String tipo) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío.");
        }

        nombre = nombre.trim();

        if (nombreRepetido(padre, nombre)) {
            throw new IllegalArgumentException(
                    "Ya existe un elemento con ese nombre en esta ubicación.");
        }

        Nodo nuevo = new Nodo(nombre, tipo);
        padre.agregarHijo(nuevo);

        return nuevo;
    }

    public boolean renombrar(Nodo elemento, String nuevoNombre) {
        if (elemento == null || elemento == raiz) {
            return false;
        }

        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            return false;
        }

        nuevoNombre = nuevoNombre.trim();

        if (nombreRepetidoExcepto(
                elemento.getPadre(), nuevoNombre, elemento)) {
            return false;
        }

        elemento.setNombre(nuevoNombre);
        return true;
    }

    private boolean nombreRepetidoExcepto(
            Nodo padre, String nombre, Nodo excepto) {

        for (Nodo hijo : padre.getHijos()) {
            if (hijo != excepto
                    && hijo.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }

        return false;
    }

    // Quita el elemento del árbol, pero conserva su padre para recuperarlo.
    public boolean enviarPapelera(Nodo elemento, Papelera papelera) {
        if (elemento == null || elemento == raiz
                || elemento.getPadre() == null || papelera == null) {
            return false;
        }

        boolean eliminado =
                elemento.getPadre().getHijos().remove(elemento);

        if (eliminado) {
            papelera.agregar(elemento);
        }

        return eliminado;
    }

    // Eliminación definitiva.
    public boolean eliminarDefinitivamente(Nodo elemento) {
        if (elemento == null || elemento == raiz
                || elemento.getPadre() == null) {
            return false;
        }

        boolean eliminado =
                elemento.getPadre().getHijos().remove(elemento);

        if (eliminado) {
            elemento.setPadre(null);
        }

        return eliminado;
    }

    public boolean eliminar(Nodo elemento) {
        return eliminarDefinitivamente(elemento);
    }

    // Búsqueda por anchura (BFS).
    public Nodo buscarBFS(String nombre, ArrayList<Nodo> visitados) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }

        Queue<Nodo> cola = new ArrayDeque<>();
        cola.offer(raiz);

        while (!cola.isEmpty()) {
            Nodo actual = cola.poll();
            visitados.add(actual);

            if (actual.getTipo().equals("ARCHIVO")
                    && actual.getNombre().equalsIgnoreCase(nombre.trim())) {
                return actual;
            }

            for (Nodo hijo : actual.getHijos()) {
                cola.offer(hijo);
            }
        }

        return null;
    }

    // Busca todos los archivos cuyo nombre contenga el texto indicado.
    public ArrayList<Nodo> buscarCoincidenciasBFS(
            String fragmento, ArrayList<Nodo> visitados) {

        ArrayList<Nodo> coincidencias = new ArrayList<>();

        if (fragmento == null || fragmento.trim().isEmpty()) {
            return coincidencias;
        }

        String texto = fragmento.trim().toLowerCase();

        Queue<Nodo> cola = new ArrayDeque<>();
        cola.offer(raiz);

        while (!cola.isEmpty()) {
            Nodo actual = cola.poll();
            visitados.add(actual);

            if (actual.getTipo().equals("ARCHIVO")
                    && actual.getNombre().toLowerCase().contains(texto)) {
                coincidencias.add(actual);
            }

            for (Nodo hijo : actual.getHijos()) {
                cola.offer(hijo);
            }
        }

        return coincidencias;
    }

    // Obtiene la ruta desde la raíz hasta el elemento.
    public String obtenerRuta(Nodo elemento) {
        if (elemento == null) {
            return "";
        }

        Deque<Nodo> pila = new ArrayDeque<>();
        Nodo actual = elemento;

        while (actual != null) {
            pila.push(actual);
            actual = actual.getPadre();
        }

        String ruta = "";

        while (!pila.isEmpty()) {
            if (!ruta.isEmpty()) {
                ruta += " / ";
            }

            ruta += pila.pop().getNombre();
        }

        return ruta;
    }

    public String obtenerJerarquia() {
        StringBuilder texto = new StringBuilder();
        mostrarRecursivo(raiz, 0, texto);
        return texto.toString();
    }

    private void mostrarRecursivo(
            Nodo actual, int nivel, StringBuilder texto) {

        for (int i = 0; i < nivel; i++) {
            texto.append("    ");
        }

        String icono = actual.getTipo().equals("ARCHIVO")
                ? "📄 " : "📁 ";

        texto.append(icono).append(actual.getNombre()).append("\n");

        for (Nodo hijo : actual.getHijos()) {
            mostrarRecursivo(hijo, nivel + 1, texto);
        }
    }

    public void obtenerElementos(
            Nodo actual, int nivel,
            ArrayList<Nodo> elementos, ArrayList<String> lineas) {

        StringBuilder linea = new StringBuilder();

        for (int i = 0; i < nivel; i++) {
            linea.append("    ");
        }

        linea.append(actual.getTipo().equals("ARCHIVO")
                ? "📄 " : "📁 ");

        linea.append(actual.getNombre());

        elementos.add(actual);
        lineas.add(linea.toString());

        for (Nodo hijo : actual.getHijos()) {
            obtenerElementos(hijo, nivel + 1, elementos, lineas);
        }
    }
}
