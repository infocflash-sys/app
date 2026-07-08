package com.rugedit.misenvios;


import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import com.rugedit.misenvios.GPS.services.LocationUpdatesService;
import com.rugedit.misenvios.data.TestLoginData;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.close_account;
import com.rugedit.misenvios.model.Estado;
import com.rugedit.misenvios.model.LastGPS;
import com.rugedit.misenvios.sql.Json.EstadoDePieza;
import com.rugedit.misenvios.sql.Json.FirmasPendientes;
import com.rugedit.misenvios.sql.Json.Piezas;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_destinatarios;
import com.rugedit.misenvios.webs.servicios.EnviarTodasLasFirmasPendientes;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.utils.CompanyUIHelper;
import com.rugedit.misenvios.webs.Responses.ImagenResponse;
import com.rugedit.misenvios.webs.callbacks.ImagenCallback;
import com.rugedit.misenvios.webs.callbacks.PiezasCallback;
import com.rugedit.misenvios.webs.requests.EstadoDePiezaRequest;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_estado_de_pieza;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_firmas_pendientes;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gps;
import com.rugedit.misenvios.webs.run.run_destinatarios;
import com.rugedit.misenvios.webs.run.run_imagenes;
import com.rugedit.misenvios.webs.run.run_check_firma;
import com.rugedit.misenvios.webs.servicios.EnviarTodosLosArchivos;
import com.rugedit.misenvios.webs.requests.CheckFirmaRequest;
import com.rugedit.misenvios.webs.Responses.CheckFirmaResponse;
import com.rugedit.misenvios.webs.callbacks.CheckFirmaCallback;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_destinatarios;
/**
 * EnvioNovedadesActivity - Pantalla de envío de novedades
 * Permite registrar novedades con datos de recepción y fotografía
 */
public class EnvioNovedadesActivity extends AppCompatActivity {

    // Views
    private ImageView companyLogo;
    private TextView titulo;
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
    private List<String> vinculos;
    private Handler dropdownHandler = new Handler(Looper.getMainLooper());
    private Runnable showDropdownRunnable;
    int data_empresa = 0;
    int data_recorrido = 0;
    int data_pieza = 0;
    String TAG = "EnvioNovedadesActivity";
    Context context;
    Activity activity;
    Querys querys;
    FuncionesGlobales funciones;

    boolean requiereFoto;
    boolean requiereDestinatario;
    String imagen_file = "";
    // ActivityResultLauncher para la cámara
    private ActivityResultLauncher<Intent> cameraLauncher;
    private static final AtomicBoolean isSendingFiles = new AtomicBoolean(false);

    // Variables para firma digital
    private String firmaFileName = "";
    private boolean firmaRequerida = false;
    private boolean firmaCompletada = false;
    private ActivityResultLauncher<Intent> signatureLauncher;

    Core_de_estado_de_pieza core_de_estado_de_pieza;
    private BroadcastReceiver logoutReceiver;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        setupLogoutReceiver();
        setContentView(R.layout.activity_envio_novedades);

        context = this;
        activity = this;
        querys = new Querys(context);
        funciones = new FuncionesGlobales(context, activity);

        // Obtener datos de la actividad anterior
        Intent intent = getIntent();
        selectedCompany = intent.getStringExtra("selectedCompany");
        selectedRecorrido = intent.getStringExtra("selectedRecorrido");
        selectedPieza = intent.getStringExtra("selectedPieza");
        if (selectedCompany.equals(TestLoginData.COMPANY_FLASH)) {
            data_empresa = 1;
        }
        if (selectedCompany.equals(TestLoginData.COMPANY_MISENVIOS)) {
            data_empresa = 2;
        }
        data_recorrido = Integer.parseInt(selectedRecorrido);
        data_pieza = Integer.parseInt(selectedPieza);

        core_de_estado_de_pieza = new Core_de_estado_de_pieza(context);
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

        // Inicializar el launcher de firma digital
        setupSignatureLauncher();

