package com.rugedit.misenvios;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.rugedit.misenvios.data.HomeData;
import com.rugedit.misenvios.data.TestLoginData;

public class HomeActivity extends AppCompatActivity {

    private HomeData homeData;
    private ImageView companyLogo;
    private TextView usernameText;
    private MaterialButton menuPrincipalButton;
    private TextView novedadesCount, imagenesCount, recorridosAceptarCount, recorridosCerrarCount;
    private View reenviarLoadingContainer;
    private TextView reenviarLoadingText;
    private MaterialButton reenviarButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Configurar edge-to-edge
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));

        // Obtener datos del intent
        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        String selectedCompany = intent.getStringExtra("selectedCompany");

        // Crear objeto de datos
        homeData = new HomeData(username, selectedCompany);

        // Inicializar vistas
        initializeViews();

        // Configurar UI según la empresa
        configureUIForCompany();

        // Configurar listeners
        setupListeners();

        // Mostrar datos
        displayData();
    }

    private void initializeViews() {
        companyLogo = findViewById(R.id.company_logo);
        usernameText = findViewById(R.id.username_text);
        menuPrincipalButton = findViewById(R.id.menu_principal_button);
        novedadesCount = findViewById(R.id.novedades_count);
        imagenesCount = findViewById(R.id.imagenes_count);
        recorridosAceptarCount = findViewById(R.id.recorridos_aceptar_count);
        recorridosCerrarCount = findViewById(R.id.recorridos_cerrar_count);
        reenviarLoadingContainer = findViewById(R.id.reenviar_loading_container);
        reenviarLoadingText = findViewById(R.id.reenviar_loading_text);
        reenviarButton = findViewById(R.id.reenviar_button);
    }

    private void configureUIForCompany() {
        if (homeData.isFlashCompany()) {
            // Configurar para FLASH
            configureForFlash();
        } else if (homeData.isMisenviosCompany()) {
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
        
        // Configurar botón del menú principal
        menuPrincipalButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.flash_blue));
    }

    private void configureForMisenvios() {
        // Logo MIS ENVIOS
        companyLogo.setImageResource(R.drawable.misenvios_logo_blanco);
        
        // Configurar header con fondo verde
        View headerContainer = findViewById(R.id.header_container);
        headerContainer.setBackground(ContextCompat.getDrawable(this, R.drawable.header_background_misenvios));
        
        // Configurar botón del menú principal
        menuPrincipalButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.misenvios_green));
    }

    private void setupListeners() {
        // Botón menú principal
        menuPrincipalButton.setOnClickListener(v -> {
            Intent menuIntent = new Intent(this, MenuPrincipalActivity.class);
            menuIntent.putExtra("selectedCompany", homeData.getSelectedCompany());
            startActivity(menuIntent);
        });

        // Botón reenviar pendientes
        reenviarButton.setOnClickListener(v -> {
            startReenviarPendientesFlow();
        });

        // Botón cerrar sesión
        MaterialButton cerrarSesionButton = findViewById(R.id.cerrar_sesion_button);
        cerrarSesionButton.setOnClickListener(v -> {
            // Volver a la pantalla de login
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Botón privacy & policies
        MaterialButton privacyButton = findViewById(R.id.privacy_policies_button);
        privacyButton.setOnClickListener(v -> {
            // TODO: Implementar navegación a privacy & policies
        });
    }

    private void displayData() {
        // Mostrar nombre de usuario
        usernameText.setText(homeData.getUsername());

        // Mostrar estadísticas
        novedadesCount.setText(String.valueOf(homeData.getNovedadesPendientes()));
        imagenesCount.setText(String.valueOf(homeData.getImagenesPendientes()));
        recorridosAceptarCount.setText(String.valueOf(homeData.getRecorridosSinAceptar()));
        recorridosCerrarCount.setText(String.valueOf(homeData.getRecorridosSinCerrar()));
    }

    private void startReenviarPendientesFlow() {
        showReenviarLoading(R.string.reenviando);
        setInteractionEnabled(false);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Simular finalización de reenvío
            hideReenviarLoading();
            setInteractionEnabled(true);
            Toast.makeText(HomeActivity.this, R.string.luego_a_completarse, Toast.LENGTH_SHORT).show();
        }, 2000);
    }

    private void showReenviarLoading(int messageResId) {
        reenviarLoadingText.setText(messageResId);
        reenviarLoadingContainer.setVisibility(View.VISIBLE);
        reenviarLoadingContainer.setAlpha(0f);
        reenviarLoadingContainer.animate().alpha(1f).setDuration(200).start();
    }

    private void updateReenviarLoadingText(int messageResId) {
        reenviarLoadingText.setText(messageResId);
    }

    private void hideReenviarLoading() {
        reenviarLoadingContainer.animate().alpha(0f).setDuration(200).withEndAction(() -> {
            reenviarLoadingContainer.setVisibility(View.GONE);
        }).start();
    }

    private void setInteractionEnabled(boolean enabled) {
        menuPrincipalButton.setEnabled(enabled);
        reenviarButton.setEnabled(enabled);
        
        // Cambiar color del botón reenviar según el estado
        if (enabled) {
            reenviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
        } else {
            reenviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        }
    }
}
