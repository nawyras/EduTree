package com.mycompany.edutree;

import java.util.ArrayList;

public class Papelera {

    private ArrayList<Nodo> elementos;

    public Papelera() {
        elementos = new ArrayList<>();
    }

    // Agrega un elemento a la papelera.
    public void agregar(Nodo elemento) {

        if (elemento != null && !elementos.contains(elemento)) {
            elementos.add(elemento);
        }
    }

    public ArrayList<Nodo> getElementos() {
        return elementos;
    }

    public boolean estaVacia() {
        return elementos.isEmpty();
    }

    // Recupera un elemento en su ubicación original.
    public boolean recuperar(Nodo elemento) {

        if (elemento == null || !elementos.contains(elemento)) {
            return false;
        }

        Nodo padre = elemento.getPadre();

        if (padre == null || padre.getHijos().contains(elemento)) {
            return false;
        }

        // Verifica que no exista otro elemento con el mismo nombre.
        for (Nodo hijo : padre.getHijos()) {

            if (hijo.getNombre().equalsIgnoreCase(elemento.getNombre())) {
                return false;
            }
        }

        padre.agregarHijo(elemento);

        elementos.remove(elemento);

        return true;
    }

    // Elimina definitivamente un elemento de la papelera.
    public boolean eliminarDefinitivamente(Nodo elemento) {

        if (elemento == null) {
            return false;
        }

        return elementos.remove(elemento);
    }
}
