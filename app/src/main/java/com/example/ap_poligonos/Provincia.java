package com.example.ap_poligonos;

import com.google.android.gms.maps.model.LatLng;

public class Provincia {
    private String nombre;
    private LatLng coordenadas;

    public Provincia(String nombre, LatLng coordenadas) {
        this.nombre = nombre;
        this.coordenadas = coordenadas;
    }

    public String getNombre() {
        return nombre;
    }

    public LatLng getCoordenadas() {
        return coordenadas;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

