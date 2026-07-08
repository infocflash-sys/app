package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados;

import org.json.JSONArray;

public class Core_de_estados {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "core_de_empresas";
    FuncionesGlobales funciones;
    public Core_de_estados(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }




    public void buscar_estados(ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta estados", () -> {
            return consulta_de_estados.select_estados(1, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                String Sestados = String.valueOf(funciones.lastJSONObject(estados, TAG));
                Log.d(TAG, "Estados encontrada: " + Sestados);
                callback.onResultado(estados); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_estados");
                callback.onError(e); // delega el error
            }
        });
    }

    public void guardar_estados(ServicioExecutor.ResultadoCallback<JSONArray> callback,JSONArray json_rows) {
        executor.ejecutar("Consulta set estados", () -> {
            return consulta_de_estados.insert_estados(json_rows, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                //JSONObject usuario = funciones.lastJSONObject(estados, TAG);
                Log.d(TAG, "estados guardados: " + estados);
                callback.onResultado(estados); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estados");
                callback.onError(e); // delega el error
            }
        });
    }

    public void borrar_estados(ServicioExecutor.ResultadoCallback<Boolean> callback) {
        executor.ejecutar("Consulta borrar estados", () -> {
            return consulta_de_estados.delete_estados( context);
        }, new ServicioExecutor.ResultadoCallback<Boolean>() {
            @Override
            public void onResultado(Boolean resultado) {

            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estados");
                callback.onError(e); // delega el error
            }
        });
    }

}