        // Establecer estado inicial de los campos
        updateFieldStates();
    }


    private void setupLogoutReceiver() {
        logoutReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (LocationUpdatesService.ACTION_LOGOUT.equals(intent.getAction())) {
                    close_account closeAccount = new close_account(EnvioNovedadesActivity.this);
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
        titulo = findViewById(R.id.titulo);
        titulo.setText("Pieza: " + data_pieza);
    }

    private void configureUIForCompany() {
        View headerContainer = findViewById(R.id.header_container);
        CompanyUIHelper.configureCompanyUI(this, selectedCompany, companyLogo, headerContainer);
    }

    private void setupDropdowns() {
        // Obtener estados de la base de datos
        JSONArray estados = consulta_de_estados.select_estados(data_empresa, context);
        //List<String> listaDeEstados = new ArrayList<>();
        List<Estado> listaDeEstados = new ArrayList<>();
        listaDeEstados.add(new Estado(0, 0, "Seleccione un estado", 0, 0));
        try {
            for (int i = 0; i < estados.length(); i++) {
                JSONObject estadoObject = estados.getJSONObject(i);
                int idEstado = estadoObject.getInt("estado_id");
                String nombreEstado = estadoObject.getString("estado_nombre");
                int requiere_foto = estadoObject.getInt("estado_requiere_foto");
                int requiere_destinatario = estadoObject.getInt("estado_requiere_destinatario");

                listaDeEstados.add(new Estado(data_empresa, idEstado, nombreEstado, requiere_foto, requiere_destinatario));
            }
            /*
            ArrayAdapter<String> estadoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaDeEstados);
            estadoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            estadoSpinner.setAdapter(estadoAdapter);
            */
        } catch (JSONException e) {
            Log.e(TAG, "Error al procesar el JSON de estados: " + e.getMessage());
            Toast.makeText(context, "Error al cargar los estados", Toast.LENGTH_SHORT).show();
        }
        ArrayAdapter<Estado> estadoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaDeEstados);
        estadoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estadoSpinner.setAdapter(estadoAdapter);
/*
        //remplazar esto
        // Configurar spinner de Estado
        List<String> estadoss = Arrays.asList(
                "Estado",
                "Primera visita - No entregado",
                "Segunda visita - No entregado",
                "Entregado",
                "Tres visitas",
                "No Existe Direccion",
                "Pieza Retirada",
                "Pieza no retirada",
                "Se niega a recivir",
                "Con aviso de visita"
        );
        //usar aqui desde base de datos
        ArrayAdapter<String> estadoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, estadoss);
        estadoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estadoSpinner.setAdapter(estadoAdapter);
*/
        // Configurar AutoCompleteTextView de Vínculo
        /*
        vinculos = Arrays.asList(
                "Titular",
                "Abuelo",
                "Conyuge",
                "Empleado/Encargado",
                "Hermano",
                "Hijo",
                "Inquilino",
                "Padre/Madre",
                "Primo",
                "Seguridad",
                "Tio",
                "Cuñado",
                "Yerno",
                "Sobrino",
                "Suegro",
                "Nieto"
        );

        JSONArray destinatarios = consulta_de_destinatarios.select_destinatarios(data_empresa,context);
        */
        vinculos = new ArrayList<>();
        JSONArray destinatarios = consulta_de_destinatarios.select_destinatarios(data_empresa,context);
        try {
            for (int i = 0; i < destinatarios.length(); i++) {
                JSONObject destinatarioObject = destinatarios.getJSONObject(i);
                vinculos.add(destinatarioObject.getString("nombre"));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error al procesar JSON de destinatarios: " + e.getMessage());
            Toast.makeText(context, "Error al cargar los vínculos", Toast.LENGTH_SHORT).show();
        }
        //ArrayAdapter<String> vinculoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, vinculos);














        ArrayAdapter<String> vinculoAdapter = new ArrayAdapter<>(this, R.layout.list_item_dropdown, vinculos);
        //ArrayAdapter<String> vinculoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, vinculos);//list_item_dropdown


        vinculoAutoComplete.setAdapter(vinculoAdapter);
        vinculoAutoComplete.setThreshold(1); // Mostrar todas las opciones al tocar el campo

        // Runnable para mostrar el dropdown
        showDropdownRunnable = new Runnable() {
            @Override
            public void run() {
                if (vinculoAutoComplete.isFocused() || vinculoAutoComplete.isPressed()) { // Verifica si aún debe mostrarse
                    vinculoAutoComplete.showDropDown();
                }
            }
        };

        // Mostrar dropdown al tocar el campo con retraso
        vinculoAutoComplete.setOnClickListener(v -> {
            // Cancela cualquier ejecución pendiente anterior para evitar múltiples aperturas
            dropdownHandler.removeCallbacks(showDropdownRunnable);
            // Publica el runnable con un retraso
            dropdownHandler.postDelayed(showDropdownRunnable, 300); // 300 ms de retraso,
        });

        // Mostrar dropdown al obtener foco con retraso
        vinculoAutoComplete.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                // Cancela cualquier ejecución pendiente anterior
                dropdownHandler.removeCallbacks(showDropdownRunnable);
                // Publica el runnable con un retraso
                dropdownHandler.postDelayed(showDropdownRunnable, 300); // 200 ms de retraso,
            } else {
                // Si pierde el foco, cancela cualquier intento pendiente de mostrar el dropdown
                dropdownHandler.removeCallbacks(showDropdownRunnable);
                String enteredText = vinculoAutoComplete.getText().toString();
                if (!vinculos.contains(enteredText)) {
                    vinculoAutoComplete.setText("");
                }
            }
        });
    }

    // En EnvioNovedadesActivity.java
    private String getFileNameFromUri(Uri uri) {
        String fileName = null;
        // Comprobar si la Uri es de tipo "content"
        if (uri.getScheme() != null && uri.getScheme().equals(ContentResolver.SCHEME_CONTENT)) {
            // Usar un ContentResolver para consultar el nombre del archivo
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    // La columna OpenableColumns.DISPLAY_NAME contiene el nombre del archivo
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception e) {
                Log.e("TomarFotografia", "Error al obtener el nombre del archivo desde la Uri de contenido.", e);
            }
        }

        // Si la Uri no es de tipo "content" o falló la consulta, intentar obtenerlo del path
        if (fileName == null) {
            String path = uri.getPath();
            if (path != null) {
                int cut = path.lastIndexOf('/');
                if (cut != -1) {
                    fileName = path.substring(cut + 1);
                }
            }
        }

        return fileName;
    }
    private void setupActivityResultLauncher() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // Correcto
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        // 1. Obtener la Uri directamente desde el data del Intent.
                        Uri imagenUri = result.getData().getData();
                        // 2. Pasar la Uri a tu función para obtener el nombre del archivo.
                        imagen_file = getFileNameFromUri(imagenUri);
                        // La foto se guardó correctamente. Ahora procedemos a enviar TODAS las fotos pendientes.
                        Log.d(TAG, "Nueva foto guardada. Iniciando proceso de envío de todas las imágenes pendientes.");

                        // Actualiza la UI para confirmar al usuario.
                        imagenCargada = true; // O podrías basar esto en si se encontraron imágenes
                        mostrarEstadoImagen(R.string.imagen_cargada_correctamente, R.color.recorrido_aceptado, false);
                        if (isSendingFiles.compareAndSet(false, true)) {
                            try {
                                EnviarTodosLosArchivos enviarTodosLosArchivos = new EnviarTodosLosArchivos();
                                enviarTodosLosArchivos.run(data_empresa, context, new EnviarTodosLosArchivos.OnCompletionListener() {
                                    @Override
                                    public void onComplete() {
                                        Log.d(TAG, "La tarea de envío de archivos ha terminado. Reseteando el flag.");
                                        isSendingFiles.set(false); // <-- ¡RESETAR EL FLAG AQUÍ!
                                    }
                                });
                            } finally {
                            }
                        }
                        //enviarTodosLosArchivos.run(data_empresa,context);
                    } else {
                        imagenCargada = false;
                        mostrarEstadoImagen(R.string.imagen_no_cargada, R.color.error_red, false);
                    }
                }
        );
    }


