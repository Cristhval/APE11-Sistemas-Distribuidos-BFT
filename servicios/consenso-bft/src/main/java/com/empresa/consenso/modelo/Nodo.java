package com.empresa.consenso.modelo;

public class Nodo {

    private final int id;
    private final String nombre;
    private boolean activo;
    private boolean bizantino;

    public Nodo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.activo = true;
        this.bizantino = false;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isBizantino() {
        return bizantino;
    }

    public void setBizantino(boolean bizantino) {
        this.bizantino = bizantino;
    }
}