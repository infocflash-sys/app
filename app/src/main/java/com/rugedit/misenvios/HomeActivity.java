package com.rugedit.misenvios;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.rugedit.misenvios.GPS.services.LocationUpdatesService;
import com.rugedit.misenvios.data.HomeData;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.GpsUtils;
import com.rugedit.misenvios.funciones.PermissionsChecker;
import com.rugedit.misenvios.funciones.PermissionsDialog; // Importa la nueva clase
import com.rugedit.misenvios.funciones.PermissionsRequester;
import com.rugedit.misenvios.funciones.close_account;
//import com.rugedit.misenvios.services.AudioRecordingService;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados_de_pieza;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_recorridos;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_ultima_coneccion_novedad;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_ultima_coneccion_gps;

import com.rugedit.misenvios.sql.tablas.ultima_coneccion_novedad;
import com.rugedit.misenvios.utils.CompanyUIHelper;
import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;
import com.rugedit.misenvios.webs.Responses.FullResponse.R_;
import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import com.rugedit.misenvios.webs.callbacks.FullCallback;
import com.rugedit.misenvios.webs.requests.FullRequest;
import com.rugedit.misenvios.webs.requests.UserRequest;
import com.rugedit.misenvios.webs.run.run_full;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
//import com.rugedit.misenvios.utils.EdgeToEdgeHelper;

public class HomeActivity extends AppCompatActivity implements LocationUpdatesService.LocationListener {

    private static final String TAG = "HomeActivity";

    // --- Clases de Ayuda ---
    private PermissionsChecker permissionsChecker;
    private PermissionsRequester permissionsRequester;
    private PermissionsDialog permissionsDialog; // Objeto para mostrar diálogos

    // --- Variables de Servicios y GPS ---
    private LocationUpdatesService mService = null;
    private boolean mBound = false;
    private ActivityResultLauncher<IntentSenderRequest> locationSettingsLauncher;

    // --- Bandera de control ---
    private boolean isFlowInProgress = false;

    // --- Variables de UI y Datos ---
    private HomeData homeData;
    private ImageView companyLogo;
    private TextView usernameText;
    private MaterialButton menuPrincipalButton;
    private TextView novedadesCount, imagenesCount, recorridosAceptarCount, recorridosCerrarCount;
    private View reenviarLoadingContainer;
    private TextView reenviarLoadingText;
    private MaterialButton reenviarButton;
    private TextView ultimaConexionCoordenadasValue, ultimaConexionNovedadesValue;


    Context context;
    Activity activity;
    Querys querys;
    FuncionesGlobales funciones;
    private String selectedCompany;

    private ProgressBar loadingNovedadesProgress;
    private ProgressBar loadingImagenesProgress;
    private ProgressBar loadingRecorridosSinAceptarProgress;
    private ProgressBar loadingRecorridosProgress;
    private boolean isInitialLoadDone = false;

