// C:/Users/corre/AndroidStudioProjects/misenvios 2/app/src/main/java/com/rugedit/misenvios/GPS/services/LocationUpdatesService.java

package com.rugedit.misenvios.GPS.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter; // Import
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationManager; // Import
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicBoolean;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.rugedit.misenvios.HomeActivity;
import com.rugedit.misenvios.LoginActivity;
import com.rugedit.misenvios.MainActivity;
import com.rugedit.misenvios.R;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.services.AudioRecordingService;
import com.rugedit.misenvios.sql.Json.GPSs;
import com.rugedit.misenvios.sql.Json.Usuarios;
import com.rugedit.misenvios.sql.Querys;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gps;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_ultima_coneccion_gps;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.sql.tablas.estados;
import com.rugedit.misenvios.sql.tablas.gps;

import androidx.core.content.ContextCompat;
import android.content.pm.PackageManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_gps;
import com.rugedit.misenvios.webs.Responses.GPSResponse;
import com.rugedit.misenvios.webs.Responses.UserResponse;
import com.rugedit.misenvios.webs.callbacks.GPSCallback;
import com.rugedit.misenvios.webs.callbacks.UsersCallback;
import com.rugedit.misenvios.webs.requests.GPSRequest;
import com.rugedit.misenvios.webs.requests.UserRequest;
import com.rugedit.misenvios.webs.run.run_GPS;
import com.rugedit.misenvios.webs.servicios.EnviarTodosLosArchivos;
import com.rugedit.misenvios.webs.servicios.EnviarTodosLosEstadosPendientes;
import com.rugedit.misenvios.webs.servicios.EnviarTodasLasFirmasPendientes;
import com.rugedit.misenvios.webs.servicios.EnviarTodasLasGestiones;


import java.util.Collections;
import java.util.List;

// Añade la nueva interfaz al 'implements'
public class LocationUpdatesService extends Service implements GpsStatusReceiver.GpsStatusListener {
    public static final String ACTION_LOGOUT = "com.rugedit.misenvios.ACTION_LOGOUT";
    private static final String TAG = LocationUpdatesService.class.getSimpleName();

    // Constantes para la notificación y el canal
    private static final String CHANNEL_ID = "location_channel";
    private static final int NOTIFICATION_ID = 12345;
    private static final int NOTIFICATION_GPS_ID = 10001;

    // ... (otras constantes sin cambios)
    private static final long UPDATE_INTERVAL_IN_MILLISECONDS = 20000;
    private static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS = 20000;

    // --- NUEVAS VARIABLES ---
    private GpsStatusReceiver mGpsStatusReceiver;
    private NotificationManager mNotificationManager;
    private boolean mIsGpsEnabled = true; // Asumimos que el GPS está activo al iniciar

    // ... (resto de variables sin cambios)
    private FusedLocationProviderClient mFusedLocationClient;
    private LocationCallback mLocationCallback;
    private Location mLocation;
    private final IBinder mBinder = new LocalBinder();
    private LocationListener mListener;
    Core_de_gps core_de_gps;

    FuncionesGlobales funciones;
    private int empresa_id = 0;
    private int ruta_id = 0;
    private int cartero_id = 0;


    static Querys querys;
    Context context;
    private static final AtomicBoolean isSendingFiles = new AtomicBoolean(false);
    private static final AtomicBoolean isSendingStates = new AtomicBoolean(false);
    private static final AtomicBoolean isSendingGestiones = new AtomicBoolean(false);
    private static final AtomicBoolean isSendingFirmas = new AtomicBoolean(false);
    private Location mLastLocation;
    float distanceInMeters = 0;
    private static final float MAX_ACCURACY_METERS = 50.0f;
    /**
     * Interfaz para que las actividades puedan registrarse y recibir actualizaciones de ubicación.
     */
    public interface LocationListener {
        void onLocationUpdated(Location location);
    }

