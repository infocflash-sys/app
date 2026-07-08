package com.rugedit.misenvios;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.Log;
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
import com.rugedit.misenvios.GPS.services.LocationUpdatesService;
import com.rugedit.misenvios.data.MenuData;
import com.rugedit.misenvios.data.RecorridoData;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.close_account;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados_de_pieza;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas_estados_negados;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_recorridos;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.sql.tablas.recorridos;
import com.rugedit.misenvios.utils.CompanyUIHelper;
import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;
import com.rugedit.misenvios.webs.Responses.PiezasResponse;
import com.rugedit.misenvios.webs.Responses.RutaResponse;
import com.rugedit.misenvios.webs.callbacks.PiezasCallback;
import com.rugedit.misenvios.webs.requests.ByRutaEmpresaRequest;
import com.rugedit.misenvios.webs.requests.ByRutaRequest;
import com.rugedit.misenvios.webs.requests.PiezasRequest;
import com.rugedit.misenvios.webs.run.run_piezas;
import com.rugedit.misenvios.webs.run.run_recorrido_aceptar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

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
    private TextView titulo;
    private TextInputEditText searchInput;
    private MaterialButton actualizarButton;
    private MaterialButton verMapaButton;
    private MaterialButton aceptarButton;
    
    // Data
    private RecorridoData recorridoData;
    private String selectedCompany;
    private String selectedRecorrido;
    private String Aceptacion;
    private int aceptado;

    private List<RecorridoData.PiezaItem> piezasActuales;
    String TAG = "RecorridosActivity";

    Context context;
    Activity activity;
    Querys querys;
    FuncionesGlobales funciones;
    private boolean isInitialLoadDone = false;

    private BroadcastReceiver logoutReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate RecorridosActivity.");

        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        setupLogoutReceiver();
        context = this;
        activity = this;
        querys = new Querys(context);
        funciones = new FuncionesGlobales(context, activity);

        setContentView(R.layout.activity_recorridos);
        
        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        selectedRecorrido = intent.getStringExtra("selectedRecorrido");
        Aceptacion = intent.getStringExtra("Aceptacion");
        if (Aceptacion.equals(MenuData.ESTADO_ACEPTADO)){
            aceptado = 1 ;
        }

        // Inicializar datos según el recorrido seleccionado
        recorridoData = new RecorridoData(selectedRecorrido);
        piezasActuales = recorridoData.getPiezas();

        // Inicializar vistas
        initializeViews();
        
        // Configurar UI según la empresa
        configureUIForCompany();
        
        // Configurar listeners
        setupListeners();

        get_piezas_de_ruta();
        isInitialLoadDone = false;

        /*
        // Mostrar loading inicial y luego datos
        showLoading(R.string.cargando_piezas);
        // Simular carga de datos (en producción esto sería una llamada real al servidor)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Ocultar loading y mostrar datos
            hideLoading();
            displayData();
        }, 1500); // 1.5 segundos de simulación
        */
    }

    private void setupLogoutReceiver() {
        logoutReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (LocationUpdatesService.ACTION_LOGOUT.equals(intent.getAction())) {
                    close_account closeAccount = new close_account(RecorridosActivity.this);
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
        if (isInitialLoadDone) {
            get_piezas_de_ruta();
        }
        isInitialLoadDone = true;
    }
    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
        }
    }

    protected void aceptar_ruta() {
        showLoading(R.string.cargando_piezas);
        int empresa = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
        int recorrido = Integer.parseInt(selectedRecorrido);
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(empresa, context), TAG);
        String api_token = "";
        int user_id = 0;
        if(user.length()>0){
            Log.e(TAG, String.valueOf(user));
            try {
                api_token = user.getString("api_token");
                user_id = user.getInt("usuario_id");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                throw new RuntimeException(e);
            }
        }else{
            Log.e(TAG, "Usuario no encontrado ir a login.");
        }
        ByRutaEmpresaRequest by_ruta_empresa_request = new ByRutaEmpresaRequest();
        by_ruta_empresa_request.setRecorrido_id(recorrido);
        by_ruta_empresa_request.setEmpresa_id(empresa);
        by_ruta_empresa_request.setCartero_id(user_id);
        run_recorrido_aceptar.getApkAceptarRecorrido(context, by_ruta_empresa_request, "Bearer " + api_token, new PiezasCallback() {
            @Override
            public void onSuccess(List<Pieza> response) {
                aceptado = 1 ;
                consulta_de_recorridos.update_aceptacion(by_ruta_empresa_request.getEmpresa_id(), by_ruta_empresa_request.getRecorrido_id(), context);
                data_a_views();
                /*
                Log.e(TAG, String.valueOf(response));
                int estado_de_gestion;
                piezasContainer.removeAllViews();
                aceptado = 1 ;
                int cantidad = 0;
                for (Pieza pieza : response) {
                    if(pieza.getEstado_id()!=2){
                        estado_de_gestion = 6;
                    }else{
                        estado_de_gestion = 1;
                    }
                    if (aceptado == 0) {
                        estado_de_gestion = 4;
                    }
                    RecorridoData.PiezaItem piezaItem;
                    piezaItem = new RecorridoData.PiezaItem(pieza.getOrden_de_recorrido(), String.valueOf(pieza.getId()), pieza.getDestinatario(), pieza.getDomicilio(), pieza.getLocalidad(), estado_de_gestion, pieza.getEstado_id(),pieza.getEstado_nombre());

                    View piezaView = createPiezaView(piezaItem, cantidad++);
                    piezasContainer.addView(piezaView);

                    View separator = new View(context);
                    separator.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 1));
                    separator.setBackgroundColor(ContextCompat.getColor(context, R.color.button_disabled_gray));
                    piezasContainer.addView(separator);
                }
                updateViews();
                hideLoading();
                */
            }
            @Override
            public void onError(Throwable t) {
                data_a_views();
                Log.e(TAG, "Falló la busqueda de piezas", t);
                hideLoading();
            }
        });
    }
    protected void data_a_views() {
        int empresa = 0;
        piezasContainer.removeAllViews();
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
        int recorrido = Integer.parseInt(selectedRecorrido);
        JSONArray piezas = consulta_de_piezas.select_piezas_por_recorrido_y_empresa(context, recorrido, empresa);
        try {
            int estado_de_gestion;
            int cantidad = 0;
            RecorridoData.piezasList.clear();
            for (int i = 0; i < piezas.length(); i++) {
                JSONObject pieza = piezas.getJSONObject(i);
                String mensaje = "";
                if(pieza.getInt("estado_id")!=2){
                    estado_de_gestion = 6;
                }else{
                    JSONArray estado_de_pieza_pendiente = consulta_de_estados_de_pieza.select_estados_de_pieza(empresa,pieza.getInt("pieza_id"), context);
                    boolean tieneNovedadPendiente = estado_de_pieza_pendiente.length() > 0;
                    if(tieneNovedadPendiente){
                        estado_de_gestion = 3;
                    }else{
                        JSONArray piezas_estados_negados = consulta_de_piezas_estados_negados.select_pieza_estado_negado(empresa, recorrido, pieza.getInt("pieza_id"), context);
                        boolean tieneNovedadNegado = piezas_estados_negados.length() > 0;
                        if(tieneNovedadNegado){
                            estado_de_gestion = 5;
                            mensaje = piezas_estados_negados.getJSONObject(0).getString("mensaje");
                        }else{
                            estado_de_gestion = 1;
                        }

                    }
                }

                if (aceptado == 0) {
                    estado_de_gestion = 4;
                }
                RecorridoData.PiezaItem piezaItem;
                piezaItem = new RecorridoData.PiezaItem(pieza.getInt("orden_de_recorrido"), String.valueOf(pieza.getInt("pieza_id")), pieza.getString("destinatario"), pieza.getString("domicilio"), pieza.getString("localidad"), estado_de_gestion, pieza.getInt("estado_id"), pieza.getString("estado_nombre"));
                RecorridoData.piezasList.add(piezaItem);
                View piezaView = createPiezaView(piezaItem, cantidad++, mensaje);
                piezasContainer.addView(piezaView);

                View separator = new View(context);
                separator.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
                separator.setBackgroundColor(ContextCompat.getColor(context, R.color.button_disabled_gray));
                piezasContainer.addView(separator);
            }

            updateViews();
            hideLoading();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    protected void get_piezas_de_ruta() {
        showLoading(R.string.cargando_piezas);
        piezasContainer.removeAllViews();
        int empresa = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
        int recorrido = Integer.parseInt(selectedRecorrido);
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(empresa, context), TAG);
        String api_token = "";
        int user_id = 0;
        if(user.length()>0){
            Log.e(TAG, String.valueOf(user));
            try {
                api_token = user.getString("api_token");
                user_id = user.getInt("usuario_id");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                throw new RuntimeException(e);
            }
        }else{
            Log.e(TAG, "Usuario no encontrado ir a login.");
        }
        PiezasRequest pieza_request = new PiezasRequest();
        pieza_request.setRecorrido(recorrido);
        pieza_request.setCartero_id(user_id);
        pieza_request.setEmpresa_id(empresa);

        SharedPreferences prefs = getSharedPreferences("MisPreferenciasGPS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("empresa_id", empresa);
        editor.putInt("ruta_id", recorrido);
        editor.putInt("cartero_id", user_id);
        editor.apply();
        run_piezas.getApkPiezas(context, pieza_request, "Bearer " + api_token, new PiezasCallback() {

            @Override
            public void onSuccess(List<Pieza> response) {
                data_a_views();
                /*
                Log.e(TAG, String.valueOf(response));
                int estado_de_gestion;
                piezasContainer.removeAllViews();
                int cantidad = 0;
                for (Pieza pieza : response) {
                    if(pieza.getEstado_id()!=2){
                        estado_de_gestion = 6;
                    }else{
                        estado_de_gestion = 1;
                    }
                    if (aceptado == 0) {
                        estado_de_gestion = 4;
                    }
                    RecorridoData.PiezaItem piezaItem;
                    piezaItem = new RecorridoData.PiezaItem(pieza.getOrden_de_recorrido(), String.valueOf(pieza.getId()), pieza.getDestinatario(), pieza.getDomicilio(), pieza.getLocalidad(), estado_de_gestion, pieza.getEstado_id(),pieza.getEstado_nombre());

                    View piezaView = createPiezaView(piezaItem, cantidad++);
                    piezasContainer.addView(piezaView);


                    View separator = new View(context);
                    separator.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 1));
                    separator.setBackgroundColor(ContextCompat.getColor(context, R.color.button_disabled_gray));
                    piezasContainer.addView(separator);
                }
                hideLoading();
                */
            }
            @Override
            public void onError(Throwable t) {
                data_a_views();
                Log.e(TAG, "Falló la busqueda de piezas", t);
                hideLoading();
            }
        });
    }

    private void initializeViews() {
        companyLogo = findViewById(R.id.company_logo);
        backButton = findViewById(R.id.back_button);
        piezasContainer = findViewById(R.id.piezas_container);
        loadingContainer = findViewById(R.id.loading_container);
        loadingText = findViewById(R.id.loading_text);
        searchInput = findViewById(R.id.search_input);
        actualizarButton = findViewById(R.id.actualizar_button);
        aceptarButton = findViewById(R.id.aceptar_button);
        titulo = findViewById(R.id.titulo_recorridos);
        titulo.setText("Recorrido: " + selectedRecorrido);
        //titulo_recorridos
        if(aceptado==0){
            aceptarButton.setVisibility(View.VISIBLE);
        }else{
            aceptarButton.setVisibility(View.GONE);
        }
        verMapaButton = findViewById(R.id.ver_mapa_button);
    }
    private void updateViews() {
        if(aceptado==0){
            aceptarButton.setVisibility(View.VISIBLE);
        }else{
            aceptarButton.setVisibility(View.GONE);
        }
    }

    private void configureUIForCompany() {
        View headerContainer = findViewById(R.id.header_container);
        CompanyUIHelper.configureCompanyUI(this, selectedCompany, companyLogo, headerContainer);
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
            //actualizarDatos();
            get_piezas_de_ruta();
        });
        aceptarButton.setOnClickListener(v -> {
            aceptar_ruta();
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
            //displayData();
        }, 2000);
    }

    private void displayData() {
        piezasContainer.removeAllViews();
        
        for (int i = 0; i < piezasActuales.size(); i++) {
            RecorridoData.PiezaItem pieza = piezasActuales.get(i);
            View piezaView = createPiezaView(pieza, i + 1,"");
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

    private View createPiezaView(RecorridoData.PiezaItem pieza, int numero, String mensaje) {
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

                view.setOnClickListener(v -> {
                    Intent intent = new Intent(this, EnvioNovedadesActivity.class);
                    intent.putExtra("selectedCompany", selectedCompany);
                    intent.putExtra("selectedRecorrido", selectedRecorrido);
                    intent.putExtra("selectedPieza", pieza.getNumeroPieza());
                    startActivity(intent);
                });
                break;
            case RecorridoData.ESTADO_2:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_2));
                exclamationMark.setVisibility(View.GONE);

                view.setOnClickListener(v -> {
                    String mensajeHtml = "No se puede poner estado a esta pieza.<br><br>Motivo: <b>La pieza no es la siguiente en la lista del recorrido</b>.";
                    mostrarDialogoInfo(mensajeHtml);
                });
                break;
            case RecorridoData.ESTADO_3:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_3));
                exclamationMark.setVisibility(View.GONE);

                view.setOnClickListener(v -> {
                    String mensajeHtml = "No se puede poner estado a esta pieza.<br><br>Motivo: <b>Ya se encuentra el envio del estado en cola</b>.";
                    mostrarDialogoInfo(mensajeHtml);
                });
                break;
            case RecorridoData.ESTADO_4:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_4));
                exclamationMark.setVisibility(View.GONE);

                view.setOnClickListener(v -> {
                    String mensajeHtml = "No se puede poner estado a esta pieza.<br><br>Motivo: <b>Falta aceptar la ruta</b>.";
                    mostrarDialogoInfo(mensajeHtml);
                });
                break;
            case RecorridoData.ESTADO_5:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_5));
                exclamationMark.setVisibility(View.VISIBLE);

                view.setOnClickListener(v -> {
                    String mensajeHtml = "<p>No se puede poner estado a esta pieza</p>.<p><br>Motivo: <b>Se registro una falla al intentar poner estado.</b></p>" + "<p> respuesta <b>" + mensaje + "</b></p>";
                    mostrarDialogoInfo(mensajeHtml);
                });
                break;
            case RecorridoData.ESTADO_6:
                estadoIndicator.setBackground(ContextCompat.getDrawable(this, R.drawable.estado_indicator_6));
                view.setOnClickListener(v -> {
                    String mensajeHtml = "No se puede poner estado a esta pieza.<br><br>Motivo: <b>pieza con estado registrado</b>. <p><b>Estado:<b></p><b style=\"color: red;\">" + pieza.getEstadoEntregaNombre() + "</b><b>.";
                    mostrarDialogoInfo(mensajeHtml);
                });
                break;
            default:
                Log.i(TAG, "Estado." + pieza.getEstado());
                view.setOnClickListener(v -> {
                    Intent intent = new Intent(this, EnvioNovedadesActivity.class);
                    intent.putExtra("selectedCompany", selectedCompany);
                    intent.putExtra("selectedRecorrido", selectedRecorrido);
                    intent.putExtra("selectedPieza", pieza.getNumeroPieza());
                    startActivity(intent);
                });
        }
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


    // MÉTODO MODIFICADO PARA SOPORTAR HTML
    private void mostrarDialogoInfo(String mensaje) {
        // 1. Inflar la vista del diálogo
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_info, null);
        // 2. Encontrar el TextView dentro de la vista inflada
        TextView messageTextView = dialogView.findViewById(R.id.dialog_message_textview);
        // 3. Asignar el mensaje interpretando las etiquetas HTML
        // Se usa Html.fromHtml() para renderizar el formato.
        messageTextView.setText(Html.fromHtml(mensaje, Html.FROM_HTML_MODE_LEGACY));
        // 4. Construir y mostrar el AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        // Opcional: añadir un botón de "Cerrar" o "Aceptar" para mejor UX
        builder.setPositiveButton(getString(R.string.aceptar), (dialog, which) -> {
            dialog.dismiss(); // Cierra el diálogo al presionar el botón
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }


}
