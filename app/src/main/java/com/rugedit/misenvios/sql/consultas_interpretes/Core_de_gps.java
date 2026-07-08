package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;

import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gps;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

import org.json.JSONArray;

public class Core_de_gps {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "core_de_empresas";
    FuncionesGlobales funciones;
    public Core_de_gps(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }


    public void buscar_gpss(int empresa_id, ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta buscar_gpss", () -> {
            return consulta_de_gps.select_gps(empresa_id, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray respuesta) {
                callback.onResultado(respuesta); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_gpss");
                callback.onError(e); // delega el error
            }
        });
    }

    public void guardar_gpss(ServicioExecutor.ResultadoCallback<JSONArray> callback,JSONArray json_rows) {
        executor.ejecutar("Consulta set gps", () -> {
            return consulta_de_gps.insert_gpss(json_rows, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                //JSONObject usuario = funciones.lastJSONObject(estados, TAG);
                Log.d(TAG, "guardados: " + estados);
                callback.onResultado(estados); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_gpss");
                callback.onError(e); // delega el error
            }
        });
    }



}
