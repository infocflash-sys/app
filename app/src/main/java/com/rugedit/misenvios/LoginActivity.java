package com.rugedit.misenvios;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.rugedit.misenvios.data.TestLoginData;

/**
 * LoginActivity - Pantalla de inicio de sesión
 * Implementa edge-to-edge y manejo completo del login
 */
public class LoginActivity extends AppCompatActivity {

    // Views
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private MaterialCardView flashOption;
    private MaterialCardView misenviosOption;
    private ImageView flashLogo;
    private ImageView misenviosLogo;
    private TextView errorMessage;
    private MaterialButton loginButton;
    private TextView helpLink;
    private LinearLayout loadingContainer;
    private ProgressBar loadingProgress;
    private TextView loadingText;

    // Estado
    private String selectedCompany = null;
    private boolean isFlashSelected = false;
    private boolean isMisenviosSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        
        setContentView(R.layout.activity_login);
        
        initializeViews();
        setupListeners();
        updateLoginButtonState();
    }

    private void initializeViews() {
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);
        flashOption = findViewById(R.id.flash_option);
        misenviosOption = findViewById(R.id.misenvios_option);
        flashLogo = findViewById(R.id.flash_logo);
        misenviosLogo = findViewById(R.id.misenvios_logo);
        errorMessage = findViewById(R.id.error_message);
        loginButton = findViewById(R.id.login_button);
        helpLink = findViewById(R.id.help_link);
        loadingContainer = findViewById(R.id.loading_container);
        loadingProgress = findViewById(R.id.loading_progress);
        loadingText = findViewById(R.id.loading_text);
    }

    private void setupListeners() {
        // Listeners para los campos de texto
        usernameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLoginButtonState();
                hideErrorMessage();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        passwordInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLoginButtonState();
                hideErrorMessage();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Listener para la opción FLASH
        flashOption.setOnClickListener(v -> {
            selectFlashCompany();
        });

        // Listener para la opción MIS ENVIOS
        misenviosOption.setOnClickListener(v -> {
            selectMisenviosCompany();
        });

        // Listener para el botón de login
        loginButton.setOnClickListener(v -> {
            performLogin();
        });

        // Listener para el enlace de ayuda
        helpLink.setOnClickListener(v -> {
            // TODO: Implementar funcionalidad de ayuda
            showHelpMessage();
        });
    }

    private void selectFlashCompany() {
        // Deseleccionar MIS ENVIOS
        isMisenviosSelected = false;
        misenviosOption.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
        misenviosOption.setStrokeColor(ContextCompat.getColor(this, R.color.black));
        misenviosLogo.setImageResource(R.drawable.misenvios_logo_color);

        // Seleccionar FLASH
        isFlashSelected = true;
        selectedCompany = TestLoginData.COMPANY_FLASH;
        flashOption.setCardBackgroundColor(ContextCompat.getColor(this, R.color.flash_blue));
        flashOption.setStrokeColor(ContextCompat.getColor(this, R.color.flash_blue));
        flashLogo.setImageResource(R.drawable.flash_logo_blanco);

        updateLoginButtonState();
        hideErrorMessage();
    }

    private void selectMisenviosCompany() {
        // Deseleccionar FLASH
        isFlashSelected = false;
        flashOption.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));
        flashOption.setStrokeColor(ContextCompat.getColor(this, R.color.black));
        flashLogo.setImageResource(R.drawable.flash_logo_color);

        // Seleccionar MIS ENVIOS
        isMisenviosSelected = true;
        selectedCompany = TestLoginData.COMPANY_MISENVIOS;
        misenviosOption.setCardBackgroundColor(ContextCompat.getColor(this, R.color.misenvios_green));
        misenviosOption.setStrokeColor(ContextCompat.getColor(this, R.color.misenvios_green));
        misenviosLogo.setImageResource(R.drawable.misenvios_logo_blanco);

        updateLoginButtonState();
        hideErrorMessage();
    }

    private void updateLoginButtonState() {
        String username = usernameInput.getText() != null ? usernameInput.getText().toString() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        boolean canLogin = !username.trim().isEmpty() && 
                          !password.trim().isEmpty() && 
                          (isFlashSelected || isMisenviosSelected);

        loginButton.setEnabled(canLogin);
    }

    private void performLogin() {
        String username = usernameInput.getText() != null ? usernameInput.getText().toString() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        // Mostrar indicador de carga
        showLoading();

        // Simular proceso de verificación (en producción esto sería una llamada a API)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Validar login
            if (TestLoginData.isValidLogin(username, password, selectedCompany)) {
                // Login exitoso
                hideLoading();
                hideErrorMessage();
                
                // Ir a la pantalla de inicio con datos del usuario
                Intent homeIntent = new Intent(LoginActivity.this, HomeActivity.class);
                homeIntent.putExtra("username", username);
                homeIntent.putExtra("selectedCompany", selectedCompany);
                startActivity(homeIntent);
                
                // Finalizar esta actividad para evitar que el usuario regrese
                finish();
            } else {
                // Mostrar mensaje de error
                hideLoading();
                String errorMsg = TestLoginData.getErrorMessage(username, password, selectedCompany);
                showErrorMessage(errorMsg);
            }
        }, 2000); // Simular 2 segundos de carga
    }

    /*
    // En lugar de:
new Handler(Looper.getMainLooper()).postDelayed(() -> {
    // Simulación
}, 2000);

// Se puede usar:
apiService.login(username, password, selectedCompany)
    .enqueue(new Callback<LoginResponse>() {
        @Override
        public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
            hideLoading();
            // Manejar respuesta
        }

        @Override
        public void onFailure(Call<LoginResponse> call, Throwable t) {
            hideLoading();
    */


    private void showErrorMessage(String message) {
        if (message != null) {
            errorMessage.setText(message);
            errorMessage.setVisibility(View.VISIBLE);
        }
    }

    private void hideErrorMessage() {
        errorMessage.setVisibility(View.GONE);
    }

    private void showHelpMessage() {
        // Por ahora solo ocultamos el mensaje de error
        hideErrorMessage();
    }

    private void showLoading() {
        // Mostrar indicador de carga
        loadingContainer.setVisibility(View.VISIBLE);
        
        // Deshabilitar interacción
        setInteractionEnabled(false);
        
        // Cambiar texto del botón
        loginButton.setText(R.string.verificando_credenciales);
    }

    private void hideLoading() {
        // Ocultar indicador de carga
        loadingContainer.setVisibility(View.GONE);
        
        // Habilitar interacción
        setInteractionEnabled(true);
        
        // Restaurar texto del botón
        loginButton.setText(R.string.ingresar);
    }

    private void setInteractionEnabled(boolean enabled) {
        // Habilitar/deshabilitar campos de entrada
        usernameInput.setEnabled(enabled);
        passwordInput.setEnabled(enabled);
        
        // Habilitar/deshabilitar opciones de empresa
        flashOption.setEnabled(enabled);
        misenviosOption.setEnabled(enabled);
        
        // Habilitar/deshabilitar botón de login
        loginButton.setEnabled(enabled && isLoginDataValid());
        
        // Habilitar/deshabilitar enlace de ayuda
        helpLink.setEnabled(enabled);
    }

    private boolean isLoginDataValid() {
        String username = usernameInput.getText() != null ? usernameInput.getText().toString() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";
        
        return !username.trim().isEmpty() && 
               !password.trim().isEmpty() && 
               (isFlashSelected || isMisenviosSelected);
    }
}
