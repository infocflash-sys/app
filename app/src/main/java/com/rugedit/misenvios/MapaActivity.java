package com.rugedit.misenvios;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.rugedit.misenvios.GPS.services.LocationUpdatesService;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.close_account;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados_de_pieza;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gps;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas;
import com.rugedit.misenvios.utils.CompanyUIHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.compass.CompassOverlay;

import java.util.ArrayList;
import java.util.List;

public class MapaActivity extends AppCompatActivity {

    private ImageView companyLogo;
    private ImageView backButton;
    private TextView titleTextView;
    private MapView mMap;
    private String selectedCompany;
    private String selectedRecorrido;
    Context context;
    Activity activity;
    String TAG = "Log MapaActivity: ";

    FuncionesGlobales funciones;
    private BroadcastReceiver logoutReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Restringir orientación solo para dispositivos móviles (no tablets)
        if (isMobileDevice()) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        // Configurar edge-to-edge
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        context = this;
        setupLogoutReceiver();
        setContentView(R.layout.activity_mapa);

        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        selectedRecorrido = intent.getStringExtra("selectedRecorrido");

        // Inicializar vistas
        companyLogo = findViewById(R.id.company_logo);
        backButton = findViewById(R.id.back_button);
        titleTextView = findViewById(R.id.title_text);

        funciones = new FuncionesGlobales(context, activity);
        // Configurar UI según la empresa
        configureUIForCompany();

        // Configurar título con número de recorrido
        String titleText = "Mapa - Recorrido: " + selectedRecorrido;
        titleTextView.setText(titleText);

