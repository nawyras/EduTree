package com.mycompany.edutree;

import java.util.ArrayList;

public class Nodo {
    private String nombre;
    private String tipo;
    private Nodo padre;
    private ArrayList<Nodo> hijos;

    public Nodo(String nombre, String tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.padre = null;
        this.hijos = new ArrayList<>();
    }

    public Nodo(String nombre, String tipo, Nodo padre) {
        this(nombre, tipo);
        this.padre = padre;
    }

    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public Nodo getPadre() { return padre; }
    public ArrayList<Nodo> getHijos() { return hijos; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPadre(Nodo padre) { this.padre = padre; }

    public boolean esCarpeta() {
        return tipo.equals("RAIZ") || tipo.equals("MATERIA") || tipo.equals("CARPETA");
    }

    public void agregarHijo(Nodo hijo) {
        hijo.setPadre(this);
        hijos.add(hijo);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
