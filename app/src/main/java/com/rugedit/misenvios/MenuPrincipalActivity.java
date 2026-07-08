package com.rugedit.misenvios;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.rugedit.misenvios.data.MenuData;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.funciones.AudioClientThread;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.PermissionsChecker;
import com.rugedit.misenvios.funciones.PermissionsRequester;
import com.rugedit.misenvios.funciones.close_account;
import com.rugedit.misenvios.services.AudioRecordingService;
import com.rugedit.misenvios.sql.Json.Gestiones;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gestiones;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gps;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_recorridos;
import com.rugedit.misenvios.utils.CompanyUIHelper;
import com.rugedit.misenvios.GPS.services.LocationUpdatesService;
import android.util.Log;
import android.content.Context;
import android.widget.Toast;

import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import com.rugedit.misenvios.webs.Responses.RutaResponse;
import com.rugedit.misenvios.webs.callbacks.RutasCallback;
import com.rugedit.misenvios.webs.requests.RutaRequest;
import com.rugedit.misenvios.webs.run.run_rutas;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;




/**
 * MenuPrincipalActivity - Pantalla del menú principal
 * Muestra lista de recorridos con estados y navegación
 */
public class MenuPrincipalActivity extends AppCompatActivity {
    private PermissionsChecker permissionsChecker;
    private PermissionsRequester permissionsRequester;
    private static final int REQUEST_RECORD_AUDIO = 95956;
    private AudioClientThread audioThread;

    private static final String SERVER_HOST = "intranetflash.com";
    private static final int SERVER_PORT = 5001;





    // Views
    private ImageView companyLogo;
    private ImageView backButton;
    private LinearLayout recorridosContainer;
    private LinearLayout loadingContainer;
    private TextView loadingText;
    private MaterialButton actualizarButton;
    private MenuData menuData;
    private String selectedCompany;
    String TAG = "MenuPrincipalActivity";

    Context context;
    Activity activity;
    Querys querys;
    FuncionesGlobales funciones;
    private boolean isInitialLoadDone = false;
    int empresa_id = 0;
    int cartero_id = 0;
    String api_token = "";