    SharedPreferences prefes;
    private BroadcastReceiver logoutReceiver;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Log.d(TAG, "onCreate HomeActivity.");
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));

        prefes = getSharedPreferences("MisPreferenciasGPS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefes.edit();
        editor.putInt("empresa_id", 0);
        editor.putInt("ruta_id", 0);
        editor.putInt("cartero_id", 0);
        editor.apply();

        // Inicializa las clases de ayuda
        permissionsChecker = new PermissionsChecker(this);
        permissionsRequester = new PermissionsRequester(this);
        permissionsDialog = new PermissionsDialog(this); // Inicializa el gestor de diálogos

        // Inicialización de UI y datos
        Intent intent = getIntent();
        homeData = new HomeData(intent.getStringExtra("username"), intent.getStringExtra("selectedCompany"));
        initializeViews();
        configureUIForCompany();
        setupListeners();

        context = this;
        activity = this;
        querys = new Querys(context);
        funciones = new FuncionesGlobales(context, activity);
        selectedCompany = intent.getStringExtra("selectedCompany");
        Loading();
        get_datas();

        isInitialLoadDone = false;
        //displayData();

        setupLogoutReceiver();


        // Prepara el launcher para el diálogo de GPS
        locationSettingsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartIntentSenderForResult(),
                result -> {
                    isFlowInProgress = false;
                    startPermissionsAndGpsFlow();
                });
    }
    private void setupLogoutReceiver() {
        logoutReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (LocationUpdatesService.ACTION_LOGOUT.equals(intent.getAction())) {
                    Log.d(TAG, "Broadcast de cierre de sesión recibido en HomeActivity. Ejecutando logout...");
                    close_account closeAccount = new close_account(HomeActivity.this);
                    // Llama al método que lo hace todo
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
        Log.d(TAG, "Receptor de logout REGISTRADO en onCreate.");

        startPermissionsAndGpsFlow();
        if (isInitialLoadDone) {
            get_datas();
        }
        isInitialLoadDone = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "El receptor de logout no estaba registrado.", e);
        }
        isFlowInProgress = false;
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // También es bueno intentar desregistrar aquí como respaldo.
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
            // No hacer nada si ya no estaba registrado.
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        /*
        if (requestCode == PermissionsRequester.REQUEST_AUDIO_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                int cartero_id = prefes.getInt("cartero_id", -1);
                startAudioService(cartero_id);
            } else {
            }
        }
        */
        isFlowInProgress = false;
    }
/*
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        isFlowInProgress = false;
    }
 */

