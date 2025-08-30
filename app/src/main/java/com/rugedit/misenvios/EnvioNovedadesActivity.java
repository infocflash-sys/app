package com.rugedit.misenvios;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.rugedit.misenvios.data.TestLoginData;

import java.util.Arrays;
import java.util.List;

/**
 * EnvioNovedadesActivity - Pantalla de envío de novedades
 * Permite registrar novedades con datos de recepción y fotografía
 */
public class EnvioNovedadesActivity extends AppCompatActivity {

    // Views
    private ImageView companyLogo;
    private ImageView backButton;
    private Spinner estadoSpinner;
    private Spinner vinculoSpinner;
    private TextInputEditText dniInput;
    private TextInputEditText nombreInput;
    private TextInputEditText fechaNacimientoInput;
    private MaterialButton tomarFotoButton;
    private TextView imagenStatus;
    private ProgressBar imagenProgress;
    private MaterialButton enviarButton;
    
    // Data
    private String selectedCompany;
    private String selectedRecorrido;
    private String selectedPieza;
    private boolean imagenCargada = false;
    
    // ActivityResultLauncher para la cámara
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        
        setContentView(R.layout.activity_envio_novedades);
        
        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        selectedRecorrido = intent.getStringExtra("selectedRecorrido");
        selectedPieza = intent.getStringExtra("selectedPieza");
        
        // Inicializar vistas
        initializeViews();
        
        // Configurar UI según la empresa
        configureUIForCompany();
        
        // Configurar dropdowns
        setupDropdowns();
        
        // Configurar ActivityResultLauncher
        setupActivityResultLauncher();
        
        // Configurar listeners
        setupListeners();
    }

    private void initializeViews() {
        companyLogo = findViewById(R.id.company_logo);
        backButton = findViewById(R.id.back_button);
        estadoSpinner = findViewById(R.id.estado_spinner);
        vinculoSpinner = findViewById(R.id.vinculo_spinner);
        dniInput = findViewById(R.id.dni_input);
        nombreInput = findViewById(R.id.nombre_input);
        fechaNacimientoInput = findViewById(R.id.fecha_nacimiento_input);
        tomarFotoButton = findViewById(R.id.tomar_foto_button);
        imagenStatus = findViewById(R.id.imagen_status);
        imagenProgress = findViewById(R.id.imagen_progress);
        enviarButton = findViewById(R.id.enviar_button);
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

    private void setupDropdowns() {
        // Configurar spinner de Estado
        List<String> estados = Arrays.asList(
            "Estado",
            "Pendiente de entrega",
            "No se encuentra en domicilio",
            "Rechaza el envío",
            "Domicilio incorrecto",
            "Fallecimiento del destinatario",
            "Otro"
        );
        ArrayAdapter<String> estadoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, estados);
        estadoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estadoSpinner.setAdapter(estadoAdapter);

        // Configurar spinner de Vínculo
        List<String> vinculos = Arrays.asList(
            "Vínculo",
            "Familiar directo",
            "Vecino",
            "Portero",
            "Administrador",
            "Otro"
        );
        ArrayAdapter<String> vinculoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, vinculos);
        vinculoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        vinculoSpinner.setAdapter(vinculoAdapter);
    }

    private void setupActivityResultLauncher() {
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    imagenCargada = true;
                    mostrarEstadoImagen(R.string.imagen_cargada_correctamente, R.color.recorrido_aceptado, false);
                } else {
                    imagenCargada = false;
                    mostrarEstadoImagen(R.string.imagen_no_cargada, R.color.error_red, false);
                }
            }
        );
    }

    private void setupListeners() {
        // Botón volver
        backButton.setOnClickListener(v -> {
            finish();
        });

        // Formatear DNI automáticamente
        dniInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString().replaceAll("\\D", "");
                if (!text.isEmpty()) {
                    StringBuilder formatted = new StringBuilder();
                    for (int i = 0; i < text.length() && i < 8; i++) {
                        if (i == 2 || i == 5) {
                            formatted.append(".");
                        }
                        formatted.append(text.charAt(i));
                    }
                    if (!formatted.toString().equals(s.toString())) {
                        dniInput.setText(formatted.toString());
                        dniInput.setSelection(formatted.length());
                    }
                }
            }
        });

        // Formatear fecha de nacimiento automáticamente
        fechaNacimientoInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString().replaceAll("\\D", "");
                if (!text.isEmpty()) {
                    StringBuilder formatted = new StringBuilder();
                    for (int i = 0; i < text.length() && i < 8; i++) {
                        if (i == 2 || i == 4) {
                            formatted.append("/");
                        }
                        formatted.append(text.charAt(i));
                    }
                    if (!formatted.toString().equals(s.toString())) {
                        fechaNacimientoInput.setText(formatted.toString());
                        fechaNacimientoInput.setSelection(formatted.length());
                    }
                }
            }
        });

        // Botón tomar fotografía -> abrir activity integrada de cámara
        tomarFotoButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, TomarFotografiaActivity.class);
            cameraLauncher.launch(intent);
        });

        // Botón enviar
        enviarButton.setOnClickListener(v -> {
            enviarNovedad();
        });
    }



    private void mostrarEstadoImagen(int textoResId, int colorResId, boolean mostrarProgress) {
        imagenStatus.setText(textoResId);
        imagenStatus.setTextColor(ContextCompat.getColor(this, colorResId));
        imagenStatus.setVisibility(View.VISIBLE);
        
        if (mostrarProgress) {
            imagenProgress.setVisibility(View.VISIBLE);
        } else {
            imagenProgress.setVisibility(View.GONE);
        }
    }

    private void enviarNovedad() {
        // Validar campos obligatorios
        if (!validarCampos()) {
            return;
        }
        
        // Deshabilitar botón durante el envío
        enviarButton.setEnabled(false);
        enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        
        // Simular envío
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Simular éxito
            // TODO: Implementar envío real al servidor
            
            // Habilitar botón nuevamente
            enviarButton.setEnabled(true);
            enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
            
            // Volver a la pantalla anterior
            finish();
        }, 1500);
    }

    private boolean validarCampos() {
        boolean valido = true;
        
        // Validar Estado
        if (estadoSpinner.getSelectedItemPosition() == 0) {
            // Mostrar Toast de error
            Toast.makeText(this, "Seleccione un estado", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        
        // Validar Vínculo
        if (vinculoSpinner.getSelectedItemPosition() == 0) {
            // Mostrar Toast de error
            Toast.makeText(this, "Seleccione un vínculo", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        
        // Validar DNI
        String dniText = dniInput.getText() != null ? dniInput.getText().toString() : "";
        if (dniText.trim().isEmpty()) {
            dniInput.setError("Ingrese el DNI");
            valido = false;
        }
        
        // Validar Nombre
        String nombreText = nombreInput.getText() != null ? nombreInput.getText().toString() : "";
        if (nombreText.trim().isEmpty()) {
            nombreInput.setError("Ingrese el nombre");
            valido = false;
        }
        
        // Validar Fecha de Nacimiento
        String fechaText = fechaNacimientoInput.getText() != null ? fechaNacimientoInput.getText().toString() : "";
        if (fechaText.trim().isEmpty()) {
            fechaNacimientoInput.setError("Ingrese la fecha de nacimiento");
            valido = false;
        }
        
        return valido;
    }
}
