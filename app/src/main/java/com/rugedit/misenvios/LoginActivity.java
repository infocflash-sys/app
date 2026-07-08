package com.rugedit.misenvios;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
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
import com.rugedit.misenvios.sql.Json.Estados;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.Json.Usuarios;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_destinatarios;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_destinatarios;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_empresas;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_estados;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_gps;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_imagenes;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_mensajes;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_piezas;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_piezas_estados;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_piezas_estados_negados;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_recorridos;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_usuarios;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.tablas.usuarios;
import com.rugedit.misenvios.webs.Responses.BaseDestinatariosResponse;
import com.rugedit.misenvios.webs.Responses.BaseEstadosResponse;
import com.rugedit.misenvios.webs.Responses.UserResponse;
import com.rugedit.misenvios.webs.callbacks.DestinatariosCallback;
import com.rugedit.misenvios.webs.callbacks.EstadosCallback;
import com.rugedit.misenvios.webs.callbacks.UsersCallback;
import com.rugedit.misenvios.webs.requests.BaseDestinatariosRequest;
import com.rugedit.misenvios.webs.requests.BaseEstadosRequest;
import com.rugedit.misenvios.webs.requests.UserRequest;
import com.rugedit.misenvios.webs.requests.VersionesRequest;
import com.rugedit.misenvios.webs.run.run_destinatarios;
import com.rugedit.misenvios.webs.run.run_estados;
import com.rugedit.misenvios.webs.run.run_usuarios;
import com.rugedit.misenvios.webs.run.run_versiones;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.List;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;

import com.rugedit.misenvios.webs.callbacks.DestinatariosCallback;
import com.rugedit.misenvios.webs.callbacks.EstadosCallback;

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
    Context context;
    Activity activity;
    Querys querys;

    String TAG = "Log My_LoginActivity: ";

    FuncionesGlobales funciones;
    ServicioExecutor executor;

    //ConsultasAsyncCore consultasCore;

    Core_de_estados core_de_estados;
    Core_de_empresas core_de_empresas;
    Core_de_usuarios core_de_usuarios;
    Core_de_destinatarios core_de_destinatarios;
    Core_de_gps core_de_gps;
    Core_de_imagenes core_de_imagenes;
    Core_de_mensajes core_de_mensajes;
    Core_de_piezas core_de_piezas;
    Core_de_piezas_estados core_de_piezas_estados;
    Core_de_piezas_estados_negados core_de_piezas_estados_negados;
    Core_de_recorridos core_de_recorridos;
    boolean buscando_estados = false;
    boolean buscando_destinatarios = false;
    public boolean verificar_actualizaciones(){
        if(buscando_estados == false && buscando_destinatarios == false){
            return true;
        }
        else return false;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        
        setContentView(R.layout.activity_login);
        
        initializeViews();

        setupListeners();
        updateLoginButtonState();

        context = this;
        activity = this;
        querys = new Querys(context);
        funciones = new FuncionesGlobales(context, activity);

        //consultasCore = new ConsultasAsyncCore(getApplicationContext());
        core_de_estados = new Core_de_estados(context);
        core_de_destinatarios = new Core_de_destinatarios(context);
        core_de_empresas = new Core_de_empresas(context);
        core_de_usuarios = new Core_de_usuarios(context);

        JSONArray destinatarios = consulta_de_destinatarios.select_destinatarios(1,context);
        JSONArray estados = consulta_de_estados.select_estados(1, context);

        showLoading();
        loginButton.setEnabled(false);
        showErrorMessage("Cargando datos de destinatarios y estados");
        buscarDestinatarios();
        buscarEstados();
        /*
        if(destinatarios.length()==0 && estados.length()==0){
        }else{
            if(destinatarios.length()==0){
                showLoading();
                loginButton.setEnabled(false);
                showErrorMessage("Cargando datos de destinatarios");
                buscarDestinatarios();
            }
            if(estados.length()==0){
                showLoading();
                loginButton.setEnabled(false);
                showErrorMessage("Cargando datos de estados");
                buscarEstados();
            }
            if(destinatarios.length()>0 && estados.length()>0){
            }
        }
        */

        VersionesRequest version_request = new VersionesRequest();
        version_request.setVersion(funciones.getApkVersion(TAG));
        run_versiones.getApkVersiones(context, version_request, null);


        helpLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoading();
                hideErrorMessage();

                int empresa =0;
                if(isFlashSelected){empresa = 1;}
                if(isMisenviosSelected){empresa = 2;}
                if(empresa == 0){
                    hideLoading();
                    showErrorMessage("Seleccione una empresa");
                    return;
                }

                JSONArray destinatarios = consulta_de_destinatarios.select_destinatarios(1,context);
                JSONArray estados = consulta_de_estados.select_estados(1, context);
                if(destinatarios.length()==0 && estados.length()==0){
                    hideLoading();
                    showErrorMessage("No se cargaron datos requeridos, intente nuevamente en 5 segundos");
                    return;
                }

                JSONArray Usuarios = consulta_de_usuarios.select_usuarios(empresa, context);
                if(Usuarios.length()==0){
                    hideLoading();
                    showErrorMessage("No se encontraron usuarios cargados anteriormente para està empresa");
                    return;
                }
                JSONObject Usuario = funciones.lastJSONObject(Usuarios, TAG);
                Intent homeIntent = new Intent(LoginActivity.this, HomeActivity.class);
                try {
                    homeIntent.putExtra("username", Usuario.getString("apellido_nombre"));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                homeIntent.putExtra("selectedCompany", selectedCompany);
                startActivity(homeIntent);
                finish();
            }
        });


