package com.example.ap_poligonos;

public class ColorOption {
    private String nombre;
    private int color;

    public ColorOption(String nombre, int color) {
        this.nombre = nombre;
        this.color = color;
    }

    public String getNombre() {
        return nombre;
    }

    public int getColor() {
        return color;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

