package com.rugedit.misenvios.funciones;


import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.view.ContextThemeWrapper;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.rugedit.misenvios.R;
import com.rugedit.misenvios.sql.tablas.empresas;
import com.rugedit.misenvios.sql.tablas.usuarios;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_empresas;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.requests.ErrorRequest;
import com.rugedit.misenvios.webs.Responses.ErrorResponse;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import androidx.annotation.Nullable;

public class FuncionesGlobales {//extends FragmentActivity
    private final Context context;
    @Nullable
    private final Activity activity;
    public  AlertDialog MyDialog=null;
    public FuncionesGlobales(Context context, @Nullable Activity activity) {
        this.context = context;
        this.activity = activity;
    }
    public LocationManager obtenerLocationManager() {
        return (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    public void verificarEstadoGPS(String TAG) {
        try {
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            boolean gpsActivo = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
            boolean redActiva = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (!gpsActivo && !redActiva) {
                if (activity != null) {
                    alertaActivarGPS(TAG);
                } else {
                    Log.e(TAG, "No se puede mostrar alerta: activity es null");
                }
            }
        } catch (Exception e) {
            setError(TAG, e);
        }
    }

    public void alertaActivarGPS(String TAG){//Activity activity,Context context,
        try{
            if (MyDialog != null) {MyDialog.dismiss();}
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(new ContextThemeWrapper(context, android.R.style.Theme_Dialog));
            String titulo = context.getString(R.string.titulo_aagps);
            String mensaje = context.getString(R.string.mensaje_aagps);
            String configurar = context.getString(R.string.configurar_aagps);
            String cerrar = context.getString(R.string.cerrar_aagps);

            alertDialog.setTitle(titulo);
            alertDialog.setMessage(mensaje);
            alertDialog.setPositiveButton(configurar, (dialog, which) -> {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                context.startActivity(intent);
                dialog.cancel();
            });
            alertDialog.setNegativeButton(cerrar, (dialog, which) -> {
                dialog.cancel();
                //this.activity.finishAffinity();
                if (activity != null) {
                    activity.finishAffinity();
                } else {
                    Log.e(TAG, "Dialog: actividad es null no se puede cerrar");
                }

            });
            alertDialog.setCancelable(false);
            //alertDialog.show();
            MyDialog = alertDialog.create();
            MyDialog.show();
        }catch(Exception e){
            setError(TAG, e);
        }
    }

    public void setError(String TAG, Exception e) {
        try {
            JSONObject info = informacionBasica(TAG);
            ErrorRequest errorRequest = new ErrorRequest();
            errorRequest.setError(e.getMessage() + " " + TAG + " Línea:" + e.getStackTrace()[0].getLineNumber());
            errorRequest.setInfo(info);
            Log.d("Error", errorRequest.getError());
            Call<ErrorResponse> call = Apiclient.getErrorService().getError(errorRequest);
            call.enqueue(new Callback<ErrorResponse>() {
                @Override
                public void onResponse(@NonNull Call<ErrorResponse> call, @NonNull Response<ErrorResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        int idError = response.body().getId();
                        Toast.makeText(context, "Informe Error Número " + idError, Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(@NonNull Call<ErrorResponse> call, @NonNull Throwable t) {
                    Log.e("Error", "Fallo al enviar error: " + t.getMessage());
                }
            });
        } catch (Exception error) {
            String mensaje = "Error irrecuperable: " + error.getMessage() + " Línea:" + error.getStackTrace()[0].getLineNumber();
            Log.e("Error", mensaje);
            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show();
        }
    }



    public JSONObject informacionBasica(String TAG) {
        JSONObject json = new JSONObject();
        JSONObject apk = new JSONObject();
        JSONObject celular = new JSONObject();
        JSONObject android = new JSONObject();
        JSONObject usuario = new JSONObject();
        if(context==null){
            try {
                apk.put("version", "0");
                apk.put("primera_instalacion", "2025-01-01");
                android.put("version","0");
                android.put("release","0");
                celular.put("nombre","error");

                json.put("apk", apk);
                json.put("celular", celular);
                json.put("android", android);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }else{
            try{
                apk.put("version", getApkVersion(TAG));
                apk.put("primera_instalacion", getApkInstalledTimeString(TAG));
                String celular_nombre = getDeviceName(TAG);
                celular.put("nombre",getDeviceName(TAG));
                try{
                    int empresa_id = 0;
                    JSONObject ultimaEmpresa = null;
                    JSONArray Empresas = consulta_de_empresas.select_empresas(context);
                    ultimaEmpresa = lastJSONObject(Empresas, TAG);
                    if (ultimaEmpresa != null && ultimaEmpresa.has(empresas.empresa_id)) {
                        empresa_id = ultimaEmpresa.getInt(empresas.empresa_id);
                    }
                    int usuario_id = 0;
                    JSONObject ultimoUsuario = null;
                    JSONArray Usuarios = consulta_de_usuarios.select_usuarios(empresa_id,context);
                    ultimoUsuario = lastJSONObject(Usuarios, TAG);
                    if (ultimoUsuario != null && ultimoUsuario.has(usuarios.usuario_id)) {
                        usuario_id = ultimoUsuario.getInt(usuarios.usuario_id);
                    }
                    Log.i("usuario_id:", "" + usuario_id);
                    usuario.put("usuario_id",usuario_id);
                }catch(JSONException e){
                    throw new RuntimeException(e);
                }

                int android_version = Build.VERSION.SDK_INT;
                Log.i("android_version:", "" + android_version);
                android.put("version",android_version);

                String android_release = Build.VERSION.RELEASE;
                Log.i("android_release:", android_release);
                android.put("release",android_release);

                json.put("apk", apk);
                json.put("celular", celular);
                json.put("android", android);
                json.put("usuario", usuario);
            }catch(JSONException e){
                throw new RuntimeException(e);
            }
        }
        return json;
    }

    public JSONObject lastJSONObject(JSONArray jsonArray, String TAG){
        JSONObject ultimoObjeto = null;
        try{
            if (jsonArray != null && jsonArray.length() > 0) {
                int Index = jsonArray.length() - 1;
                ultimoObjeto = jsonArray.getJSONObject(Index);
            }
        }catch(Exception e){
            throw new RuntimeException(e);
        }
        return ultimoObjeto;
    }




    public void OnBackClose(Activity activity, Context context, String TAG){
        try{
            activity.finishAffinity();
            activity.finish();
        }catch(Exception e){
            setError(TAG,e);
        }
    }
















    public void setStringError(Context context,String e, String TAG) {
        try{
            //Integer error = 1 / 0;
            JSONObject info = informacionBasica(TAG);
            ErrorRequest errorRequest = new ErrorRequest();
            errorRequest.setError(e + " " + TAG );
            errorRequest.setInfo(info);
            Call<ErrorResponse> ErrorResponseCall = Apiclient.getErrorService().getError(errorRequest);
            ErrorResponseCall.enqueue(new Callback<ErrorResponse>() {
                @Override
                public void onResponse(@NonNull Call<ErrorResponse> call, @NonNull Response<ErrorResponse> response) {
                    if (response.isSuccessful()) {
                        ErrorResponse MyErrorResponse = response.body();
                        assert MyErrorResponse != null;
                        int MyError = MyErrorResponse.getId();
                        Toast.makeText(context, "Informe Error Numero " + MyError, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ErrorResponse> call, @NonNull Throwable t) {
                }
            });
        }catch(Exception error){
            Log.d("Error",error.getMessage() + " clase:" + "setError" + " Linea:" + error.getStackTrace()[0].getLineNumber());
            Toast.makeText(context, "Error inrecuperable: " + error.getMessage() + " Linea:" + error.getStackTrace()[0].getLineNumber(), Toast.LENGTH_SHORT).show();
        }
    }



    public String getDeviceName(String TAG) {//
        try{
            String manufacturer = Build.MANUFACTURER;
            String model = Build.MODEL;
            String device = Build.DEVICE;
            if (model.startsWith(manufacturer)) {
                Log.i(TAG, "celular_nombre:" + model + " " + device);
                return model + " " + device;
            } else {
                Log.i(TAG, "celular_nombre:" + manufacturer + " " + model + " " + device);
                return manufacturer + " " + model + " " + device;
            }
        }catch(Exception e){
            setError(TAG, e);
        }
        return "NoDetectado";
    }

    public int getApkVersion(String TAG) {
        int apk_version = 0;
        try{
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P)
                apk_version = pInfo.versionCode;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                apk_version = (int) pInfo.getLongVersionCode ();
            }
            Log.i(TAG, "apk_version" + apk_version);
            //apk.put("version", apk_version);
        }catch(Exception e){
            setError(TAG, e);
        }
        return apk_version;
    }
    public String getApkInstalledTimeString(String TAG) {
        String apk_primera_instalacion = "";
        try{
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            Date df = new java.util.Date(pInfo.firstInstallTime);
            apk_primera_instalacion = new SimpleDateFormat("yyyy-MM-dd hh:mm:00", Locale.ENGLISH).format(df);
            Log.i(TAG, "apk_primera_instalacion:" + apk_primera_instalacion);
        }catch(Exception e){
            setError(TAG, e);
        }
        return apk_primera_instalacion;
    }

    private static final int INTENT_LOGIN = 102;
    public static long LogInTime = System.currentTimeMillis();
    private static final long ReseteoDeLogin = 60 * 60 * 2;//30;//
    public static boolean ResetLogin = false;
    public static void VerificarLogInUpdate(Activity activity, Context context, String TAG) {
        /*
        try{
            SQLs SQLs;
            SQLs = new SQLs(context);
            //Si Se Vence El Tiempo O ResetLogin Es Verdadero
            long FinLogInTime = System.currentTimeMillis();
            long DifLogInTime = FinLogInTime - LogInTime;
            if (DifLogInTime / 1000 > ReseteoDeLogin || ResetLogin) {//60*60
                ResetLogin = false;
                LogInTime = System.currentTimeMillis();
                // Elimino los usuarios
                SQLs.DeleteAllUsuario();
                //Inicio Login
                String value = "Mandar Dato";
                Intent i = new Intent(context, LoginActivity.class);
                i.putExtra("DatoDeActividadPadre", value);
                activity.startActivityForResult(i, INTENT_LOGIN);
                return;
            } else {
                LogInTime = System.currentTimeMillis();
                //Toast.makeText ( context, "" + "DifLogInTime: " + DifLogInTime/1000, Toast.LENGTH_SHORT ).show ();
            }
        }catch(Exception e){
            FuncionesGlobales.setError(context, e, TAG);
        }
        */
    }
    public static boolean VerificarInternet(Context context) {
        ConnectivityManager cm = (ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();
        return isConnected;
    }
    public static boolean isWifiConnected(@NonNull Context context) {
        // Obtiene el servicio de conectividad del sistema.
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false; // No se pudo obtener el servicio.
        }

        // 'getActiveNetwork' es el método moderno para obtener la red activa.
        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) {
            return false; // No hay ninguna red activa.
        }

        // 'getNetworkCapabilities' proporciona información detallada sobre la red.
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
        if (capabilities == null) {
            return false; // No se pudieron obtener las capacidades de la red.
        }

        // Verifica si la red activa es de tipo WiFi.
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }
    public static void VerificarLogIn(Context context, String TAG) {
        /*
        try{
            SQLs SQLs;
            SQLs = new SQLs(context);
            long FinLogInTime = System.currentTimeMillis();
            long DifLogInTime = FinLogInTime - LogInTime;
            //@SuppressLint("SimpleDateFormat") DateFormat df = new SimpleDateFormat("HH");
            //Integer Horario = Integer.parseInt(df.format(Calendar.getInstance().getTime()));
            //if ( (Horario>= 23 || Horario<= 6) && DifLogInTime / 1000 > ReseteoDeLogin) {
            if (DifLogInTime / 1000 > ReseteoDeLogin) {
                SQLs.DeleteAllUsuario();
                ResetLogin = true;
                //VerificarLogInUpdate((Activity) context, context);
                return;
            }
        }catch(Exception e){
            FuncionesGlobales.setError(context, e, TAG);
        }
        */
    }
}
