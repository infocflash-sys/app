package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_versiones;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

import org.json.JSONArray;
import org.json.JSONObject;

public class Core_de_versiones {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "Core_de_versiones";
    FuncionesGlobales funciones;
    public Core_de_versiones(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }



    public void buscar_versiones(ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta versiones", () -> {
            return consulta_de_versiones.select_versiones(context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray versiones) {
                String Sversiones = String.valueOf(funciones.lastJSONObject(versiones, TAG));
                Log.d(TAG, "Versiones encontrada: " + Sversiones);
                callback.onResultado(versiones); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_versiones");
                callback.onError(e); // delega el error
            }
        });
    }

    public void buscar_version(ServicioExecutor.ResultadoCallback<JSONObject> callback) {
        executor.ejecutar("Consulta version", () -> {
            return consulta_de_versiones.select_versiones(context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray versiones) {
                JSONObject version = funciones.lastJSONObject(versiones, TAG);
                Log.d(TAG, "Versiones encontrada: " + version);
                callback.onResultado(version); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_version");
                callback.onError(e); // delega el error
            }
        });
    }

}