/*
    // Para detener el servicio:
    private void stopAudioService() {
        Intent serviceIntent = new Intent(this, AudioRecordingService.class);
        stopService(serviceIntent);
        //Toast.makeText(this, "Servicio de audio detenido", Toast.LENGTH_SHORT).show();
    }
*/
    protected void get_datas(){
        JSONArray ultimas = consulta_de_ultima_coneccion_novedad.select_ultima_coneccion_novedad(context);
        if(ultimas.length()>0){
            JSONObject ultimo = new JSONObject();
            try {
                ultimo = ultimas.getJSONObject(0);
                ultimaConexionNovedadesValue.setText(ultimo.getString("fecha_local"));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }

        JSONArray gps_ultimas = consulta_de_ultima_coneccion_gps.select_ultima_coneccion_gps(context);
        if(gps_ultimas.length()>0){
            JSONObject ultimo = new JSONObject();
            try {
                ultimo = gps_ultimas.getJSONObject(0);
                ultimaConexionCoordenadasValue.setText(ultimo.getString("fecha_local"));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }

        int empresa = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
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

        SharedPreferences prefs = getSharedPreferences("MisPreferenciasGPS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("empresa_id", empresa);
        editor.putInt("ruta_id", 0);
        editor.putInt("cartero_id", user_id);
        editor.apply();


        FullRequest full_request = new FullRequest();
        full_request.setCarteroId(user_id);

        boolean necesitaSincronizacionCompleta = true; // Por defecto, asumimos que sí
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            //String timestamp = (String) android.text.format.DateFormat.format("yyyy-MM-dd kk:mm:ss", new java.util.Date());
            JSONObject ultimo_recorrido = funciones.lastJSONObject(consulta_de_recorridos.select_recorridos(empresa, context), TAG);
            if(ultimo_recorrido!= null){
                String ultima_insercion = ultimo_recorrido.getString("fecha_local");
                Date fechaUltimaInsercion = dateFormat.parse(ultima_insercion);
                Date fechaActual = new Date();
                long diferenciaEnMilisegundos = fechaActual.getTime() - fechaUltimaInsercion.getTime();
                long dosHorasEnMilisegundos = 2 * 60 * 60 * 1000;
                if (diferenciaEnMilisegundos > dosHorasEnMilisegundos) {
                    Log.d(TAG, "Han pasado más de 2 horas desde la última inserción. Se necesita sincronización completa.");
                    necesitaSincronizacionCompleta = true;
                } else {
                    Log.d(TAG, "No es necesario sincronizar completamente.");
                    necesitaSincronizacionCompleta = false;
                }
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
//        necesitaSincronizacionCompleta = true;
        if(necesitaSincronizacionCompleta) {
            run_full.getfull(context, full_request, "Bearer " + api_token, new FullCallback() {
                @Override
                public void onSuccess(R_ Responses) {
                    actualizar_datos();
                }
                @Override
                public void onError(Throwable t) {
                    Log.e(TAG, "Falló la busqueda", t);
                    actualizar_datos();

                }
            });
        }else{
            actualizar_datos();
        }
        actualizar_pendientes();

    }
    private void actualizar_pendientes() {
        int empresa_id = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa_id = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa_id = 2;}
        int cantidad_de_archivos = 0;
        File storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
        if (storageDir != null && storageDir.exists()) {
            File[] archivos = storageDir.listFiles();
            cantidad_de_archivos = archivos.length;
        }
        imagenesCount.setText(""+cantidad_de_archivos);
        JSONArray estados_pendientes = consulta_de_estados_de_pieza.select_estados_de_piezas(empresa_id, context);
        int cantidad_de_estados_pendientes = estados_pendientes.length();
        novedadesCount.setText(""+cantidad_de_estados_pendientes);
        hidePendientesLoading();
    }
    private void actualizar_datos() {
        int empresa = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
        /*
        JSONArray piezas = consulta_de_piezas.select_piezas(1,context);
        int cantidad_de_piezas = piezas.length();
        */
        //recorridos
        JSONArray recorridos = consulta_de_recorridos.select_recorridos(empresa,context);
        int cantidad_de_recorridos = recorridos.length();
        recorridosCerrarCount.setText(""+cantidad_de_recorridos);
        //recorridos sin aceptar
        JSONArray recorridos_sin_aceptar = consulta_de_recorridos.select_recorridos_sin_aceptar(1,context);
        int cantidad_de_recorridos_sin_aceptar = recorridos_sin_aceptar.length();
        recorridosAceptarCount.setText(""+cantidad_de_recorridos_sin_aceptar);

        reenviarButton.setEnabled(true);
        menuPrincipalButton.setEnabled(true);
        hideLoading();
    }
    private void hideLoading() {
        // Ocultar indicador de carga
        loadingRecorridosSinAceptarProgress.setVisibility(View.GONE);
        loadingRecorridosProgress.setVisibility(View.GONE);
    }
    private void hidePendientesLoading() {
        // Ocultar indicador de carga
        loadingNovedadesProgress.setVisibility(View.GONE);
        loadingImagenesProgress.setVisibility(View.GONE);
    }


    private void startPermissionsAndGpsFlow() {
        if (isFlowInProgress) {
            Log.d(TAG, "Un flujo de permisos/GPS ya está en progreso. Omitiendo.");
            return;
        }
        isFlowInProgress = true;

        if (permissionsChecker.hasForegroundPermissions() && permissionsChecker.hasBackgroundPermission()) {
            checkGpsAndProceed();
            return;
        }

        if (!permissionsChecker.hasForegroundPermissions()) {
            permissionsRequester.requestForegroundPermissions();
            return;
        }

        if (!permissionsChecker.hasBackgroundPermission()) {
            permissionsRequester.requestBackgroundPermission();
        }

    }


    private void checkGpsAndProceed() {
        GpsUtils.checkLocationSettings(this, locationSettingsLauncher, new GpsUtils.GpsCheckListener() {
            @Override
            public void onGpsCheckSuccess() {
                Log.i(TAG, "Éxito final: Permisos y GPS están activos.");
                isFlowInProgress = false;
                startAndBindLocationService();
            }

            @Override
            public void onGpsCheckFailure() {
                isFlowInProgress = false;
                // Usamos la nueva clase para mostrar el diálogo de GPS
                permissionsDialog.showGpsRequiredDialog(() -> startPermissionsAndGpsFlow());
            }
        });
    }

    // --- GESTIÓN DEL SERVICIO DE UBICACIÓN (Sin cambios) ---
    @Override
    protected void onStop() {
        if (mBound) {
            if (mService != null) {
                mService.setListener(null);
            }
            unbindService(mServiceConnection);
            mBound = false;
        }
        super.onStop();
    }

    private final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mService = ((LocationUpdatesService.LocalBinder) service).getService();
            mService.setListener(HomeActivity.this);
            mBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mService = null;
            mBound = false;
        }
    };

    @Override
    public void onLocationUpdated(Location location) {
    }

    private void startAndBindLocationService() {
        if (!mBound) {
            startService(new Intent(this, LocationUpdatesService.class));
            bindService(new Intent(this, LocationUpdatesService.class), mServiceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    private void Loading() {
        usernameText.setText(homeData.getUsername());
        loadingNovedadesProgress.setVisibility(View.VISIBLE);
        loadingImagenesProgress.setVisibility(View.VISIBLE);
        loadingRecorridosSinAceptarProgress.setVisibility(View.VISIBLE);
        loadingRecorridosProgress.setVisibility(View.VISIBLE);

    }
    private void PendientesLoading() {
        loadingNovedadesProgress.setVisibility(View.VISIBLE);
        loadingImagenesProgress.setVisibility(View.VISIBLE);

    }


    // --- INICIALIZACIÓN DE UI Y LISTENERS (Sin cambios) ---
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
        ultimaConexionCoordenadasValue = findViewById(R.id.ultima_conexion_coordenadas_value);
        ultimaConexionNovedadesValue = findViewById(R.id.ultima_conexion_novedades_value);

        loadingNovedadesProgress = findViewById(R.id.loading_progress_novedades);
        loadingImagenesProgress = findViewById(R.id.loading_progress_imagenes);
        loadingRecorridosSinAceptarProgress = findViewById(R.id.loading_progress_recorridos_sin_aceptar);
        loadingRecorridosProgress = findViewById(R.id.loading_progress_recorridos);


    }

    private void configureUIForCompany() {
        View headerContainer = findViewById(R.id.header_container);
        CompanyUIHelper.configureCompanyUI(this, homeData.getSelectedCompany(), companyLogo, headerContainer);
        if ("Flash".equals(homeData.getSelectedCompany())) {
            menuPrincipalButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.flash_blue));
        } else if ("Misenvios".equals(homeData.getSelectedCompany())) {
            menuPrincipalButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.misenvios_green));
        }
    }

    private void setupListeners() {
        menuPrincipalButton.setOnClickListener(v -> {
            Intent menuIntent = new Intent(this, MenuPrincipalActivity.class);
            menuIntent.putExtra("selectedCompany", homeData.getSelectedCompany());
            startActivity(menuIntent);
        });
        reenviarButton.setOnClickListener(v -> {
            Loading();
            get_datas();
        });
        findViewById(R.id.cerrar_sesion_button).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.privacy_policies_button).setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://correoflash.com/privacy"));
            startActivity(browserIntent);
        });
    }

    private void displayData() {
        usernameText.setText(homeData.getUsername());
        novedadesCount.setText(String.valueOf(homeData.getNovedadesPendientes()));
        imagenesCount.setText(String.valueOf(homeData.getImagenesPendientes()));
        recorridosAceptarCount.setText(String.valueOf(homeData.getRecorridosSinAceptar()));
        recorridosCerrarCount.setText(String.valueOf(homeData.getRecorridosSinCerrar()));
        ultimaConexionCoordenadasValue.setText(homeData.getUltimaConexionCoordenadas());
        ultimaConexionNovedadesValue.setText(homeData.getUltimaConexionNovedades());
    }
}
