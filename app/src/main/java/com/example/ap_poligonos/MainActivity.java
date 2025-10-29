package com.example.ap_poligonos;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap myMap;
    private Spinner spinnerProvincias;
    private Spinner spinnerColor;
    private Button btnGenerarPoligono;
    private List<Provincia> todasLasProvincias;
    private List<Provincia> provinciasDisponibles;
    private List<Provincia> provinciasSeleccionadas;
    private List<Marker> marcadoresProvincias;
    private Polygon poligonoActual;
    private ArrayAdapter<Provincia> adapter;
    private ArrayAdapter<ColorOption> adapterColor;
    private Provincia provinciaSeleccionarInicial; // Provincia placeholder para el spinner
    private ColorOption colorSeleccionado;
    private boolean isSpinnerInitialized = false;
    private boolean isUserSelecting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar listas
        todasLasProvincias = crearListaProvincias();
        provinciasDisponibles = new ArrayList<>(todasLasProvincias);
        provinciasSeleccionadas = new ArrayList<>();
        marcadoresProvincias = new ArrayList<>();
        
        // Crear provincia placeholder para el spinner
        provinciaSeleccionarInicial = new Provincia("Seleccione una provincia", null);

        // Configurar Spinner
        spinnerProvincias = findViewById(R.id.spinnerProvincias);
        actualizarAdapterSpinner();

        // Configurar Spinner de colores
        spinnerColor = findViewById(R.id.spinnerColor);
        configurarSpinnerColor();

        // Configurar listener del Spinner
        spinnerProvincias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Ignorar la primera carga o cuando se resetea programáticamente
                if (!isSpinnerInitialized) {
                    isSpinnerInitialized = true;
                    return;
                }
                
                // Ignorar si el usuario no está seleccionando manualmente
                if (!isUserSelecting) {
                    return;
                }
                
                // Ignorar la primera posición (Seleccione una provincia)
                if (position > 0 && position <= provinciasDisponibles.size()) {
                    Provincia provinciaSeleccionada = provinciasDisponibles.get(position - 1);
                    
                    // Verificar que la provincia tenga coordenadas válidas
                    if (provinciaSeleccionada.getCoordenadas() != null) {
                        // Agregar a provincias seleccionadas
                        provinciasSeleccionadas.add(provinciaSeleccionada);
                        
                        // Remover del spinner
                        provinciasDisponibles.remove(provinciaSeleccionada);
                        isUserSelecting = false;
                        actualizarAdapterSpinner();
                        
                        // Agregar marcador en el mapa si el mapa está listo
                        if (myMap != null) {
                            agregarMarcadorProvincia(provinciaSeleccionada);
                        }
                        
                        Toast.makeText(MainActivity.this, 
                                "Provincia " + provinciaSeleccionada.getNombre() + " seleccionada", 
                                Toast.LENGTH_SHORT).show();
                    }
                }
                
                isUserSelecting = false;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        
        // Detectar cuando el usuario toca el spinner
        spinnerProvincias.setOnTouchListener((v, event) -> {
            isUserSelecting = true;
            return false;
        });

        // Configurar botón
        btnGenerarPoligono = findViewById(R.id.btnGenerarPoligono);
        btnGenerarPoligono.setOnClickListener(v -> generarPoligono());

        // Configurar mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void configurarSpinnerColor() {
        List<ColorOption> colores = new ArrayList<>();
        
        // Colores disponibles con transparencia (formato ARGB con alpha 0x7F = ~50% transparencia)
        colores.add(new ColorOption("Rojo", 0x7FFF0000));
        colores.add(new ColorOption("Azul", 0x7F0000FF));
        colores.add(new ColorOption("Verde", 0x7F00FF00));
        colores.add(new ColorOption("Amarillo", 0x7FFFFF00));
        colores.add(new ColorOption("Naranja", 0x7FFFFA50));
        colores.add(new ColorOption("Morado", 0x7F800080));
        colores.add(new ColorOption("Rosa", 0x7FFFFC0C));
        colores.add(new ColorOption("Cyan", 0x7F00FFFF));
        colores.add(new ColorOption("Marrón", 0x7FA52A2A));
        colores.add(new ColorOption("Gris", 0x7F808080));
        
        adapterColor = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, colores);
        adapterColor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerColor.setAdapter(adapterColor);
        
        // Establecer color por defecto (Rojo)
        spinnerColor.setSelection(0);
        colorSeleccionado = colores.get(0);
        
        // Listener para actualizar el color seleccionado
        spinnerColor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                colorSeleccionado = colores.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void actualizarAdapterSpinner() {
        List<Provincia> listaParaSpinner = new ArrayList<>();
        listaParaSpinner.add(provinciaSeleccionarInicial);
        listaParaSpinner.addAll(provinciasDisponibles);
        
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaParaSpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProvincias.setAdapter(adapter);
        
        // Resetear a la primera posición después de actualizar
        spinnerProvincias.post(() -> {
            spinnerProvincias.setSelection(0);
            isUserSelecting = false;
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        // Configurar ubicación inicial de Santa Cruz
        LatLng santaCruz = new LatLng(-17.8146, -63.1561);
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(santaCruz, 7));

        // Agregar marcadores de las provincias ya seleccionadas antes de que el mapa estuviera listo
        for (Provincia provincia : provinciasSeleccionadas) {
            agregarMarcadorProvincia(provincia);
        }
    }

    private List<Provincia> crearListaProvincias() {
        List<Provincia> provincias = new ArrayList<>();
        
        // Coordenadas de las 15 provincias de Santa Cruz, Bolivia
        provincias.add(new Provincia("Andrés Ibáñez", new LatLng(-17.7500, -63.2500)));
        provincias.add(new Provincia("Ángel Sandóval", new LatLng(-16.3667, -58.4000)));
        provincias.add(new Provincia("Chiquitos", new LatLng(-17.8500, -60.7500)));
        provincias.add(new Provincia("Cordillera", new LatLng(-19.1667, -63.5833)));
        provincias.add(new Provincia("Florida", new LatLng(-18.1801, -63.8755)));
        provincias.add(new Provincia("Germán Busch", new LatLng(-18.9500, -57.8000)));
        provincias.add(new Provincia("Guarayos", new LatLng(-15.7000, -63.1000)));
        provincias.add(new Provincia("Ichilo", new LatLng(-17.4500, -63.6667)));
        provincias.add(new Provincia("Ignacio Warnes", new LatLng(-17.5000, -63.1667)));
        provincias.add(new Provincia("José Miguel de Velasco", new LatLng(-16.3667, -60.9500)));
        provincias.add(new Provincia("Manuel María Caballero", new LatLng(-17.8333, -64.4167)));
        provincias.add(new Provincia("Ñuflo de Chávez", new LatLng(-16.2500, -61.9000)));
        provincias.add(new Provincia("Obispo Santistevan", new LatLng(-17.3333, -63.2500)));
        provincias.add(new Provincia("Sara", new LatLng(-17.3500, -63.4000)));
        provincias.add(new Provincia("Vallegrande", new LatLng(-18.5000, -64.1667)));
        
        return provincias;
    }

    private void agregarMarcadorProvincia(Provincia provincia) {
        Marker marker = myMap.addMarker(new MarkerOptions()
                .position(provincia.getCoordenadas())
                .title(provincia.getNombre())
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN)));
        
        if (marker != null) {
            marcadoresProvincias.add(marker);
        }
    }

    private void generarPoligono() {
        if (provinciasSeleccionadas.size() < 2) {
            Toast.makeText(this, "Seleccione al menos 2 provincias para generar un polígono", 
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Eliminar polígono anterior si existe
        if (poligonoActual != null) {
            poligonoActual.remove();
            poligonoActual = null;
        }

        // Crear lista de coordenadas para el polígono
        List<LatLng> puntosPoligono = new ArrayList<>();
        for (Provincia provincia : provinciasSeleccionadas) {
            puntosPoligono.add(provincia.getCoordenadas());
        }

        // Ordenar los puntos para evitar que el polígono se cruce
        puntosPoligono = ordenarPuntosParaPoligono(puntosPoligono);

        // Crear y dibujar el polígono
        int colorRelleno = colorSeleccionado != null ? colorSeleccionado.getColor() : 0x7FFF0000;
        
        PolygonOptions polygonOptions = new PolygonOptions()
                .addAll(puntosPoligono)
                .strokeColor(0xFFFF0000)
                .fillColor(colorRelleno)
                .strokeWidth(5);

        poligonoActual = myMap.addPolygon(polygonOptions);

        Toast.makeText(this, "Polígono generado con " + provinciasSeleccionadas.size() + " provincias", 
                Toast.LENGTH_SHORT).show();
    }

    /**
     * Ordena los puntos en sentido horario alrededor del centroide
     * para evitar que el polígono se cruce a sí mismo
     */
    private List<LatLng> ordenarPuntosParaPoligono(List<LatLng> puntos) {
        if (puntos.size() <= 2) {
            return puntos;
        }

        // Calcular el centroide
        double centroLat = 0;
        double centroLng = 0;
        for (LatLng punto : puntos) {
            centroLat += punto.latitude;
            centroLng += punto.longitude;
        }
        centroLat /= puntos.size();
        centroLng /= puntos.size();

        final double centroLatFinal = centroLat;
        final double centroLngFinal = centroLng;

        // Crear una lista de puntos con sus ángulos
        List<PointWithAngle> puntosConAngulo = new ArrayList<>();
        for (LatLng punto : puntos) {
            double angulo = Math.atan2(
                    punto.latitude - centroLatFinal,
                    punto.longitude - centroLngFinal
            );
            puntosConAngulo.add(new PointWithAngle(punto, angulo));
        }

        // Ordenar por ángulo
        puntosConAngulo.sort((p1, p2) -> Double.compare(p1.angulo, p2.angulo));

        // Crear lista ordenada
        List<LatLng> puntosOrdenados = new ArrayList<>();
        for (PointWithAngle pwa : puntosConAngulo) {
            puntosOrdenados.add(pwa.punto);
        }

        return puntosOrdenados;
    }

    /**
     * Clase auxiliar para almacenar puntos con su ángulo respecto al centroide
     */
    private static class PointWithAngle {
        LatLng punto;
        double angulo;

        PointWithAngle(LatLng punto, double angulo) {
            this.punto = punto;
            this.angulo = angulo;
        }
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }
}