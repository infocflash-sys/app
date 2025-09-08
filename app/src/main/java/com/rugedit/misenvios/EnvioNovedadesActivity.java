package com.rugedit.misenvios;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.utils.CompanyUIHelper;

import java.util.Arrays;
import java.util.List;

import android.graphics.Rect;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


/**
 * EnvioNovedadesActivity - Pantalla de envío de novedades
 * Permite registrar novedades con datos de recepción y fotografía
 */
public class EnvioNovedadesActivity extends AppCompatActivity {

    // Views
    private ImageView companyLogo;
    private ImageView backButton;
    private Spinner estadoSpinner;
    private AutoCompleteTextView vinculoAutoComplete;
    private TextInputEditText dniInput;
    private TextInputEditText nombreInput;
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

        // Habilitar EdgeToEdge
        EdgeToEdge.enable(this);
        
        setContentView(R.layout.activity_envio_novedades);

        // Manejar insets para el teclado y las barras del sistema
        View mainScrollView = findViewById(R.id.main_scroll_view);
        ViewCompat.setOnApplyWindowInsetsListener(mainScrollView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());

            // Aplicar padding para las barras del sistema y el teclado
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                Math.max(systemBars.bottom, ime.bottom)
            );

            return WindowInsetsCompat.CONSUMED;
        });
        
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
        
        // Establecer estado inicial de los campos
        updateFieldStates();
    }

    private void initializeViews() {
        companyLogo = findViewById(R.id.company_logo);
        backButton = findViewById(R.id.back_button);
        estadoSpinner = findViewById(R.id.estado_spinner);
        vinculoAutoComplete = findViewById(R.id.vinculo_autocomplete);
        dniInput = findViewById(R.id.dni_input);
        nombreInput = findViewById(R.id.nombre_input);
        tomarFotoButton = findViewById(R.id.tomar_foto_button);
        imagenStatus = findViewById(R.id.imagen_status);
        imagenProgress = findViewById(R.id.imagen_progress);
        enviarButton = findViewById(R.id.enviar_button);
    }

    private void configureUIForCompany() {
        View headerContainer = findViewById(R.id.header_container);
        CompanyUIHelper.configureCompanyUI(this, selectedCompany, companyLogo, headerContainer);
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
            "Enviado",
            "Otro"
        );
        ArrayAdapter<String> estadoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, estados);
        estadoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estadoSpinner.setAdapter(estadoAdapter);

        // Configurar AutoCompleteTextView de Vínculo
        List<String> vinculos = Arrays.asList(
            "Familiar directo",
            "Vecino",
            "Portero",
            "Administrador",
            "Otro"
        );
        ArrayAdapter<String> vinculoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, vinculos);
        vinculoAutoComplete.setAdapter(vinculoAdapter);
        vinculoAutoComplete.setThreshold(0); // Mostrar todas las opciones al tocar el campo
        
        // Mostrar dropdown al tocar el campo
        vinculoAutoComplete.setOnClickListener(v -> {
            vinculoAutoComplete.showDropDown();
        });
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

        // Listener para cambios en el spinner de estado
        estadoSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateFieldStates();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                updateFieldStates();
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

        // Listener de foco combinado para autoscroll Y dropdown
        View.OnFocusChangeListener combinedFocusListener = (view, hasFocus) -> {
            if (hasFocus) {
                // --- DIAGNOSTIC ---
                Toast.makeText(EnvioNovedadesActivity.this, "Focus on: " + view.getClass().getSimpleName(), Toast.LENGTH_SHORT).show();

                // Lógica específica para AutoCompleteTextView
                if (view.getId() == R.id.vinculo_autocomplete) {
                    ((AutoCompleteTextView) view).showDropDown();
                }

                // Lógica de autoscroll para todos los campos
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    // --- DIAGNOSTIC ---
                    Toast.makeText(EnvioNovedadesActivity.this, "Scrolling now...", Toast.LENGTH_SHORT).show();

                    Rect rect = new Rect(0, 0, view.getWidth(), view.getHeight());
                    view.requestRectangleOnScreen(rect, false);
                }, 300); // Aumentar retraso para diagnóstico
            }
        };

        // Aplicar el listener combinado a todos los campos
        vinculoAutoComplete.setOnFocusChangeListener(combinedFocusListener);
        dniInput.setOnFocusChangeListener(combinedFocusListener);
        nombreInput.setOnFocusChangeListener(combinedFocusListener);
    }



    private void updateFieldStates() {
        int selectedPosition = estadoSpinner.getSelectedItemPosition();
        boolean isEnviado = selectedPosition == 6; // "Enviado" está en la posición 6
        
        // Habilitar/deshabilitar campos según el estado
        vinculoAutoComplete.setEnabled(isEnviado);
        dniInput.setEnabled(isEnviado);
        nombreInput.setEnabled(isEnviado);
        tomarFotoButton.setEnabled(isEnviado);
        
        // Cambiar colores según el estado
        int textColor = isEnviado ? ContextCompat.getColor(this, R.color.text_primary_light) : ContextCompat.getColor(this, R.color.button_disabled_gray);
        vinculoAutoComplete.setTextColor(textColor);
        dniInput.setTextColor(textColor);
        nombreInput.setTextColor(textColor);
        
        // Limpiar campos si no es estado "Enviado"
        if (!isEnviado) {
            vinculoAutoComplete.setText("");
            dniInput.setText("");
            nombreInput.setText("");
            imagenCargada = false;
            imagenStatus.setVisibility(View.GONE);
        }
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
            Toast.makeText(this, "Seleccione un estado", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        
        int selectedPosition = estadoSpinner.getSelectedItemPosition();
        boolean isEnviado = selectedPosition == 6; // "Enviado" está en la posición 6
        
        // Si el estado es "Enviado", validar campos adicionales
        if (isEnviado) {
            // Validar Vínculo
            String vinculoText = vinculoAutoComplete.getText() != null ? vinculoAutoComplete.getText().toString() : "";
            if (vinculoText.trim().isEmpty()) {
                vinculoAutoComplete.setError("Seleccione un vínculo");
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
            
            // Validar que la imagen esté cargada
            if (!imagenCargada) {
                Toast.makeText(this, "Debe tomar una fotografía", Toast.LENGTH_SHORT).show();
                valido = false;
            }
        }
        
        return valido;
    }
}
