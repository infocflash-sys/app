package com.rugedit.misenvios;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.rugedit.misenvios.data.TestLoginData;

public class MapaActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ImageView companyLogo;
    private ImageView backButton;
    private TextView titleTextView;
    private GoogleMap mMap;
    private String selectedCompany;
    private String selectedRecorrido;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Restringir orientación solo para dispositivos móviles (no tablets)
        if (isMobileDevice()) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        // Configurar edge-to-edge
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));

        setContentView(R.layout.activity_mapa);

        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        selectedRecorrido = intent.getStringExtra("selectedRecorrido");

        // Inicializar vistas
        companyLogo = findViewById(R.id.company_logo);
        backButton = findViewById(R.id.back_button);
        titleTextView = findViewById(R.id.title_text);

        // Configurar UI según la empresa
        configureUIForCompany();

        // Configurar título con número de recorrido
        String titleText = "Mapa - Recorrido: " + selectedRecorrido;
        titleTextView.setText(titleText);

        // Configurar botón regresar
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        // Configurar mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void configureUIForCompany() {
        if (TestLoginData.COMPANY_FLASH.equals(selectedCompany)) {
            // Configurar para FLASH
            configureForFlash();
        } else if (TestLoginData.COMPANY_MISENVIOS.equals(selectedCompany)) {
            // Configurar para MIS ENVIOS
            configureForMisenvios();
        }
    }

    private void configureForFlash() {
        // Logo FLASH
        companyLogo.setImageResource(R.drawable.flash_logo_blanco);

        // Configurar header con fondo azul
        View headerContainer = findViewById(R.id.header_container);
        headerContainer.setBackground(ContextCompat.getDrawable(this, R.drawable.header_background_flash));
    }

    private void configureForMisenvios() {
        // Logo MIS ENVIOS
        companyLogo.setImageResource(R.drawable.misenvios_logo_blanco);

        // Configurar header con fondo verde
        View headerContainer = findViewById(R.id.header_container);
        headerContainer.setBackground(ContextCompat.getDrawable(this, R.drawable.header_background_misenvios));
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Configurar posición inicial del mapa (ejemplo: Buenos Aires)
        LatLng buenosAires = new LatLng(-34.6118, -58.3960);
        mMap.moveCamera(com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(buenosAires, 10));

        // Agregar un marcador de ejemplo
        mMap.addMarker(new MarkerOptions()
                .position(buenosAires)
                .title("Buenos Aires"));

        // Aquí puedes agregar más marcadores según los datos de recorridos
        // Por ejemplo, marcadores para cada pieza del recorrido seleccionado
    }
    
    /**
     * Determina si el dispositivo es móvil basándose en el tamaño de pantalla
     * @return true si es dispositivo móvil, false si es tablet
     */
    private boolean isMobileDevice() {
        Configuration configuration = getResources().getConfiguration();
        int screenLayout = configuration.screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK;
        
        // SCREENLAYOUT_SIZE_SMALL, SCREENLAYOUT_SIZE_NORMAL = móvil
        // SCREENLAYOUT_SIZE_LARGE, SCREENLAYOUT_SIZE_XLARGE = tablet
        return screenLayout == Configuration.SCREENLAYOUT_SIZE_SMALL || 
               screenLayout == Configuration.SCREENLAYOUT_SIZE_NORMAL;
    }
}