/*
        run_estados.getApkEstados(context, estados_request, new EstadosCallback() {
            @Override
            public void onSuccess(List<BaseEstadosResponse> estados) {
                // Aquí tenés la lista de estados, podés actualizar la UI o pasarlos a otro helper
                for (BaseEstadosResponse estado : estados) {
                    //Log.d("Estado", estado.getNombre());
                }
                Log.e(TAG, "la carga de estados correcta");
            }

            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Falló la carga de estados", t);
            }
        });
*/



/*
        buscar_empresas();
        buscar_usuarios();
        buscar_empresa();
        buscar_usuario();
        buscar_estados();
        guardar_estados();
        borrar_estados();
*/
        /*
        try {
            sqltest.ejecutar_test_empresas_delete_insert_select(context);
            sqltest.ejecutar_test_usuarios_delete_insert_select(context);
            sqltest.ejecutar_test_recorridos_delete_insert_select(context);
            sqltest.ejecutar_test_estados_delete_insert_select(context);
            sqltest.ejecutar_test_destinatarios_delete_insert_select(context);
            sqltest.ejecutar_test_gpss_delete_insert_select(context);
            sqltest.ejecutar_test_imagenes_delete_insert_select(context);
            sqltest.ejecutar_test_mensajes_delete_insert_select(context);
            sqltest.ejecutar_test_piezas_delete_insert_select(context);
            sqltest.ejecutar_test_piezas_estados_delete_insert_select(context);
            sqltest.ejecutar_test_piezas_estados_negados_delete_insert_select(context);
        } catch (JSONException e) {
            System.err.println("Error critico en " + TAG + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
        */

        //Toast.makeText(context, " " + funciones.getDeviceName(TAG), Toast.LENGTH_SHORT).show();
        //Log.i(TAG, String.valueOf(funciones.getDeviceName(TAG)));
        //funciones.showGPSSettingAlert(TAG);
        //Toast.makeText(context, " " + funciones.informacionBasica(TAG), Toast.LENGTH_SHORT).show();
        //JSONObject info = funciones.informacionBasica(TAG);
        //Log.i(TAG, String.valueOf(info));

    }

    protected void buscarDestinatarios() {
        buscando_destinatarios = true;
/*
        BaseEstadosRequest estados_request = new BaseEstadosRequest();
        estados_request.setVersion(funciones.getApkVersion(TAG));
        run_estados.getApkEstados(context, estados_request, null);
*/
        BaseDestinatariosRequest baseDestinatariosRequest = new BaseDestinatariosRequest();
        baseDestinatariosRequest.setVersion(funciones.getApkVersion(TAG));
        run_destinatarios.getApkDestinatarios(context, baseDestinatariosRequest, new DestinatariosCallback(){
            @Override
            public void onSuccess(List<BaseDestinatariosResponse> destinatarios) {
                buscando_destinatarios = false;
                if(verificar_actualizaciones()){
                    loginButton.setEnabled(true);
                    hideLoading();
                    //hideErrorMessage();
                }
            }
            @Override
            public void onError(Throwable t) {
                //buscando_estados = false;
                buscando_destinatarios = false;
                if(verificar_actualizaciones()){
                    hideLoading();
                    showErrorMessage("Error al intentar obtener datos de destinatarios: conecte a internet e intente nuevamente");
                }
            }
        });
    }
    protected void buscarEstados() {
        buscando_estados = true;
        BaseEstadosRequest estados_request = new BaseEstadosRequest();
        estados_request.setVersion(funciones.getApkVersion(TAG));
        run_estados.getApkEstados(context, estados_request, new EstadosCallback() {
            @Override
            public void onSuccess(List<BaseEstadosResponse> estados) {
                buscando_estados = false;
                if(verificar_actualizaciones()){
                    loginButton.setEnabled(true);
                    hideLoading();
                    hideErrorMessage();
                }
            }
            @Override
            public void onError(Throwable t) {
                buscando_estados = false;
                if(verificar_actualizaciones()) {
                    hideLoading();
                    showErrorMessage("Error al intentar obtener datos de estados: conecte a internet e intente nuevamente ");
                }
            }
        });

    }












    protected void loguear(String email, String password, int empresa) {
        UserRequest user_request = new UserRequest();
        user_request.setEmail(email);//"correflash2017@gmail.com"
        user_request.setPassword(password);//"CarteroX"
        user_request.setEmpresaid(empresa);
        user_request.setVersiondeapk(funciones.getApkVersion(TAG));
        //run_usuarios.getApkUsuarios(context, user_request, null);

        run_usuarios.getApkUsuarios(context, user_request, new UsersCallback() {
            @Override
            public void onSuccess(List<UserResponse> responses) {
                JSONObject json_row = new JSONObject();
                JSONArray json_rows = new JSONArray();
                for (UserResponse response : responses) {
                    try {
                        json_row = Usuarios.create(response.getId(),response.getApi_token(), response.getSucursal_id(), response.getCartero_tipo_id(), response.getEmail(), response.getPassword(), response.getApellido_nombre(), response.getEmpresaId());
                        json_rows.put(json_row);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }

                consulta_de_usuarios.delete_usuarios( context);
                consulta_de_usuarios.insert_usuarios(json_rows, context);
                JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(empresa, context), TAG);
                if(user.length()>0){
                    Log.d(TAG, String.valueOf(user));
                    hideLoading();
                    hideErrorMessage();
                    Intent homeIntent = new Intent(LoginActivity.this, HomeActivity.class);
                    try {
                        homeIntent.putExtra("username", user.getString("apellido_nombre"));
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    homeIntent.putExtra("selectedCompany", selectedCompany);
                    startActivity(homeIntent);
                    finish();
                }else{
                    String errorMsg = "Error al intentar loguear";
                    showErrorMessage(errorMsg);
                    hideLoading();
                }
            }
            @Override
            public void onError(Throwable t) {
                //Log.e(TAG, "Falló web", t);
                String errorMsg = "Error al intentar loguear";
                showErrorMessage(errorMsg);
                hideLoading();
            }
        });
    }

/*
    protected void buscar_empresas() {
        core_de_empresas.buscar_empresas(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray empresas) {
                Log.d(TAG, String.valueOf(empresas));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_empresas", e);
                // mostrar error
            }
        });
    }
*/
/*
    protected void buscar_empresa() {
        core_de_empresas.buscar_empresa(new ServicioExecutor.ResultadoCallback<JSONObject>() {
            @Override
            public void onResultado(JSONObject empresas) {
                Log.d(TAG, String.valueOf(empresas));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_empresa", e);
            }
        });
    }
*/
/*
    protected void buscar_usuarios() {
        core_de_usuarios.buscar_usuarios(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray usuario) {
                Log.d(TAG, String.valueOf(usuario));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_usuario", e);
                // mostrar error
            }
        });
    }
*/
/*
    protected void buscar_usuario() {
        core_de_usuarios.buscar_usuario(1, new ServicioExecutor.ResultadoCallback<JSONObject>() {
            @Override
            public void onResultado(JSONObject usuario) {
                Log.d(TAG, String.valueOf(usuario));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_usuario", e);
                // mostrar error
            }
        });
    }
*/

/*
    protected void buscar_estados() {
        core_de_estados.buscar_estados(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                Log.d(TAG, String.valueOf(estados));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_estados", e);
                // mostrar error
            }
        });
    }
*/

/*
    protected void guardar_estados() {
        JSONObject json_row = new JSONObject();
        try {
            json_row = Estados.create(1,"distribucion", 0, 1,1);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        JSONArray json_rows = new JSONArray();
        json_rows.put(json_row);
        json_rows.put(json_row);
        json_rows.put(json_row);
        core_de_estados.guardar_estados(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                Log.d(TAG, String.valueOf(estados));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estados", e);
                // mostrar error
            }
        },json_rows);
    }
*/
/*
    protected void borrar_estados() {
        core_de_estados.borrar_estados(new ServicioExecutor.ResultadoCallback<Boolean>() {
            @Override
            public void onResultado(Boolean resultado) {
                Log.d(TAG, String.valueOf(resultado));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en borrar_estados", e);
                // mostrar error
            }
        });
    }
*/








    @Override
    protected void onResume() {
        try{
            funciones.verificarEstadoGPS(TAG);
        }catch(Exception e){
            funciones.setError(TAG, e);
        }
        super.onResume();
    }
    private void initializeViews() {
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);
        Calendar calendario = Calendar.getInstance();
        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH); // Enero es 0, Febrero es 1, etc.
        int dia = calendario.get(Calendar.DAY_OF_MONTH);
        if (anio == 2026 && mes == Calendar.FEBRUARY && dia == 21) {
            usernameInput.setText("correflash2017@gmail.com");
            passwordInput.setText("CarteroX");
        }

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
        int empresa =0;
        if(isFlashSelected){empresa = 1;}
        if(isMisenviosSelected){empresa = 2;}
        loguear(username, password,empresa);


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
