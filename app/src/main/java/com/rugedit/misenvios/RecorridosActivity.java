package com.rugedit.misenvios;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.rugedit.misenvios.data.RecorridoData;
import com.rugedit.misenvios.data.TestLoginData;

import java.util.List;

/**
 * RecorridosActivity - Pantalla de recorridos
 * Muestra lista de piezas con estados y funcionalidad de búsqueda
 */
public class RecorridosActivity extends AppCompatActivity {

    // Views
    private ImageView companyLogo;
    private ImageView backButton;
    private LinearLayout piezasContainer;
    private LinearLayout loadingContainer;
    private TextView loadingText;
    private TextInputEditText searchInput;
    private MaterialButton actualizarButton;
    private MaterialButton verMapaButton;
    
    // Data
    private RecorridoData recorridoData;
    private String selectedCompany;
    private String selectedRecorrido;
    private List<RecorridoData.PiezaItem> piezasActuales;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        
        setContentView(R.layout.activity_recorridos);
        
        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        selectedRecorrido = intent.getStringExtra("selectedRecorrido");
        
        // Inicializar datos según el recorrido seleccionado
        recorridoData = new RecorridoData(selectedRecorrido);
        piezasActuales = recorridoData.getPiezas();
        
        // Inicializar vistas
        initializeViews();
        
        // Configurar UI según la empresa
        configureUIForCompany();
        
        // Configurar listeners
        setupListeners();
        
        // Mostrar loading inicial y luego datos
        showLoading(R.string.cargando_piezas);
        
        // Simular carga de datos (en producción esto sería una llamada real al servidor)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Ocultar loading y mostrar datos
            hideLoading();
            displayData();
        }, 1500); // 1.5 segundos de simulación
    }

    private void initializeViews() {
        companyLogo = findViewById(R.id.company_logo);
        backButton = findViewById(R.id.back_button);
        piezasContainer = findViewById(R.id.piezas_container);
        loadingContainer = findViewById(R.id.loading_container);
        loadingText = findViewById(R.id.loading_text);
        searchInput = findViewById(R.id.search_input);
        actualizarButton = findViewById(R.id.actualizar_button);
        verMapaButton = findViewById(R.id.ver_mapa_button);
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

    private void setupListeners() {
        // Botón volver
        backButton.setOnClickListener(v -> {
            finish();
        });

        // Campo de búsqueda
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Búsqueda en tiempo real
                String query = s.toString();
                realizarBusqueda(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Botón actualizar
        actualizarButton.setOnClickListener(v -> {
            actualizarDatos();
        });

        // Botón ver en mapa
        verMapaButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MapaActivity.class);
            intent.putExtra("selectedCompany", selectedCompany);
            intent.putExtra("selectedRecorrido", selectedRecorrido);
            startActivity(intent);
        });

        // Botón de información
        ImageView infoButton = findViewById(R.id.info_button);
        infoButton.setOnClickListener(v -> mostrarDialogoEstados());
    }

    private void realizarBusqueda(String query) {
        piezasActuales = recorridoData.buscarPiezas(query);
        displayData();
    }

    private void actualizarDatos() {
        // Simular actualización - solo deshabilitar botón actualizar
        actualizarButton.setEnabled(false);
        
        // Cambiar color del botón actualizar a gris
        actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        
        // Mostrar loading
        showLoading(R.string.actualizando_datos);
        
        // Simular delay de red
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Recargar datos del recorrido específico
            recorridoData = new RecorridoData(selectedRecorrido);
            piezasActuales = recorridoData.getPiezas();
            
            // Limpiar búsqueda
            searchInput.setText("");
            
            // Ocultar loading
            hideLoading();
            
            // Restaurar botón actualizar
            actualizarButton.setEnabled(true);
            actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
            
            // Mostrar datos actualizados
            displayData();
        }, 2000);
    }

    private void displayData() {
        piezasContainer.removeAllViews();
        
        for (int i = 0; i < piezasActuales.size(); i++) {
            RecorridoData.PiezaItem pieza = piezasActuales.get(i);
            View piezaView = createPiezaView(pieza, i + 1);
            piezasContainer.addView(piezaView);
            
            // Separador entre elementos (excepto el último)
            if (i < piezasActuales.size() - 1) {
                View separator = new View(this);
                separator.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
                separator.setBackgroundColor(ContextCompat.getColor(this, R.color.button_disabled_gray));
                piezasContainer.addView(separator);
            }
        }
    }

    private View createPiezaView(RecorridoData.PiezaItem pieza, int numero) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_pieza, null);
        
        // Configurar número de pieza con numeración secuencial
        TextView numeroView = view.findViewById(R.id.pieza_numero);
        String piezaValor = pieza.getNumeroPieza();
        int numeroSecuencial = pieza.getNumeroSecuencial();
        numeroView.setText(numeroSecuencial + ") " + getString(R.string.label_pieza, piezaValor));
        
        // Configurar destinatario
        TextView destinatarioView = view.findViewById(R.id.pieza_destinatario);
        String destinatarioValor = pieza.getDestinatario();
        destinatarioView.setText(getString(R.string.label_destinatario, destinatarioValor));
        
        // Configurar domicilio
        TextView domicilioView = view.findViewById(R.id.pieza_domicilio);
        String domicilioValor = pieza.getDomicilio();
        domicilioView.setText(getString(R.string.label_domicilio, domicilioValor));
        
        // Configurar localidad
        TextView localidadView = view.findViewById(R.id.pieza_localidad);
        String localidadValor = pieza.getLocalidad();
        localidadView.setText(getString(R.string.label_localidad, localidadValor));
        
        // Configurar indicador de estado
        View estadoIndicator = view.findViewById(R.id.estado_indicator);
        TextView exclamationMark = view.findViewById(R.id.exclamation_mark);
        
        switch (pieza.getEstado()) {
            case RecorridoData.ESTADO_1:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_1));
                exclamationMark.setVisibility(View.GONE);
                break;
            case RecorridoData.ESTADO_2:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_2));
                exclamationMark.setVisibility(View.GONE);
                break;
            case RecorridoData.ESTADO_3:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_3));
                exclamationMark.setVisibility(View.GONE);
                break;
            case RecorridoData.ESTADO_4:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_4));
                exclamationMark.setVisibility(View.GONE);
                break;
            case RecorridoData.ESTADO_5:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_5));
                exclamationMark.setVisibility(View.VISIBLE);
                break;
        }
        
        // Configurar click listener para navegar a envio de novedades
        view.setOnClickListener(v -> {
            Intent intent = new Intent(this, EnvioNovedadesActivity.class);
            intent.putExtra("selectedCompany", selectedCompany);
            intent.putExtra("selectedRecorrido", selectedRecorrido);
            intent.putExtra("selectedPieza", pieza.getNumeroPieza());
            startActivity(intent);
        });
        
        return view;
    }
    
    private void showLoading(int messageResId) {
        loadingText.setText(messageResId);
        loadingContainer.setVisibility(View.VISIBLE);
        loadingContainer.setAlpha(0f);
        loadingContainer.animate().alpha(1f).setDuration(300).start();
    }
    
    private void hideLoading() {
        loadingContainer.animate().alpha(0f).setDuration(300).withEndAction(() -> {
            loadingContainer.setVisibility(View.GONE);
        }).start();
    }

    private void mostrarDialogoEstados() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_estados_info, null);
        builder.setView(dialogView);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