    /**
     * Clase Binder para los clientes. Como sabemos que este servicio siempre
     * se ejecuta en el mismo proceso que sus clientes, no necesitamos lidiar con IPC.
     */
    public class LocalBinder extends Binder {
        public LocationUpdatesService getService() {
            return LocationUpdatesService.this;
        }
    }

    @Override
    public void onCreate() {
        core_de_gps = new Core_de_gps(this);
        context = this;
        funciones = new FuncionesGlobales(this, null);
        super.onCreate();
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mNotificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                onNewLocation(locationResult.getLastLocation());
            }
        };

        // --- REGISTRAR EL BROADCAST RECEIVER ---
        mGpsStatusReceiver = new GpsStatusReceiver(this);
        registerReceiver(mGpsStatusReceiver, new IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION));

        createNotificationChannel();
    }

    private void saveLocation(Location location) {
        if(empresa_id==0 || cartero_id==0){//|| ruta_id==0
            return;
        }
        querys = new Querys(context);
        //consulta_de_gps.delete__gpss(context);
        JSONObject json_row = new JSONObject();
        JSONArray json_rows = new JSONArray();
        try {
            JSONArray pre_gpss = consulta_de_gps.select_gps(empresa_id, context);
            JSONObject Pre_gps = funciones.lastJSONObject(pre_gpss, TAG);
            if (Pre_gps != null) {
                Location lastKnownLocation = new Location(Pre_gps.getString("provider"));
                lastKnownLocation.setLatitude(Pre_gps.getDouble("latitude"));
                lastKnownLocation.setLongitude(Pre_gps.getDouble("longitude"));
                lastKnownLocation.setAltitude(Pre_gps.getDouble("altitude"));
                lastKnownLocation.setSpeed((float) Pre_gps.getDouble("speed"));
                lastKnownLocation.setAccuracy((float) Pre_gps.getDouble("accuracy"));
                lastKnownLocation.setTime(Pre_gps.getLong("time"));
                // Inicializa mLastLocation con los datos recuperados.
                mLastLocation = lastKnownLocation;
                Log.i(TAG, "Última ubicación cargada desde la DB: " + mLastLocation);

                if (mLastLocation != null) {
                    // Calcula la distancia entre la última ubicación y la nueva
                    distanceInMeters = location.distanceTo(mLastLocation);
                    //Log.d(TAG, "Distancia desde el último punto: " + distanceInMeters + " metros.");
                }
            }else{
                distanceInMeters = 0;
            }
            json_row = GPSs.create(empresa_id, cartero_id, ruta_id, location.getLatitude(), location.getLongitude(), location.getAltitude(), location.getSpeed(), location.getAccuracy(), location.getTime(), location.getProvider(), distanceInMeters, 0, 0);
            json_rows.put(json_row);
            core_de_gps.guardar_gpss(new ServicioExecutor.ResultadoCallback<JSONArray>() {
                @Override
                public void onResultado(JSONArray resultado) {
                    getLocations();

                }
                @Override
                public void onError(Exception e) {
                }
            }, json_rows);
        } catch (JSONException e) {
                throw new RuntimeException(e);
                }
            }

    private void getLocations() {
        ////////////////////////////////////////////////////////////////////////////////
        core_de_gps.buscar_gpss(empresa_id, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray respuesta) {
                Log.d(TAG, String.valueOf(respuesta));
                if (respuesta != null && respuesta.length() > 0) {
                    respuesta.remove(respuesta.length() - 1);
                    Log.d(TAG, "Respuesta modificada (sin el último elemento): " + String.valueOf(respuesta));
                }
                try {
                    if(respuesta.length()>3){
                        Log.d(TAG, "GPS>3");
                        sendLocations(respuesta);
                        /*
                        try {
                            sendTcp(respuesta);
                        } catch (Exception e) {
                            sendLocations(respuesta);
                            Log.e("Service", "Error TCP");//, e
                        }
                        */
                    }
                } catch (Exception e) {
                    sendLocations(respuesta);
                    Log.e("Service", "Error TCP");//, e
                }
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_gpss", e);
                // mostrar error
            }
        });
    }

    private void sendTcp(JSONArray gpsJsonArray) throws IOException, JSONException {

            // Obtener usuario desde tu consulta (usa las globales empresaId y context)
            JSONObject user = funciones.lastJSONObject(
                    consulta_de_usuarios.select_usuarios(empresa_id, context),
                    TAG
            );

            String api_token = "";
            int user_id = 0;

            if (user.length() > 0) {
                Log.e(TAG, String.valueOf(user));
                try {
                    api_token = user.getString("api_token");
                    user_id = user.getInt("usuario_id");
                } catch (JSONException e) {
                    Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                    throw new RuntimeException(e);
                }
            } else {
                Log.e(TAG, "Usuario no encontrado ir a login.");
            }

            // Crear socket TCP
            Socket socket = new Socket("intranetflash.com", 5001);
            OutputStream out = socket.getOutputStream();

            // Construir el objeto JSON con cartero_auth + gps_data
            JSONObject payload = new JSONObject();
            JSONObject carteroAuth = new JSONObject();
            carteroAuth.put("empresa_id", empresa_id); // usa la global
            carteroAuth.put("id", user_id);           // obtenido del JSON user
            carteroAuth.put("api_token", api_token);  // opcional

            payload.put("cartero_auth", carteroAuth);
            payload.put("gps_data", gpsJsonArray);

            // Convertir a string y enviar en chunks
            String mensaje = payload.toString();
            Log.d("Service", "send TCP: " + mensaje);

            byte[] data = mensaje.getBytes("UTF-8");
            int offset = 0;
            int chunkSize = 4096; // tamaño de cada bloque
            while (offset < data.length) {
                int len = Math.min(chunkSize, data.length - offset);
                out.write(data, offset, len);
                offset += len;
            }
            out.flush();
            socket.shutdownOutput();

            // Recibir respuesta del servidor (también en bucle)
            InputStream in = socket.getInputStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            String respuestaServidor = new String(baos.toByteArray(), "UTF-8");

            Log.d("Service", "Respuesta TCP completa: " + respuestaServidor);

            List<GPSResponse> respuesta = new ArrayList<>();
            try {
                JSONArray respArray = new JSONArray(respuestaServidor);
                for (int i = 0; i < respArray.length(); i++) {
                    JSONObject obj = respArray.getJSONObject(i);
                    GPSResponse gpsResp = new GPSResponse();
                    gpsResp.setCodigo(obj.optString("Codigo"));
                    gpsResp.setMensaje(obj.optString("Mensaje"));
                    gpsResp.setEmpresaId(obj.optString("EmpresaId")); // si el servidor lo envía
                    respuesta.add(gpsResp);
                }
                consulta_de_ultima_coneccion_gps.create_and_update_ultima_coneccion_gps(context);
                Log.e(TAG, "run_GPS.setApkGPS susses.");
                for (GPSResponse gpsResponse : respuesta) {
                    String n_mensaje = gpsResponse.getMensaje();
                    String codigo = gpsResponse.getCodigo();
                    Log.d(TAG, "Respuesta individual: Mensaje=" + n_mensaje + ", Codigo=" + codigo);
                    if (Double.parseDouble(codigo) == -1) {
                        consulta_de_gps.delete_gpss(context);
                        break;
                    }
                    consulta_de_gps.delete_gps_por_time(context, Double.parseDouble(codigo));
                }
            } catch (JSONException e) {
                Log.e("Service", "Error parseando respuesta", e);
            }

            socket.close();
    }

    private void sendLocations(JSONArray respuesta) {
        ////////////////////////////////////////////////////////////////////
        // Crea una lista para almacenar todas las solicitudes
        List<GPSRequest> gps_Requests = new java.util.ArrayList<>();
        for (int i = 0; i < respuesta.length(); i++) {
            try {
                // Obtiene el objeto JSON en la posición actual
                JSONObject jsonObject = respuesta.getJSONObject(i);

                // Crea una nueva instancia de GPSRequest en cada iteración
                GPSRequest gps_Request = new GPSRequest();

                // Asigna los valores del JSONObject al objeto gps_Request

                gps_Request.setEmpresa_id(jsonObject.getInt("empresa_id"));
                gps_Request.setCartero_id(jsonObject.getInt("cartero_id"));
                gps_Request.setRecorrido_id(jsonObject.getInt("recorrido_id"));
                gps_Request.setLatitude(jsonObject.getDouble("latitude"));
                gps_Request.setLongitude(jsonObject.getDouble("longitude"));
                gps_Request.setAltitude(jsonObject.getDouble("altitude"));
                gps_Request.setSpeed((float) jsonObject.getDouble("speed"));
                gps_Request.setAccuracy((float) jsonObject.getDouble("accuracy"));
                gps_Request.setTime(jsonObject.getLong("time"));
                gps_Request.setProvider(jsonObject.getString("provider"));
                gps_Request.setFecha_local(jsonObject.getString("fecha_local"));
                gps_Request.setDistance(jsonObject.getDouble("distance"));

                // ... puedes añadir aquí el resto de los campos si es necesario ...

                // Añade el objeto poblado a la lista
                gps_Requests.add(gps_Request);

            } catch (JSONException e) {
                Log.e(TAG, "Error al parsear el objeto JSON en el índice " + i, e);
                // Considera cómo manejar el error, por ejemplo, continuando con el siguiente elemento
            }
        }

        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(empresa_id, context), TAG);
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
        run_GPS.setApkGPS(context, gps_Requests,"Bearer " + api_token, new GPSCallback() {
            @Override
            public void onSuccess(List<GPSResponse> respuesta) {
                consulta_de_ultima_coneccion_gps.create_and_update_ultima_coneccion_gps(context);
                Log.e(TAG, "run_GPS.setApkGPS susses.");
                for (GPSResponse gpsResponse : respuesta) {
                    String mensaje = gpsResponse.getMensaje();
                    String codigo = gpsResponse.getCodigo();
                    Log.d(TAG, "Respuesta individual: Mensaje=" + mensaje + ", Codigo=" + codigo);
                    if(Double.parseDouble(codigo)==-1){
                        consulta_de_gps.delete_gpss(context);
                        break;
                    }
                    consulta_de_gps.delete_gps_por_time(context, Double.parseDouble(codigo));
                }
            }
            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "run_GPS.setApkGPS fail.");
            }
        });
    }



    private boolean isNotificationVisible(int notificationId) {
        // Solo se puede verificar en Android 6.0 (API 23) y superior.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Obtiene las notificaciones activas que ha publicado esta app.
            StatusBarNotification[] activeNotifications = mNotificationManager.getActiveNotifications();

            // Recorre la lista de notificaciones activas.
            for (StatusBarNotification statusBarNotification : activeNotifications) {
                // Si el ID de una notificación activa coincide con el que buscamos...
                if (statusBarNotification.getId() == notificationId) {
                    // ...significa que está visible.
                    return true;
                }
            }
        } else {
            // En versiones anteriores a Android 6.0, no hay una forma directa y fiable
            // de consultar las notificaciones activas. Lo mejor es asumir un comportamiento
            // basado en el estado de tu propia aplicación. Por simplicidad, aquí
            // podrías devolver 'true' si tu servicio está en primer plano, o 'false'.
            // Sin embargo, para no dar un falso positivo, devolver 'false' es más seguro.
            return false;
        }

        // Si el bucle termina y no se encontró la notificación, no está activa.
        return false;
    }
    private void onNewLocation(Location location) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (location.isFromMockProvider()) {
                if (!isNotificationVisible(NOTIFICATION_GPS_ID)) {
                    mNotificationManager.notify(NOTIFICATION_GPS_ID, getNotificationFAKEGPS());
                }
                return;
            }else {
                if (isNotificationVisible(NOTIFICATION_GPS_ID)) {
                    mNotificationManager.cancel(NOTIFICATION_GPS_ID);
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (location.isMock()) {
                if (!isNotificationVisible(NOTIFICATION_GPS_ID)) {
                    mNotificationManager.notify(NOTIFICATION_GPS_ID, getNotificationFAKEGPS());
                }
                return;
            } else {
                if (isNotificationVisible(NOTIFICATION_GPS_ID)) {
                    mNotificationManager.cancel(NOTIFICATION_GPS_ID);
                }
            }
        }

        SharedPreferences prefs = getSharedPreferences("MisPreferenciasGPS", Context.MODE_PRIVATE);
        empresa_id = prefs.getInt("empresa_id", 0); // El segundo valor es el por defecto
        ruta_id = prefs.getInt("ruta_id", 0);
        cartero_id = prefs.getInt("cartero_id", 0);


        if(empresa_id!=0 && cartero_id!=0){
            if (isSendingFiles.compareAndSet(false, true)) {
                EnviarTodosLosArchivos enviarTodosLosArchivos = new EnviarTodosLosArchivos();
                enviarTodosLosArchivos.run(empresa_id, context, new EnviarTodosLosArchivos.OnCompletionListener() {
                    @Override
                    public void onComplete() {
                        Log.d(TAG, "La tarea de envío de archivos ha terminado. Reseteando el flag.");
                        isSendingFiles.set(false); // <-- ¡RESETAR EL FLAG AQUÍ!
                    }
                });
            }else {
                Log.d(TAG, "La tarea de envío de archivos ya está en ejecución. Saltando.");
            }


            if (isSendingStates.compareAndSet(false, true)) {
                EnviarTodosLosEstadosPendientes enviarTodosLosEstadosPendientes = new EnviarTodosLosEstadosPendientes();
                enviarTodosLosEstadosPendientes.run(empresa_id, context, new EnviarTodosLosEstadosPendientes.OnCompletionListener() {
                    @Override
                    public void onComplete() {
                        Log.d(TAG, "La tarea de envío de estados ha terminado. Reseteando el flag.");
                        isSendingStates.set(false); // <-- ¡RESETAR EL FLAG AQUÍ!
                    }
                });
            } else {
                Log.d(TAG, "La tarea de envío de estados ya está en ejecución. Saltando.");
            }

            if (isSendingGestiones.compareAndSet(false, true)) {
                EnviarTodasLasGestiones enviarTodasLasGestiones = new EnviarTodasLasGestiones();
                enviarTodasLasGestiones.run(context, new EnviarTodasLasGestiones.OnCompletionListener() {
                    @Override
                    public void onComplete() {
                        Log.d(TAG, "La tarea de envío de gestiones ha terminado. Reseteando el flag.");
                        isSendingGestiones.set(false);
                    }
                });
            } else {
                Log.d(TAG, "La tarea de envío de gestiones ya está en ejecución. Saltando.");
            }

            // --- NUEVO: Enviar firmas pendientes ---
            if (isSendingFirmas.compareAndSet(false, true)) {
                EnviarTodasLasFirmasPendientes enviarTodasLasFirmasPendientes = new EnviarTodasLasFirmasPendientes();
                enviarTodasLasFirmasPendientes.run(empresa_id, context, new EnviarTodasLasFirmasPendientes.OnCompletionListener() {
                    @Override
                    public void onComplete() {
                        Log.d(TAG, "La tarea de envío de firmas ha terminado. Reseteando el flag.");
                        isSendingFirmas.set(false);
                    }
                });
            } else {
                Log.d(TAG, "La tarea de envío de firmas ya está en ejecución. Saltando.");
            }
            // --- FIN FIRMAS ---

        }

        // --- INICIO DE LA MODIFICACIÓN ---
        // Comprobación de seguridad en cada actualización de ubicación.
        // Esto protege contra la revocación de permisos mientras el servicio está activo.
        boolean hasLocationPermission = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean hasNotificationPermission = true; // Asumir verdadero para < Android 13
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasNotificationPermission = ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        // Si falta alguno de los permisos críticos, el servicio no puede continuar.
        if (!hasLocationPermission || !hasNotificationPermission) {
            Log.e(TAG, "Permiso crítico revocado mientras el servicio estaba en ejecución (Ubicación: " + hasLocationPermission + ", Notificación: " + hasNotificationPermission + "). Deteniendo el servicio.");
            // Detener el servicio de forma segura.
            stopSelf();
            // No continuar con el procesamiento de esta ubicación.
            return;
        }

        Calendar cal = Calendar.getInstance();
        int hourOfDay = cal.get(Calendar.HOUR_OF_DAY);

// --- CIERRE DE SESIÓN AUTOMÁTICO A LAS 23:00 HS ---
        if ((hourOfDay == 23 || hourOfDay < 6)) {
            Log.w(TAG, "Hora actual (" + hourOfDay + ":00) - Cerrando sesión automáticamente.");

            // Mostrar notificación informativa antes de cerrar sesión
            NotificationCompat.Builder logoutBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setContentTitle("Sesión cerrada automáticamente")
                    .setContentText("Tu sesión se ha cerrado a las 23:00 hs. Vuelve a iniciar sesión mañana a partir de las 06:00 hs.")
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setWhen(System.currentTimeMillis());
            mNotificationManager.notify(9999, logoutBuilder.build());

            Intent broadcastIntent = new Intent(ACTION_LOGOUT);
            broadcastIntent.setPackage(this.getPackageName());
            Log.d(TAG, "Enviando broadcast de cierre de sesión a " + this.getPackageName());

            sendBroadcast(broadcastIntent);
            return;
        }

        // --- FIN DE LA MODIFICACIÓN ---

        if (location.getAccuracy() > MAX_ACCURACY_METERS) {
            Log.w(TAG, "Ubicación descartada por baja precisión. Precisión actual: " + location.getAccuracy() + "m");
            return; // Detiene la ejecución para esta ubicación imprecisa
        }
        Log.i(TAG, "Nueva ubicación: " + location);
        //querys = new Querys(context);
        saveLocation(location);

        mLocation = location;
        // Notificar a los clientes (como HomeActivity) si están vinculados.
        if (mListener != null) {
            mListener.onLocationUpdated(mLocation);
        }
        // Guardar la ubicación en la base de datos, etc.
        // TODO: Implementar lógica de guardado
    }

    // --- NUEVO MÉTODO DE LA INTERFAZ GpsStatusListener ---
    @Override
    public void onGpsStatusChanged(boolean isEnabled) {
        mIsGpsEnabled = isEnabled;
        if (mIsGpsEnabled) {
            Log.i(TAG, "GPS ha sido activado. Reanudando actualizaciones.");
            // Actualizar la notificación a su estado normal
            mNotificationManager.notify(NOTIFICATION_ID, getNotification());
            // Volver a solicitar actualizaciones si se habían detenido
            requestLocationUpdates();
        } else {
            Log.w(TAG, "GPS ha sido desactivado. Deteniendo actualizaciones.");
            // Actualizar la notificación para mostrar una advertencia
            mNotificationManager.notify(NOTIFICATION_ID, getNotification());
            // Dejar de recibir actualizaciones para ahorrar batería
            removeLocationUpdates();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // ... (lógica de onStartCommand sin cambios) ...
        Log.i(TAG, "Servicio iniciado");

        boolean hasCoarseLocationPermission = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean hasFineLocationPermission = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!hasCoarseLocationPermission && !hasFineLocationPermission) {
            Log.e(TAG, "El servicio se inició sin ningún permiso de ubicación. Deteniéndose.");
            stopSelf();
            return START_NOT_STICKY;
        }

        Log.i(TAG, "Permisos de ubicación verificados. Iniciando servicio en primer plano.");
        startForeground(NOTIFICATION_ID, getNotification());
        requestLocationUpdates();
        return START_STICKY;
    }


    @Override
    public IBinder onBind(Intent intent) {
        Log.i(TAG, "Cliente vinculado al servicio");
        return mBinder;
    }

    @Override
    public void onRebind(Intent intent) {
        Log.i(TAG, "Cliente re-vinculado al servicio");
        super.onRebind(intent);
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.i(TAG, "Cliente desvinculado del servicio");
        // Devuelve true para que la próxima vez que un cliente se vincule, se llame a onRebind().
        // Esto permite que el servicio siga corriendo en segundo plano después de que la UI se desvincule.
        return true;
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "Servicio destruido");
        removeLocationUpdates();
        // --- QUITAR EL REGISTRO DEL RECEIVER ---
        if (mGpsStatusReceiver != null) {
            unregisterReceiver(mGpsStatusReceiver);
        }
        super.onDestroy();
    }

    public void requestLocationUpdates() {
        // Añadir una comprobación de que el GPS esté activo
        if (!mIsGpsEnabled) {
            Log.w(TAG, "No se solicitan actualizaciones porque el GPS está desactivado.");
            return;
        }
        // ... (resto de la lógica de requestLocationUpdates sin cambios) ...
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Permiso de ubicación perdido. Deteniendo el servicio.");
            stopSelf();
            return;
        }
        Log.i(TAG, "Solicitando actualizaciones de ubicación...");
        try {
            mFusedLocationClient.requestLocationUpdates(createLocationRequest(), mLocationCallback, Looper.myLooper());
        } catch (SecurityException unlikely) {
            Log.e(TAG, "Excepción de seguridad inesperada. Deteniendo el servicio. " + unlikely);
            stopSelf();
        }
    }

    /**
     * Deja de solicitar actualizaciones de ubicación.
     */
    public void removeLocationUpdates() {
        Log.i(TAG, "Eliminando actualizaciones de ubicación");
        try {
            mFusedLocationClient.removeLocationUpdates(mLocationCallback);
        } catch (Exception e) {
            Log.e(TAG, "Error al intentar eliminar las actualizaciones de ubicación: " + e.getMessage());
        }
    }

    /**
     * Crea el objeto LocationRequest con los parámetros deseados.
     */
    private LocationRequest createLocationRequest() {
        return new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, UPDATE_INTERVAL_IN_MILLISECONDS)
                .setMinUpdateIntervalMillis(FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS)
                .build();
    }

    /**
     * Permite que la Activity registre un listener.
     */
    public void setListener(LocationListener listener) {
        mListener = listener;
    }

    /**
     * Construye y devuelve la notificación para el servicio en primer plano.
     * --- AHORA ES DINÁMICA ---
     */
    private Notification getNotification() {
        CharSequence title;
        CharSequence text;

        if (mIsGpsEnabled) {
            // Estado normal
            title = "Servicio de Mis Envíos Activo";
            text = "Rastreando tu ubicación para los recorridos";
        } else {
            // Estado de advertencia
            title = "¡GPS Desactivado!";
            text = "Activa la ubicación para continuar el rastreo.";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setTicker(text)
                .setWhen(System.currentTimeMillis());

        return builder.build();
    }

    private Notification getNotificationFAKEGPS() {
        CharSequence title;
        CharSequence text;
            title = "Infraccion";
            text = "Estas Usando Fake GPS. esto no esta permitido por la empresa.";


        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setTicker(text)
                .setWhen(System.currentTimeMillis());

        return builder.build();
    }

    /**
     * Crea el canal de notificación. Requerido para Android 8.0 (API 26) y superior.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Canal de Servicio de Ubicación",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }
}