// En EnvioNovedadesActivity.java

// ... añade los métodos auxiliares getFileName() y getBytes() que te proporcioné antes.

    /*
    @NonNull
    private MultipartBody.Part prepareFilePart(String partName, String FileURL) {
        storageDir = storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);//Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
        file = new File(storageDir, FileURL);
        RequestBody requestFile = RequestBody.create(MediaType.parse(getMimeType(this,file, TAG)), file);
        try {
            if(requestFile.contentLength() == 0 ){
                FuncionesGlobales.setStringError(context, "error en MultipartBody.Part requestFile.contentLength() == 0 " + info.toString(), TAG);
            }
            Log.i(TAG, TAG + " 100(requestFile.contentLength()):" + requestFile.contentLength());
        } catch (IOException e) {
            FuncionesGlobales.setStringError(context, "error en MultipartBody.Part IOException"+info.toString(), TAG);
            throw new RuntimeException(e);
        }
        Log.i(TAG, TAG + " 100(requestFilecontentType()):" + requestFile.contentType());
        return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
    }
*/
    private void setupListeners() {
        // Botón volver
        backButton.setOnClickListener(v -> {
            finish();
        });

        // Formatear DNI automáticamente
        dniInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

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
    }


    private void updateFieldStates() {

        // Obtener el objeto Estado completo que está seleccionado en el Spinner
        Estado estadoSeleccionado = (Estado) estadoSpinner.getSelectedItem();

        // Comprobar si es un estado válido (no el de "Seleccione...")
        if (estadoSeleccionado == null || estadoSeleccionado.getId() == 0) {
            // Ningún estado real seleccionado, deshabilita los campos
            vinculoAutoComplete.setEnabled(false);
            dniInput.setEnabled(false);
            nombreInput.setEnabled(false);
            return;
        }
        int idEstado = estadoSeleccionado.getId();
        String nombreEstado = estadoSeleccionado.getNombre();
        requiereFoto = estadoSeleccionado.getRequiere_foto() == 1;
        requiereDestinatario = estadoSeleccionado.getRequiere_destinatario() == 1;

        vinculoAutoComplete.setEnabled(requiereDestinatario);
        dniInput.setEnabled(requiereDestinatario);
        nombreInput.setEnabled(requiereDestinatario);
//        tomarFotoButton.setEnabled(requiereFoto);

        // Cambiar colores según el estado
        int textColor = requiereDestinatario ? ContextCompat.getColor(this, R.color.text_primary_light) : ContextCompat.getColor(this, R.color.button_disabled_gray);
        vinculoAutoComplete.setTextColor(textColor);
        dniInput.setTextColor(textColor);
        nombreInput.setTextColor(textColor);

        // Cambiar color del botón de tomar fotografía
        /*
        if (requiereFoto) {
            tomarFotoButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.flash_blue));
        } else {
            tomarFotoButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        }
        */

        // Limpiar campos si no es estado "Enviado"
        if (!requiereDestinatario) {
            vinculoAutoComplete.setText("");
            dniInput.setText("");
            nombreInput.setText("");
        }
        if (!requiereFoto) {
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

    private void setupSignatureLauncher() {
        // Inicializar el launcher para SignatureActivity
        firmaFileName = "";
        firmaRequerida = false;
        firmaCompletada = false;

        signatureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        firmaFileName = data.getStringExtra(SignatureActivity.RESULT_SIGNATURE_FILENAME);
                        String firmaUri = data.getStringExtra(SignatureActivity.RESULT_SIGNATURE_FILE);

                        if (firmaFileName != null && !firmaFileName.isEmpty()) {
                            firmaCompletada = true;
                            Log.d(TAG, "Firma recibida: " + firmaFileName);

                            // Una vez obtenida la firma, completar el guardado del estado
                            completarEnvioConFirma();
                        } else {
                            Toast.makeText(this, "Error al obtener la firma", Toast.LENGTH_SHORT).show();
                            enviarButton.setEnabled(true);
                            enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
                        }
                    } else {
                        // Usuario canceló la firma
                        Toast.makeText(this, "Firma cancelada", Toast.LENGTH_SHORT).show();
                        enviarButton.setEnabled(true);
                        enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
                    }
                }
        );
    }

    private void enviarNovedad() {
        // Validar campos obligatorios
        if (!validarCampos()) {
            return;
        }

        // Deshabilitar botón durante el envío
        enviarButton.setEnabled(false);
        enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));

        Estado estadoSeleccionado = (Estado) estadoSpinner.getSelectedItem();
        int estadoId = estadoSeleccionado.getId();

        // Obtener datos del usuario
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(data_empresa, context), TAG);
        String api_token = "";
        int user_id = 0;
        if (user.length() > 0) {
            try {
                api_token = user.getString("api_token");
                user_id = user.getInt("usuario_id");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                throw new RuntimeException(e);
            }
        } else {
            Log.e(TAG, "Usuario no encontrado ir a login.");
            enviarButton.setEnabled(true);
            enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
            return;
        }

        String vinculo = String.valueOf(vinculoAutoComplete.getText());
        String dni = String.valueOf(dniInput.getText());
        String recibio = String.valueOf(nombreInput.getText());

        // Verificar si aplica firma digital: empresa = 2 (MISENVIOS) Y estado = 13 (Entregado)
        if (data_empresa == 2 && estadoId == 13) {
            // Consultar al servidor si el cliente requiere firma
            verificarRequerimientoFirma(data_empresa, user_id, data_recorrido, data_pieza,
                    estadoId, vinculo, dni, recibio, api_token);
        } else {
            // No requiere firma, flujo normal
            guardar_estado_de_pieza(data_empresa, user_id, data_recorrido, data_pieza,
                    estadoId, vinculo, dni, recibio, "");
            finalizarEnvio();
        }
    }

    private void verificarRequerimientoFirma(int empresa, int userId, int recorrido, int pieza,
                                              int estadoId, String vinculo, String dni,
                                              String recibio, String apiToken) {
        CheckFirmaRequest request = new CheckFirmaRequest();
        request.setPieza_id(pieza);

        Toast.makeText(context, "Verificando si requiere firma...", Toast.LENGTH_SHORT).show();

        run_check_firma.checkFirma(context, request, "Bearer " + apiToken, new CheckFirmaCallback() {
            @Override
            public void onSuccess(CheckFirmaResponse firmaResponse) {
                if (firmaResponse != null) {
                    if (firmaResponse.getRequiere_firma() == 1) {
                        firmaRequerida = true;
                        Log.d(TAG, "Cliente requiere firma digital.");
                        abrirSignatureActivity(empresa, userId, recorrido, pieza,
                                estadoId, vinculo, dni, recibio, apiToken);
                    } else {
                        Log.d(TAG, "Cliente NO requiere firma.");
                        guardar_estado_de_pieza(empresa, userId, recorrido, pieza,
                                estadoId, vinculo, dni, recibio, "");
                        finalizarEnvio();
                    }
                } else {
                    Log.w(TAG, "Respuesta vacía del servidor. Se omite firma.");
                    guardar_estado_de_pieza(empresa, userId, recorrido, pieza,
                            estadoId, vinculo, dni, recibio, "");
                    finalizarEnvio();
                }
            }

            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Error al verificar firma. Se omite.", t);
                guardar_estado_de_pieza(empresa, userId, recorrido, pieza,
                        estadoId, vinculo, dni, recibio, "");
                finalizarEnvio();
            }
        });
    }

    private void abrirSignatureActivity(int empresa, int userId, int recorrido, int pieza,
                                         int estadoId, String vinculo, String dni,
                                         String recibio, String apiToken) {
        Intent intent = new Intent(this, SignatureActivity.class);
        intent.putExtra(SignatureActivity.EXTRA_PIEZA_ID, pieza);
        intent.putExtra(SignatureActivity.EXTRA_EMPRESA_ID, empresa);
        intent.putExtra(SignatureActivity.EXTRA_RECORRIDO_ID, recorrido);
        intent.putExtra(SignatureActivity.EXTRA_CARTERO_ID, userId);
        intent.putExtra(SignatureActivity.EXTRA_API_TOKEN, apiToken);
        signatureLauncher.launch(intent);
    }

    private void completarEnvioConFirma() {
        Estado estadoSeleccionado = (Estado) estadoSpinner.getSelectedItem();
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(data_empresa, context), TAG);
        int user_id = 0;
        if (user.length() > 0) {
            try {
                user_id = user.getInt("usuario_id");
            } catch (JSONException e) {
                Log.e(TAG, "Error al obtener usuario", e);
            }
        }
        String vinculo = String.valueOf(vinculoAutoComplete.getText());
        String dni = String.valueOf(dniInput.getText());
        String recibio = String.valueOf(nombreInput.getText());

        // Guardar estado con el nombre del archivo de firma
        guardar_estado_de_pieza(data_empresa, user_id, data_recorrido, data_pieza,
                estadoSeleccionado.getId(), vinculo, dni, recibio, firmaFileName);

        // Guardar la firma en la tabla SQLite de pendientes para envío posterior
        try {
            JSONArray json_rows = new JSONArray();
            JSONObject json_row = FirmasPendientes.create(data_pieza, data_empresa, firmaFileName);
            json_rows.put(json_row);
            consulta_de_firmas_pendientes.insert_firma_pendiente(json_rows, context);
            Log.d(TAG, "Firma guardada como pendiente en SQLite: " + firmaFileName);
        } catch (JSONException e) {
            Log.e(TAG, "Error al guardar firma pendiente en SQLite", e);
        }

        finalizarEnvio();
    }

    private void finalizarEnvio() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            enviarButton.setEnabled(true);
            enviarButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
            finish();
        }, 1500);
    }

    protected void guardar_estado_de_pieza(int data_empresa, int user_id, int data_recorrido, int data_pieza, int estado_id, String vinculo, String dni, String recibio, String firmaArchivo) {
        JSONObject json_row = new JSONObject();

        JSONArray GPSs = consulta_de_gps.select_gps(data_empresa, context);
        LastGPS last_gps;
        if (GPSs.length() > 0) {
            JSONObject ultimo_gps = funciones.lastJSONObject(GPSs, TAG);
            try {
                last_gps = new LastGPS(ultimo_gps.getDouble("latitude"), ultimo_gps.getDouble("longitude"), ultimo_gps.getDouble("altitude"), ultimo_gps.getDouble("speed"), ultimo_gps.getDouble("accuracy"), ultimo_gps.getDouble("time"));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        } else {
            last_gps = new LastGPS(0, 0, 0, 0, 0, 0);
        }

        try {
            json_row = EstadoDePieza.create(data_empresa, user_id, data_recorrido, data_pieza, estado_id, imagen_file, vinculo, dni, recibio, last_gps.getLatitude(), last_gps.getLongitude(), last_gps.getAltitude(), last_gps.getSpeed(), last_gps.getAccuracy(), last_gps.getTime(), last_gps.getProvider());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        JSONArray json_rows = new JSONArray();
        json_rows.put(json_row);
        core_de_estado_de_pieza.guardar_estado_de_pieza(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estado_de_pieza) {
                Log.d(TAG, String.valueOf(estado_de_pieza));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estado_de_pieza", e);
            }
        }, json_rows);
    }


    private boolean validarCampos() {
        boolean valido = true;
        
        // Validar Estado
        if (estadoSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Seleccione un estado", Toast.LENGTH_SHORT).show();
            valido = false;
        }

        if(requiereFoto){
            // Validar que la imagen esté cargada
            if (!imagenCargada) {
                Toast.makeText(this, "Debe tomar una fotografía", Toast.LENGTH_SHORT).show();
                valido = false;
            }
        }
        // Si el estado es "Enviado", validar campos adicionales
        if (requiereDestinatario) {
            // Validar Vínculo
            String vinculoText = vinculoAutoComplete.getText() != null ? vinculoAutoComplete.getText().toString() : "";
            if (vinculoText.trim().isEmpty() || !vinculos.contains(vinculoText)) {
                vinculoAutoComplete.setError("Seleccione un vínculo válido");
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
        }
        
        return valido;
    }
}
