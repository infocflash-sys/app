package com.rugedit.misenvios;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.rugedit.misenvios.data.MenuData;
import com.rugedit.misenvios.data.TestLoginData;

/**
 * MenuPrincipalActivity - Pantalla del menú principal
 * Muestra lista de recorridos con estados y navegación
 */
public class MenuPrincipalActivity extends AppCompatActivity {

    // Views
    private ImageView companyLogo;
    private ImageView backButton;
    private LinearLayout recorridosContainer;
    private LinearLayout loadingContainer;
    private TextView loadingText;
    private MaterialButton actualizarButton;
    private MenuData menuData;
    private String selectedCompany;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        
        setContentView(R.layout.activity_menu_principal);
        
        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        
        // Inicializar datos
        menuData = new MenuData();
        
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
        backButton = findViewById(R.id.back_button);
        recorridosContainer = findViewById(R.id.recorridos_container);
        loadingContainer = findViewById(R.id.loading_container);
        loadingText = findViewById(R.id.loading_text);
        actualizarButton = findViewById(R.id.actualizar_button);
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

        // Botón actualizar
        actualizarButton.setOnClickListener(v -> {
            refreshData();
        });
    }

    private void displayData() {
        // Mostrar indicador de carga inicialmente
        showLoading(R.string.cargando_recorridos);
        
        // Simular carga de datos (en producción esto sería una llamada real al servidor)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Limpiar contenedor
            recorridosContainer.removeAllViews();

            // llamadas a la API para obtener datos
            
            // Agregar filas de datos
            for (MenuData.RecorridoItem item : menuData.getRecorridos()) {
                View rowView = createRowView(item);
                recorridosContainer.addView(rowView);
            }
            
            // Ocultar indicador de carga
            hideLoading();
        }, 1500); // 1.5 segundos de simulación
    }

    private View createRowView(MenuData.RecorridoItem item) {
        // Crear LinearLayout para la fila
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setPadding(12, 30, 12, 30); // Aumentar padding vertical para más altura
        
        // Configurar color de fondo según el estado usando selectores que incluyen efectos de click
        if (item.isAceptado()) {
            rowLayout.setBackground(ContextCompat.getDrawable(this, R.drawable.table_row_background_aceptado_selector));
        } else {
            rowLayout.setBackground(ContextCompat.getDrawable(this, R.drawable.table_row_background_pendiente_selector));
        }
        
        // Columna 1: Recorrido
        TextView codigoText = new TextView(this);
        codigoText.setLayoutParams(new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        ));
        codigoText.setText(item.getCodigo());
        codigoText.setTextColor(ContextCompat.getColor(this, R.color.text_primary_light));
        codigoText.setTextSize(14);
        codigoText.setGravity(android.view.Gravity.CENTER);
        
        // Columna 2: Pendientes
        TextView pendientesText = new TextView(this);
        pendientesText.setLayoutParams(new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        ));
        pendientesText.setText(String.valueOf(item.getPendientes()));
        pendientesText.setTextColor(ContextCompat.getColor(this, R.color.text_primary_light));
        pendientesText.setTextSize(14);
        pendientesText.setGravity(android.view.Gravity.CENTER);
        
        // Columna 3: Vencimiento
        TextView vencimientoText = new TextView(this);
        vencimientoText.setLayoutParams(new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        ));
        vencimientoText.setText(item.getVencimiento());
        vencimientoText.setTextColor(ContextCompat.getColor(this, R.color.text_primary_light));
        vencimientoText.setTextSize(14);
        vencimientoText.setGravity(android.view.Gravity.CENTER);
        
        // Agregar columnas a la fila
        rowLayout.addView(codigoText);
        rowLayout.addView(pendientesText);
        rowLayout.addView(vencimientoText);
        
        // Hacer la fila clickeable para navegar a RecorridosActivity
        rowLayout.setClickable(true);
        rowLayout.setFocusable(true);
        rowLayout.setOnClickListener(v -> {
            Intent intent = new Intent(this, RecorridosActivity.class);
            intent.putExtra("selectedCompany", selectedCompany);
            intent.putExtra("selectedRecorrido", item.getCodigo());
            startActivity(intent);
        });
        
        return rowLayout;
    }

    private void refreshData() {
        // Deshabilitar botón para evitar múltiples clicks
        actualizarButton.setEnabled(false);
        actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        
        // Mostrar loading
        showLoading(R.string.actualizando_datos);
        
        // Simular delay de red
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Recargar datos
            menuData = new MenuData();
            
            // Limpiar contenedor
            recorridosContainer.removeAllViews();
            
            // Agregar filas de datos
            for (MenuData.RecorridoItem item : menuData.getRecorridos()) {
                View rowView = createRowView(item);
                recorridosContainer.addView(rowView);
            }
            
            // Ocultar loading
            hideLoading();
            
            // Habilitar botón nuevamente
            actualizarButton.setEnabled(true);
            actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
        }, 2000);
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
}