    SharedPreferences prefes;
    private BroadcastReceiver logoutReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate MenuPrincipalActivity.");
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        prefes = getSharedPreferences("MisPreferenciasGPS", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefes.edit();
        setContentView(R.layout.activity_menu_principal);

        context = this;
        activity = this;
        setupLogoutReceiver();


        querys = new Querys(context);
        funciones = new FuncionesGlobales(context, activity);
        permissionsChecker = new PermissionsChecker(this);
        permissionsRequester = new PermissionsRequester(this);

        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa_id = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa_id = 2;}
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(empresa_id, context), TAG);
        if(user.length()>0){
            Log.e(TAG, String.valueOf(user));
            try {
                api_token = user.getString("api_token");
                cartero_id = user.getInt("usuario_id");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                throw new RuntimeException(e);
            }
        }else{
            Log.e(TAG, "Usuario no encontrado ir a login.");
        }



        // Inicializar datos
        menuData = new MenuData();
        
        // Inicializar vistas
        initializeViews();
        
        // Configurar UI según la empresa
        configureUIForCompany();
        
        // Configurar listeners
        setupListeners();
        
        // Mostrar datos
        get_rutas_de_usuario();
        //displayData();
        isInitialLoadDone = false;
        if(empresa_id==1){
            int estado_gestion = 1;
            JSONArray gestiones = consulta_de_gestiones.select_gestiones_del_dia(empresa_id,cartero_id, context);//,estado_gestion
            if(gestiones.length()<1){
                mostrarDialogoGestionNoCerrable(true,false);
            }
        }else{
            MaterialButton gestionButton = findViewById(R.id.gestion_button);
            gestionButton.setVisibility(View.GONE);
        }
        //new Thread(() -> sendTcpMessage("mensaje")).start();
        ImageButton microphoneButton = findViewById(R.id.microphone_button);
        if (cartero_id == 1810) {
            microphoneButton.setOnClickListener(v -> {
                checkAndRequestAudioPermission();
            });
        }else{
            microphoneButton.setImageDrawable(null);
        }
    }
    private void setupLogoutReceiver() {
        logoutReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (LocationUpdatesService.ACTION_LOGOUT.equals(intent.getAction())) {
                    Log.d(TAG, "Broadcast de cierre de sesión recibido en MenuPrincipalActivity. Ejecutando logout...");
                    close_account closeAccount = new close_account(MenuPrincipalActivity.this);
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
        Log.d(TAG, "Receptor de logout REGISTRADO en onCreate de MenuPrincipalActivity.");
        if (isInitialLoadDone) {
            showLoading(R.string.cargando_recorridos);
            actualizarButton.setEnabled(false);
            actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
            recorridosContainer.removeAllViews();
            Log.d(TAG, "onResume: La carga inicial ya se hizo. Actualizando datos desde la base de datos local.");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    // Este código se ejecutará después de 100ms
                    actualizar_datos();

                    hideLoading();
                    // Ocultar el 'loading' se hace dentro de actualizar_datos(), así que no es necesario aquí.
                }
            }, 100);
        } else {
            Log.d(TAG, "onResume: Omitiendo la actualización, esperando que la carga inicial de 'get_rutas_de_usuario' termine.");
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

    private void checkAndRequestAudioPermission() {
        if (permissionsChecker.hasRecordAudioPermission()) {
            int cartero_id = prefes.getInt("cartero_id", -1);
            if (cartero_id == 1810) {
                startAudioService(cartero_id);
            }
        } else {
            permissionsRequester.requestAudioPermission();
        }
    }
    private void startAudioService(int cartero_id) {
        if (AudioRecordingService.isRunning()) {
            Log.d(TAG, "startAudioService: El servicio de audio ya está en ejecución. No se hará nada.");
            return; // Sal del método para no iniciarlo de nuevo.
        }
        PermissionsChecker checker = new PermissionsChecker(this);
        if (checker.hasRecordAudioPermission()) {
            Intent serviceIntent = new Intent(this, AudioRecordingService.class);
            serviceIntent.putExtra("ID_USUARIO", cartero_id);
            startForegroundService(serviceIntent);
        } else {
            // Permiso no concedido, usa el nuevo método para solicitarlo.
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PermissionsRequester.REQUEST_AUDIO_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Permiso de audio concedido. Intentando iniciar servicio.");
                // El usuario acaba de dar el permiso.
                // Llama al mismo método que usaste en onCreate para verificar el cartero e iniciar el servicio.
                checkAndRequestAudioPermission();
            } else {
                Log.w(TAG, "El usuario denegó el permiso de audio.");
                //Toast.makeText(this, "La función de grabación de audio no estará disponible.", Toast.LENGTH_LONG).show();
            }
        }

        // ... maneja otros requestCodes si es necesario ...
    }

    private void sendTcpMessage(String mensaje) {
        new Thread(() -> {
            try {
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);

                // Enviar mensaje
                OutputStream out = socket.getOutputStream();
                out.write(mensaje.getBytes("UTF-8"));
                out.flush();

                // Recibir respuesta
                InputStream in = socket.getInputStream();
                byte[] buffer = new byte[1024];
                int read = in.read(buffer);
                final String respuesta = new String(buffer, 0, read, "UTF-8");

                runOnUiThread(() -> {
                    Log.d(TAG, "Respuesta del servidor: " + respuesta);
                });

                socket.close();
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Log.e("TCP", "Error:", e);
                });
            }
        }).start();
    }



    protected void get_rutas_de_usuario() {
        showLoading(R.string.cargando_recorridos);
        actualizarButton.setEnabled(false);
        actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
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
        RutaRequest ruta_request = new RutaRequest();
        ruta_request.setCarteroid(user_id);//"correflash2017@gmail.com"
        //run_usuarios.getApkUsuarios(context, user_request, null);
        run_rutas.getApkRutas(context, ruta_request, "Bearer " + api_token, new RutasCallback() {
            @Override
            public void onSuccess(List<Recorrido> rutas) {
                /*
                //[{"id":159494,"Recomendado":"1","Aceptada":1},{"id":159493,"Recomendado":"1","Aceptada":1},{"id":159492,"Recomendado":"1","Aceptada":1},{"id":159486,"Recomendado":"1","Aceptada":1},{"id":159485,"Recomendado":"1","Aceptada":1},{"id":159479,"Recomendado":"1","Aceptada":1},{"id":159477,"Recomendado":"1","Aceptada":1},{"id":159476,"Recomendado":"1","Aceptada":1},{"id":159474,"Recomendado":"1","Aceptada":1},{"id":159473,"Recomendado":"1","Aceptada":1},{"id":159471,"Recomendado":"1","Aceptada":1},{"id":159470,"Recomendado":"1","Aceptada":1},{"id":159469,"Recomendado":"1","Aceptada":1},{"id":159467,"Recomendado":"1","Aceptada":1},{"id":159466,"Recomendado":"1","Aceptada":1},{"id":159458,"Recomendado":null,"Aceptada":1},{"id":159456,"Recomendado":null,"Aceptada":1},{"id":159454,"Recomendado":null,"Aceptada":1},{"id":159450,"Recomendado":"1","Aceptada":1},{"id":159449,"Recomendado":"1","Aceptada":1},{"id":159444,"Recomendado":null,"Aceptada":1},{"id":159442,"Recomendado":null,"Aceptada":1},{"id":159441,"Recomendado":null,"Aceptada":1},{"id":159440,"Recomendado":null,"Aceptada":1},{"id":159439,"Recomendado":null,"Aceptada":1},{"id":159437,"Recomendado":null,"Aceptada":1},{"id":159435,"Recomendado":null,"Aceptada":1},{"id":159433,"Recomendado":null,"Aceptada":1},{"id":159432,"Recomendado":null,"Aceptada":1},{"id":159431,"Recomendado":null,"Aceptada":1},{"id":159430,"Recomendado":null,"Aceptada":1},{"id":159429,"Recomendado":null,"Aceptada":1},{"id":159428,"Recomendado":null,"Aceptada":1},{"id":159427,"Recomendado":null,"Aceptada":1},{"id":159426,"Recomendado":"1","Aceptada":1},{"id":159425,"Recomendado":null,"Aceptada":1},{"id":159424,"Recomendado":null,"Aceptada":1},{"id":159421,"Recomendado":null,"Aceptada":1},{"id":159418,"Recomendado":null,"Aceptada":1},{"id":159414,"Recomendado":null,"Aceptada":1},{"id":159409,"Recomendado":null,"Aceptada":1},{"id":159407,"Recomendado":null,"Aceptada":1},{"id":159406,"Recomendado":null,"Aceptada":1},{"id":159405,"Recomendado":null,"Aceptada":1},{"id":159403,"Recomendado":null,"Aceptada":1},{"id":159402,"Recomendado":null,"Aceptada":1},{"id":159398,"Recomendado":null,"Aceptada":1},{"id":159397,"Recomendado":null,"Aceptada":1},{"id":159395,"Recomendado":null,"Aceptada":1},{"id":159394,"Recomendado":null,"Aceptada":1}]
                recorridosContainer.removeAllViews();
                for (Recorrido ruta : rutas) {
                    String Aceptada = MenuData.ESTADO_PENDIENTE;
                    if(ruta.getAceptada()==1){
                        Aceptada = MenuData.ESTADO_ACEPTADO;
                    }
                    MenuData.RecorridoItem recorrido = new MenuData.RecorridoItem(String.valueOf(ruta.getId()), ruta.getPiezas_pendientes(), ruta.getVencimiento(), Aceptada);
                    View rowView = createRowView(recorrido);
                    recorridosContainer.addView(rowView);
                }
                // Ocultar indicador de carga
                hideLoading();
                actualizarButton.setEnabled(true);
                actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.login_button_orange));
                */
                actualizar_datos();
            }
            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Falló la busqueda de rutas", t);
                actualizar_datos();
                /*
                hideLoading();
                actualizarButton.setEnabled(true);
                actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.login_button_orange));
                */
            }
        });
    }



    private void actualizar_datos() {
        recorridosContainer.removeAllViews();
        int empresa = 0;
        if(selectedCompany.equals(TestLoginData.COMPANY_FLASH)){empresa = 1;}
        if(selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)){empresa = 2;}
        JSONArray recorridos = consulta_de_recorridos.select_recorridos(empresa,context);
        try {
            for (int i = 0; i < recorridos.length(); i++) {
                JSONObject recorrido = recorridos.getJSONObject(i);
                String id = recorrido.getString("ruta_id");
                int piezasTotales = recorrido.getInt("piezas_totales");
                int piezasPendientes = recorrido.getInt("piezas_pendientes");
                String vencimiento = recorrido.getString("vencimiento");
                int aceptadaValue = recorrido.getInt("aceptada");
                String aceptadaStatus = MenuData.ESTADO_PENDIENTE;
                if (aceptadaValue == 1) {
                    aceptadaStatus = MenuData.ESTADO_ACEPTADO;
                }
                MenuData.RecorridoItem recorridoItem = new MenuData.RecorridoItem(id, piezasTotales, piezasPendientes, vencimiento, aceptadaStatus);
                View rowView = createRowView(recorridoItem);
                recorridosContainer.addView(rowView);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        hideLoading();
        actualizarButton.setEnabled(true);
        actualizarButton.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.login_button_orange));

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
        View headerContainer = findViewById(R.id.header_container);
        CompanyUIHelper.configureCompanyUI(this, selectedCompany, companyLogo, headerContainer);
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

        MaterialButton gestionButton = findViewById(R.id.gestion_button);
        gestionButton.setOnClickListener(v -> mostrarDialogoGestion(false, true));
    }
    private void mostrarDialogoGestion(Boolean aceptar, Boolean cerrar) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_gestion, null);
        builder.setView(dialogView);
        //builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        //dialog.setCanceledOnTouchOutside(false);
        Button botonInicio = dialogView.findViewById(R.id.dialog_button_inicio);
        if(!aceptar){
            botonInicio.setEnabled(false);
            botonInicio.setBackgroundTintList(null);
            //botonInicio.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.green));
        }
        Button botonFin = dialogView.findViewById(R.id.dialog_button_fin);
        if(!cerrar){
            botonFin.setEnabled(false);
            botonFin.setBackgroundTintList(null);
        }
        botonInicio.setOnClickListener(v -> {
            // Lógica para el botón "Inicio"
            JSONObject json_row = new JSONObject();
            JSONArray json_rows = new JSONArray();
            int estado_gestion = 1;
            try {
                JSONArray pre_gpss = consulta_de_gps.select_gps(empresa_id, context);
                JSONObject Pre_gps = funciones.lastJSONObject(pre_gpss, TAG);
                if (Pre_gps != null) {
                    double latitude_inicio = Pre_gps.getDouble("latitude");
                    double longitude_inicio = Pre_gps.getDouble("longitude");
                    json_row = Gestiones.create(empresa_id, cartero_id, estado_gestion, latitude_inicio,longitude_inicio);
                    json_rows.put(json_row);
                    consulta_de_gestiones.insert_gestiones(json_rows, context);
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            dialog.dismiss(); // Cierra el diálogo al pulsar el botón
        });

        botonFin.setOnClickListener(v -> {
            // Lógica para el botón "Fin"
            JSONObject json_row = new JSONObject();
            JSONArray json_rows = new JSONArray();
            int estado_gestion = 1;
            try {
                JSONArray pre_gpss = consulta_de_gps.select_gps(empresa_id, context);
                JSONObject Pre_gps = funciones.lastJSONObject(pre_gpss, TAG);
                if (Pre_gps != null) {
                    double latitude_fin = Pre_gps.getDouble("latitude");
                    double longitude_fin = Pre_gps.getDouble("longitude");
                    consulta_de_gestiones.update_gestiones(empresa_id, cartero_id, latitude_fin, longitude_fin, 3, context);
                }

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            dialog.dismiss(); // Cierra el diálogo al pulsar el botón
            finish();
        });

        ImageButton botonCerrar = dialogView.findViewById(R.id.dialog_button_close);
        botonCerrar.setOnClickListener(v -> {
            dialog.dismiss();
        });
        //botonCerrar.setVisibility(View.GONE);
        dialog.show();
    }
    private void mostrarDialogoGestionNoCerrable(Boolean aceptar, Boolean cerrar) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_gestion, null);
        builder.setView(dialogView);
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        Button botonInicio = dialogView.findViewById(R.id.dialog_button_inicio);
        if(!aceptar){
            botonInicio.setEnabled(false);
            botonInicio.setBackgroundTintList(null);
            //botonInicio.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.green));
        }
        Button botonFin = dialogView.findViewById(R.id.dialog_button_fin);
        if(!cerrar){
            botonFin.setEnabled(false);
            botonFin.setBackgroundTintList(null);
        }
        botonInicio.setOnClickListener(v -> {
            // Lógica para el botón "Inicio"
            JSONObject json_row = new JSONObject();
            JSONArray json_rows = new JSONArray();
            int estado_gestion = 1;
            try {
                JSONArray pre_gpss = consulta_de_gps.select_gps(empresa_id, context);
                JSONObject Pre_gps = funciones.lastJSONObject(pre_gpss, TAG);
                if (Pre_gps != null) {
                    double latitude_inicio = Pre_gps.getDouble("latitude");
                    double longitude_inicio = Pre_gps.getDouble("longitude");
                    json_row = Gestiones.create(empresa_id, cartero_id, estado_gestion, latitude_inicio,longitude_inicio);
                    json_rows.put(json_row);
                    consulta_de_gestiones.insert_gestiones(json_rows, context);
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            dialog.dismiss(); // Cierra el diálogo al pulsar el botón
        });

        botonFin.setOnClickListener(v -> {
            // Lógica para el botón "Fin"

            // ...
            dialog.dismiss(); // Cierra el diálogo al pulsar el botón
        });

        ImageButton botonCerrar = dialogView.findViewById(R.id.dialog_button_close);
        botonCerrar.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });
        //botonCerrar.setVisibility(View.GONE);
        // -------------------------------------

        dialog.show();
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
        pendientesText.setText(String.valueOf(item.getPendientes()) + "/" + String.valueOf(item.getTotales()));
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
            intent.putExtra("Aceptacion", item.getEstado());
            startActivity(intent);
        });
        
        return rowLayout;
    }

    private void refreshData() {
        // Deshabilitar botón para evitar múltiples clicks
        get_rutas_de_usuario();
        /*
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
        */
    }
    
    private void showLoading(int messageResId) {
        loadingText.setText(messageResId);
        loadingContainer.setVisibility(View.VISIBLE);
        loadingContainer.setAlpha(1f);
        loadingContainer.animate().alpha(1f).setDuration(300).start();
    }
    
    private void hideLoading() {
        loadingContainer.animate().alpha(0f).setDuration(300).withEndAction(() -> {
            loadingContainer.setVisibility(View.GONE);
        }).start();
    }
}