        // Configurar botón regresar
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        // Inicializar OSMdroid
        setupOSM();
    }

    private void setupOSM() {
        // Configurar OSMdroid (user agent necesario para la política de tiles)
        org.osmdroid.config.Configuration.getInstance().setUserAgentValue(getPackageName());

        // Obtener referencia al MapView
        mMap = findViewById(R.id.map);

        // Configurar tiles (OpenStreetMap estándar)
        try {
            mMap.setTileSource(TileSourceFactory.MAPNIK);
        } catch (Exception e) {
            android.util.Log.e(TAG, "Error configurando tile source", e);
        }

        // Habilitar zoom con gestos
        mMap.setMultiTouchControls(true);
        mMap.setBuiltInZoomControls(false);

        // Configurar punto inicial (Tucumán, Argentina)
        try {
            IMapController mapController = mMap.getController();
            GeoPoint startPoint = new GeoPoint(-26.8328161, -65.2177742);
            mapController.setZoom(10.0);
            mapController.setCenter(startPoint);
        } catch (Exception e) {
            android.util.Log.e(TAG, "Error configurando posición inicial", e);
        }

        // Retrasar la carga de datos para que el mapa termine de inicializarse
        // y evitar ANR (Application Not Responding)
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            try {
                data_a_views();
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error al cargar datos en el mapa", e);
            }
        }, 500);
    }

    private void configureUIForCompany() {
        View headerContainer = findViewById(R.id.header_container);
        CompanyUIHelper.configureCompanyUI(this, selectedCompany, companyLogo, headerContainer);
    }

    private void setupLogoutReceiver() {
        logoutReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (LocationUpdatesService.ACTION_LOGOUT.equals(intent.getAction())) {
                    close_account closeAccount = new close_account(MapaActivity.this);
                    closeAccount.logout();
                }
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(LocationUpdatesService.ACTION_LOGOUT);
        ContextCompat.registerReceiver(this, logoutReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
        if (mMap != null) {
            mMap.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
        }
        if (mMap != null) {
            mMap.onPause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
        }
        if (mMap != null) {
            mMap.onDetach();
        }
    }

    /**
     * Convierte un color de recurso a un valor float para el marcador
     * En OSMdroid los marcadores usan colores enteros (ARGB)
     */
    private int getMarkerColor(int colorResId) {
        return ContextCompat.getColor(this, colorResId);
    }

    protected void data_a_views() {
        int empresa = 0;
        if (selectedCompany.equals(TestLoginData.COMPANY_FLASH)) {
            empresa = 1;
        }
        if (selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)) {
            empresa = 2;
        }
        int recorrido = Integer.parseInt(selectedRecorrido);
        JSONArray piezas = consulta_de_piezas.select_piezas_por_recorrido_y_empresa(context, recorrido, empresa);

        // 1. Lista para guardar las coordenadas en orden
        List<GeoPoint> rutaPuntos = new ArrayList<>();

        try {
            // Agregar marcador de "Mi última ubicación" si hay GPS registrado
            JSONArray mi_gps = consulta_de_gps.select_gps(empresa, context);
            if (mi_gps.length() > 0) {
                JSONObject gps = funciones.lastJSONObject(mi_gps, TAG);
                GeoPoint miUbicacion = new GeoPoint(gps.getDouble("latitude"), gps.getDouble("longitude"));

                Marker miMarker = new Marker(mMap);
                miMarker.setPosition(miUbicacion);
                miMarker.setTitle("Mi Ultima ubicacion");
                miMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                // Usar un icono azul para la ubicación propia
                Drawable iconoAzul = ContextCompat.getDrawable(this, R.drawable.ic_marker_blue);
                if (iconoAzul != null) {
                    miMarker.setIcon(iconoAzul);
                }
                mMap.getOverlays().add(miMarker);
            }
        } catch (JSONException e) {
            android.util.Log.e("MapaActivity", "Error al procesar GPS", e);
        }

        try {
            if (piezas.length() == 0) {
                return;
            }

            for (int i = 0; i < piezas.length(); i++) {
                JSONObject pieza = piezas.getJSONObject(i);
                int estado_de_gestion;
                boolean tieneNovedadPendiente = false;
                if (pieza.getInt("estado_id") != 2) {
                    // Estado "Entregado" u otro estado final
                    estado_de_gestion = 6;
                } else {
                    JSONArray estado_de_pieza_pendiente = consulta_de_estados_de_pieza.select_estados_de_pieza(empresa, pieza.getInt("pieza_id"), context);
                    tieneNovedadPendiente = estado_de_pieza_pendiente.length() > 0;
                    if (tieneNovedadPendiente) {
                        // Estado "Pendiente con Novedad"
                        estado_de_gestion = 3;
                    } else {
                        // Estado "Pendiente" normal
                        estado_de_gestion = 1;
                    }
                }

                double latitud = pieza.getDouble("latitud");
                double longitud = pieza.getDouble("longitud");
                String destinatario = pieza.getString("destinatario");
                int orden_de_recorrido = pieza.getInt("orden_de_recorrido");

                // Si la latitud o longitud es 0, no lo agregamos al mapa
                if (latitud == 0 && longitud == 0) {
                    continue;
                }

                GeoPoint geoPoint = new GeoPoint(latitud, longitud);
                rutaPuntos.add(geoPoint);

                // Determinar el color del marcador
                int markerColor;
                Drawable markerIcon;

                if (estado_de_gestion == 6) {
                    // Entregado - color mostaza/amarillo
                    markerIcon = ContextCompat.getDrawable(this, R.drawable.ic_marker_yellow);
                } else if (tieneNovedadPendiente) {
                    // Con novedad pendiente - naranja
                    markerIcon = ContextCompat.getDrawable(this, R.drawable.ic_marker_orange);
                } else {
                    // Pendiente normal - verde
                    markerIcon = ContextCompat.getDrawable(this, R.drawable.ic_marker_green);
                }

                // Crear y configurar el marcador
                Marker marker = new Marker(mMap);
                marker.setPosition(geoPoint);
                marker.setTitle(orden_de_recorrido + ". " + destinatario);
                try {
                    marker.setSnippet(pieza.getString("estado_nombre"));
                } catch (JSONException e) {
                    marker.setSnippet("");
                }
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                if (markerIcon != null) {
                    marker.setIcon(markerIcon);
                }
                mMap.getOverlays().add(marker);
            }

            // Dibujar la Polyline que conecta los puntos
            if (rutaPuntos.size() > 1) {
                Polyline polyline = new Polyline();
                polyline.setPoints(rutaPuntos);
                polyline.setWidth(10f);
                polyline.setColor(ContextCompat.getColor(this, R.color.polyline_color));
                polyline.setGeodesic(false);
                mMap.getOverlays().add(polyline);
            }

            // Ajustar la cámara para que se vea toda la ruta
            if (!rutaPuntos.isEmpty()) {
                double north = -90, south = 90, east = -180, west = 180;
                for (GeoPoint p : rutaPuntos) {
                    if (p.getLatitude() > north) north = p.getLatitude();
                    if (p.getLatitude() < south) south = p.getLatitude();
                    if (p.getLongitude() > east) east = p.getLongitude();
                    if (p.getLongitude() < west) west = p.getLongitude();
                }
                // Agregar un pequeño padding
                double latPadding = (north - south) * 0.15;
                double lonPadding = (east - west) * 0.15;
                if (latPadding == 0) latPadding = 0.01;
                if (lonPadding == 0) lonPadding = 0.01;

                BoundingBox boundingBox = new BoundingBox(
                        north + latPadding,
                        east + lonPadding,
                        south - latPadding,
                        west - lonPadding
                );
                mMap.zoomToBoundingBox(boundingBox, true, 100);
            }

            // Refrescar el mapa
            mMap.invalidate();

        } catch (JSONException e) {
            android.util.Log.e("MapaActivity", "Error al procesar JSON de piezas", e);
        }
    }

    /**
     * Determina si el dispositivo es móvil basándose en el tamaño de pantalla
     * @return true si es dispositivo móvil, false si es tablet
     */
    private boolean isMobileDevice() {
        android.content.res.Configuration configuration = getResources().getConfiguration();
        int screenLayout = configuration.screenLayout & android.content.res.Configuration.SCREENLAYOUT_SIZE_MASK;

        return screenLayout == android.content.res.Configuration.SCREENLAYOUT_SIZE_SMALL ||
               screenLayout == android.content.res.Configuration.SCREENLAYOUT_SIZE_NORMAL;
    }
}